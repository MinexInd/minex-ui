package net.minex.ui.platform;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
//? if >=1.21.9 {
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.theme.UiTheme;
import net.minex.ui.theme.UiThemeResolver;

public abstract class UiWidget extends AbstractWidget {
	private UiTheme theme = UiTheme.DEFAULT;
	private UiPreferences preferences;

	protected UiWidget(int x, int y, int width, int height, Component message) {
		super(x, y, width, height, message);
	}

	public UiTheme theme() {
		return UiThemeResolver.resolve(theme, preferences());
	}

	protected UiPreferences preferences() {
		return preferences != null ? preferences : UiPreferences.get();
	}

	public void setPreferences(UiPreferences preferences) {
		this.preferences = preferences;
	}

	protected int cornerRadius() {
		return preferences().cornerRadius();
	}

	public void setTheme(UiTheme theme) {
		this.theme = theme != null ? theme : UiTheme.DEFAULT;
	}

	protected abstract void draw(UiCanvas canvas, int mouseX, int mouseY);

	protected boolean handleClick(double mouseX, double mouseY, boolean left, boolean right) {
		return false;
	}

	protected boolean handleDrag(double mouseX, double mouseY, double deltaX, double deltaY, boolean left) {
		return false;
	}

	protected boolean handleRelease(double mouseX, double mouseY, boolean left) {
		return false;
	}

	protected boolean handleScroll(double mouseX, double mouseY, double vertical) {
		return false;
	}

	protected boolean handleKey(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	protected boolean handleChar(int codePoint, int modifiers) {
		return false;
	}

	protected boolean highlighted() {
		//? if >=26.4
		return this.isHighlighted();
		//? else
		//return this.isHoveredOrFocused();
	}

	public boolean isWidgetVisible() {
		//? if >=26.4
		return this.isVisible();
		//? else
		//return this.visible;
	}

	public void setWidgetVisible(boolean visible) {
		//? if >=26.4
		this.setVisible(visible);
		//? else
		//this.visible = visible;
	}

	//? if >=26.4 {
	@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor ctx) {
		int mx = ctx.mouseX();
		int my = ctx.mouseY();
		draw(new UiCanvas(ctx, mx, my), mx, my);
	}
	//?} elif >=26.1 {
	/*@Override
	protected void extractWidgetRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float deltaTicks) {
		draw(new UiCanvas(ctx, mouseX, mouseY), mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	protected void renderWidget(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float deltaTicks) {
		draw(new UiCanvas(ctx, mouseX, mouseY), mouseX, mouseY);
	}
	*///?}

	//? if >=1.21.9 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		int btn = UiInput.buttonOf(event);
		if (handleClick(event.x(), event.y(), UiInput.isLeftButton(btn), UiInput.isRightButton(btn))) {
			return true;
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double deltaX, double deltaY) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		int btn = UiInput.buttonOf(event);
		if (handleDrag(event.x(), event.y(), deltaX, deltaY, UiInput.isLeftButton(btn))) {
			return true;
		}
		return super.mouseDragged(event, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		int btn = UiInput.buttonOf(event);
		if (handleRelease(event.x(), event.y(), UiInput.isLeftButton(btn))) {
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleKey(event.key(), UiInput.scanOf(event), event.modifiers())) {
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleChar(event.codepoint(), 0)) {
			return true;
		}
		return super.charTyped(event);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleClick(mouseX, mouseY, UiInput.isLeftButton(button), UiInput.isRightButton(button))) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleDrag(mouseX, mouseY, deltaX, deltaY, UiInput.isLeftButton(button))) {
			return true;
		}
		return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (handleRelease(mouseX, mouseY, UiInput.isLeftButton(button))) {
			return true;
		}
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleKey(keyCode, scanCode, modifiers)) {
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	@Override
	public boolean charTyped(char codePoint, int modifiers) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		if (handleChar(codePoint, modifiers)) {
			return true;
		}
		return super.charTyped(codePoint, modifiers);
	}
	*///?}

	//? if >=1.20.2 {
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		return handleScroll(mouseX, mouseY, vertical);
	}
	//?} else {
	/*@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double vertical) {
		if (!this.active || !isWidgetVisible()) {
			return false;
		}
		return handleScroll(mouseX, mouseY, vertical);
	}
	*///?}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		Component msg = this.getMessage();
		if (msg != null && !msg.getString().isEmpty()) {
			output.add(NarratedElementType.TITLE, msg);
		}
	}
}
