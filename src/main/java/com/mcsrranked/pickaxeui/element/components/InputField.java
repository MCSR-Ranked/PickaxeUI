package com.mcsrranked.pickaxeui.element.components;

import com.mcsrranked.pickaxeui.element.Component;
import com.mcsrranked.pickaxeui.render.Colors;
import com.mcsrranked.pickaxeui.render.Edge;
import com.mcsrranked.pickaxeui.render.Icon;
import com.mcsrranked.pickaxeui.render.Palette;
import com.mcsrranked.pickaxeui.render.UIRenderer;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.StringRenderable;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import org.apache.commons.lang3.StringUtils;
import org.lwjgl.glfw.GLFW;

import java.util.function.Consumer;
import java.util.function.Predicate;

public class InputField extends Component {

    private static final int PADDING = 4;
    private static final int BAR_SIZE = 2;
    private static final float UNFOCUSED_ALPHA = 0.15F;

    private String text = "";
    private int caret;
    private int anchor;
    private float scroll;
    private boolean followCaret = true;
    private int maxLength = 256;
    private Predicate<String> filter = value -> true;
    private Predicate<String> validator = value -> true;
    private Consumer<String> onChange = value -> {};
    private Consumer<String> onSubmit = value -> {};
    private TextOverlay textOverlay;
    private Text placeholder;
    private Icon icon;
    private boolean masked;
    private long lastInput;
    private long rejectedAt;

    public InputField setText(String text) {
        this.text = text.length() > this.maxLength ? text.substring(0, this.maxLength) : text;
        this.caret = this.text.length();
        this.anchor = this.caret;
        return this;
    }

    public String getText() {
        return this.text;
    }

    public InputField setCaret(int caret) {
        this.moveTo(caret, false);
        return this;
    }

    public InputField selectAll() {
        this.anchor = 0;
        this.caret = this.text.length();
        return this;
    }

    public int getCaret() {
        return this.caret;
    }

    public InputField setTextOverlay(TextOverlay textOverlay) {
        this.textOverlay = textOverlay;
        return this;
    }

    public InputField setPlaceholder(Text placeholder) {
        this.placeholder = placeholder;
        return this;
    }

    public InputField setIcon(Icon icon) {
        this.icon = icon;
        return this;
    }

    public InputField setMasked(boolean masked) {
        this.masked = masked;
        return this;
    }

    public InputField setMaxLength(int maxLength) {
        this.maxLength = maxLength;
        return this;
    }

    public InputField setFilter(Predicate<String> filter) {
        this.filter = filter;
        return this;
    }

    public InputField setValidator(Predicate<String> validator) {
        this.validator = validator;
        return this;
    }

    public InputField setOnChange(Consumer<String> onChange) {
        this.onChange = onChange;
        return this;
    }

    public InputField setOnSubmit(Consumer<String> onSubmit) {
        this.onSubmit = onSubmit;
        return this;
    }

    public boolean isValid() {
        return this.validator.test(this.text);
    }

    @Override
    public boolean isFocusable() {
        return true;
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) this.anchor = this.caret;
        this.lastInput = Util.getMeasuringTimeMs();
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return false;
        this.moveTo(this.indexAt(mouseX), Screen.hasShiftDown());
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (button != 0) return false;
        this.moveTo(this.indexAt(mouseX), true);
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
        if (MinecraftClient.getInstance().textRenderer.getWidth(this.getShownText()) <= this.width - this.getTextInset() - PADDING) return false;
        this.scroll -= amount * 20;
        this.followCaret = false;
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        this.insert(Character.toString(chr));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        boolean shift = Screen.hasShiftDown();
        boolean word = Screen.hasControlDown();
        MinecraftClient client = MinecraftClient.getInstance();
        if (Screen.isSelectAll(keyCode)) {
            this.selectAll();
            return true;
        }
        if (Screen.isCopy(keyCode)) {
            client.keyboard.setClipboard(this.selected());
            return true;
        }
        if (Screen.isCut(keyCode)) {
            client.keyboard.setClipboard(this.selected());
            this.insert("");
            return true;
        }
        if (Screen.isPaste(keyCode)) {
            this.insert(client.keyboard.getClipboard());
            return true;
        }

