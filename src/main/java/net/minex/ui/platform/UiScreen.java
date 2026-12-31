package net.minex.ui.platform;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}
import net.minecraft.network.chat.Component;
import net.minex.ui.config.UiPreferences;
import net.minex.ui.screen.UiSettingsScreen;
import net.minex.ui.theme.UiTheme;
import net.minex.ui.theme.UiThemeResolver;

public abstract class UiScreen extends Screen {
	protected final Screen parent;
	private UiTheme theme = UiTheme.DEFAULT;
	private UiPreferences preferences;

	protected UiScreen(Component title, Screen parent) {
		super(title);
		this.parent = parent;
	}

	public UiTheme baseTheme() {
		return theme;
	}

	public UiTheme theme() {
		return UiThemeResolver.resolve(theme, preferences());
	}

	public void setTheme(UiTheme theme) {
		this.theme = theme != null ? theme : UiTheme.DEFAULT;
	}

	public UiPreferences preferences() {
		return preferences != null ? preferences : UiPreferences.get();
	}

	protected void setPreferences(UiPreferences preferences) {
		this.preferences = preferences;
	}

	protected void setPreferencesScope(String modId) {
		this.preferences = UiPreferences.forMod(modId);
	}

	protected boolean showHints() {
		return preferences().showHints;
	}

	protected int cornerRadius() {
		return preferences().cornerRadius();
	}

	protected void openUiSettings() {
		if (this.minecraft != null) {
			UiSettingsScreen settings = new UiSettingsScreen(this, this.theme, preferences());
			//? if >=26.2
			this.minecraft.gui.setScreen(settings);
			//? else
			//this.minecraft.setScreen(settings);
		}
	}

	protected <T extends UiWidget> T addThemed(T widget) {
		widget.setTheme(this.theme);
		widget.setPreferences(preferences());
		return addRenderableWidget(widget);
	}

	protected void drawBackground(UiCanvas canvas) {
	}

	protected void drawForeground(UiCanvas canvas, int mouseX, int mouseY) {
	}

	protected boolean handleMouseClick(double mouseX, double mouseY, int button, boolean doubled) {
		return false;
	}

	protected boolean handleScroll(double mouseX, double mouseY, double horizontal, double vertical) {
		return false;
	}

	protected boolean handleKeyPress(int keyCode, int scanCode, int modifiers) {
		return false;
	}

	//? if >=26.4 {
	@Override
	public void extractRenderState(GuiGraphicsExtractor ctx) {
		int mx = ctx.mouseX();
		int my = ctx.mouseY();
		UiCanvas canvas = new UiCanvas(ctx, mx, my);
		drawBackground(canvas);
		super.extractRenderState(ctx);
		drawForeground(canvas, mx, my);
	}
	//?} elif >=26.1 {
	/*@Override
	public void extractRenderState(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
		UiCanvas canvas = new UiCanvas(ctx, mouseX, mouseY);
		drawBackground(canvas);
		super.extractRenderState(ctx, mouseX, mouseY, delta);
		drawForeground(canvas, mouseX, mouseY);
	}
	*///?} elif >=1.20.2 {
	/*@Override
	public void renderBackground(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
		super.renderBackground(ctx, mouseX, mouseY, delta);
		drawBackground(new UiCanvas(ctx, mouseX, mouseY));
	}

	@Override
	public void render(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawForeground(new UiCanvas(ctx, mouseX, mouseY), mouseX, mouseY);
	}
	*///?} else {
	/*@Override
	public void renderBackground(GuiGraphicsExtractor ctx) {
		super.renderBackground(ctx);
		drawBackground(new UiCanvas(ctx, 0, 0));
	}

	@Override
	public void render(GuiGraphicsExtractor ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		drawForeground(new UiCanvas(ctx, mouseX, mouseY), mouseX, mouseY);
	}
	*///?}

	//? if >=1.21.9 {
	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
		if (handleMouseClick(event.x(), event.y(), UiInput.buttonOf(event), doubled)) {
			return true;
		}
		return super.mouseClicked(event, doubled);
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		if (handleKeyPress(event.key(), UiInput.scanOf(event), event.modifiers())) {
			return true;
		}
		return super.keyPressed(event);
	}
	//?} else {
	/*@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (handleMouseClick(mouseX, mouseY, button, false)) {
			return true;
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (handleKeyPress(keyCode, scanCode, modifiers)) {
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}
	*///?}

	//? if >=1.20.2 {
	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
		if (handleScroll(mouseX, mouseY, horizontal, vertical)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
	}
	//?} else {
	/*@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double vertical) {
		if (handleScroll(mouseX, mouseY, 0.0, vertical)) {
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, vertical);
	}
	*///?}

	@Override
	public void onClose() {
		if (this.minecraft != null) {
			//? if >=26.2
			this.minecraft.gui.setScreen(parent);
			//? else
			//this.minecraft.setScreen(parent);
		}
	}
}