        switch (keyCode) {
            case GLFW.GLFW_KEY_BACKSPACE:
                if (this.caret == this.anchor) this.anchor = word ? this.wordLeft(this.caret) : Math.max(0, this.caret - 1);
                this.insert("");
                return true;
            case GLFW.GLFW_KEY_DELETE:
                if (this.caret == this.anchor) this.anchor = word ? this.wordRight(this.caret) : Math.min(this.text.length(), this.caret + 1);
                this.insert("");
                return true;
            case GLFW.GLFW_KEY_LEFT:
                if (this.caret != this.anchor && !shift) {
                    this.moveTo(Math.min(this.caret, this.anchor), false);
                } else {
                    this.moveTo(word ? this.wordLeft(this.caret) : this.caret - 1, shift);
                }
                return true;
            case GLFW.GLFW_KEY_RIGHT:
                if (this.caret != this.anchor && !shift) {
                    this.moveTo(Math.max(this.caret, this.anchor), false);
                } else {
                    this.moveTo(word ? this.wordRight(this.caret) : this.caret + 1, shift);
                }
                return true;
            case GLFW.GLFW_KEY_HOME:
                this.moveTo(0, shift);
                return true;
            case GLFW.GLFW_KEY_END:
                this.moveTo(this.text.length(), shift);
                return true;
            case GLFW.GLFW_KEY_ENTER:
            case GLFW.GLFW_KEY_KP_ENTER:
                this.onSubmit.accept(this.text);
                return true;
            default:
                return false;
        }
    }

    private String selected() {
        return this.text.substring(Math.min(this.caret, this.anchor), Math.max(this.caret, this.anchor));
    }

    private void moveTo(int index, boolean extend) {
        this.caret = Math.max(0, Math.min(index, this.text.length()));
        if (!extend) this.anchor = this.caret;
        this.lastInput = Util.getMeasuringTimeMs();
        this.followCaret = true;
    }

    private void insert(String value) {
        String clean = SharedConstants.stripInvalidChars(value);
        int start = Math.min(this.caret, this.anchor);
        int end = Math.max(this.caret, this.anchor);
        int room = this.maxLength - (this.text.length() - (end - start));
        if (clean.length() > room) clean = clean.substring(0, Math.max(0, room));
        if (clean.length() < value.length()) this.reject();
        String result = this.text.substring(0, start) + clean + this.text.substring(end);
        if (!this.filter.test(result)) {
            this.reject();
            return;
        }

        boolean changed = !result.equals(this.text);
        this.text = result;
        this.moveTo(start + clean.length(), false);
        if (changed) this.onChange.accept(this.text);
    }

    private void reject() {
        this.rejectedAt = Util.getMeasuringTimeMs();
    }

    private float flashProgress() {
        long elapsed = Util.getMeasuringTimeMs() - this.rejectedAt;
        return elapsed >= 300 ? 0 : 1 - elapsed / 300F;
    }

    private int wordLeft(int index) {
        while (index > 0 && this.text.charAt(index - 1) == ' ') index--;
        while (index > 0 && this.text.charAt(index - 1) != ' ') index--;
        return index;
    }

    private int wordRight(int index) {
        while (index < this.text.length() && this.text.charAt(index) != ' ') index++;
        while (index < this.text.length() && this.text.charAt(index) == ' ') index++;
        return index;
    }

    protected String getSuggestion() {
        return "";
    }

    private float getTextInset() {
        return this.icon == null ? PADDING : PADDING * 2 + this.icon.getWidth();
    }

    private int indexAt(double mouseX) {
        TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
        double target = mouseX - (this.x + this.getTextInset()) + this.scroll;
        String shownText = this.getShownText();
        int left = 0;
        for (int i = 0; i < shownText.length(); i++) {
            int right = textRenderer.getWidth(shownText.substring(0, i + 1));
            if (target < (left + right) / 2.0) return i;
            left = right;
        }
        return shownText.length();
    }

    private String getShownText() {
        return this.masked ? StringUtils.repeat('*', this.text.length()) : this.text;
    }

    @Override
    public void render(UIRenderer renderer, int mouseX, int mouseY, float delta) {
        boolean active = this.isActive();
        boolean focused = this.isFocused() && active;
        TextRenderer textRenderer = renderer.getTextRenderer();
        float right = this.x + this.width;
        float bottom = this.y + this.height;

        renderer.fill(this.x, this.y, right, bottom, Colors.withAlpha(Palette.REFRESH_BLACK, active ? 0.7F : 0.35F));
        float flash = this.flashProgress();
        float outline = !active ? UNFOCUSED_ALPHA / 2 : focused ? 1 : UNFOCUSED_ALPHA + (1 - UNFOCUSED_ALPHA) * this.getHoverProgress();
        outline = Math.max(outline, flash);
        int outlineFrom = Colors.withAlpha(Colors.lerp(Palette.WHITE, Palette.DANGER, flash), outline);
        int outlineTo = Colors.withAlpha(Colors.lerp(Palette.SMOKE, Palette.DANGER, flash), outline);
        int bar = !this.isValid() ? Palette.DANGER : focused ? Palette.SHINY_GREEN : Colors.withAlpha(Palette.SMOKE, 0.5F);
        if (!active) bar = Colors.withAlpha(bar, 0.5F);
        bar = Colors.lerp(bar, Palette.DANGER, flash);
        renderer.outline(this.x, this.y, right, bottom - BAR_SIZE).gradient(outlineFrom, outlineTo).open(Edge.BOTTOM).fadeInto(bar, 4).draw();

        if (this.icon != null) {
            float iconY = renderer.snap(this.y + (this.height - this.icon.getHeight()) / 2) - 1;
            this.icon.draw(renderer, this.x + PADDING, iconY, focused ? Palette.WHITE : Colors.withAlpha(Palette.SMOKE, active ? 0.6F : 0.3F));
        }

        float innerLeft = this.x + this.getTextInset();
        float innerWidth = this.width - this.getTextInset() - PADDING;
        String shownText = this.getShownText();
        int caretX = textRenderer.getWidth(shownText.substring(0, this.caret));
        if (this.followCaret) {
            if (caretX - this.scroll > innerWidth - 1) this.scroll = caretX - innerWidth + 1;
            if (caretX < this.scroll) this.scroll = caretX;
        }
        this.scroll = Math.max(0, Math.min(this.scroll, Math.max(0, textRenderer.getWidth(shownText) - innerWidth + 1)));
        float textX = innerLeft - this.scroll;
        float textY = renderer.snap(this.y + (this.height - 8) / 2) - 1;

        renderer.fadeSides(innerLeft, this.y, innerWidth, this.height, this.icon == null ? 3 : 1, 3, alpha -> this.renderText(renderer, textX, textY, (float) alpha));
        if (focused && (Util.getMeasuringTimeMs() - this.lastInput) / 500 % 2 == 0) {
            renderer.pushClip(innerLeft, this.y, innerWidth, this.height);
            renderer.fill(textX + caretX, textY - 1, textX + caretX + 1, textY + 9, Palette.WHITE);
            renderer.popClip();
        }

        renderer.fill(this.x, bottom - BAR_SIZE, right, bottom, bar);
    }

    private void renderText(UIRenderer renderer, float textX, float textY, float alpha) {
        TextRenderer textRenderer = renderer.getTextRenderer();
        String shownText = this.getShownText();
        if (this.isActive() && this.isFocused() && this.caret != this.anchor) {
            float selectionStart = textX + textRenderer.getWidth(shownText.substring(0, Math.min(this.caret, this.anchor)));
            float selectionEnd = textX + textRenderer.getWidth(shownText.substring(0, Math.max(this.caret, this.anchor)));
            renderer.fill(selectionStart, textY - 1, selectionEnd, textY + 9, Colors.withAlpha(Palette.SHINY_GREEN, 0.35F * alpha));
        }
        if (this.text.isEmpty() && this.placeholder != null) {
            renderer.text(this.placeholder, this.x + this.getTextInset(), textY, Colors.withAlpha(Palette.SMOKE, 0.6F * alpha));
        } else if (this.isActive()) {
            renderer.text(StringRenderable.plain(shownText), textX, textY, Colors.withAlpha(Palette.WHITE, alpha), Colors.withAlpha(Palette.DARK, alpha));
            renderer.text(StringRenderable.plain(this.getSuggestion()), textX + textRenderer.getWidth(shownText) + 1, textY, Colors.withAlpha(Palette.SMOKE, 0.6F * alpha));
            if (this.textOverlay != null) {
                float previousAlpha = renderer.getAlpha();
                renderer.setAlpha(previousAlpha * alpha);
                this.textOverlay.draw(renderer, shownText, textX, textY);
                renderer.setAlpha(previousAlpha);
            }
        } else {
            renderer.text(StringRenderable.plain(shownText), textX, textY, Colors.withAlpha(Palette.SMOKE, 0.45F * alpha));
        }
    }

    public interface TextOverlay {

        void draw(UIRenderer renderer, String text, float x, float y);
    }
}
