package net.minex.ui.platform;

import net.minecraft.client.Minecraft;
//? if >=1.21.9 {
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
//?}

public final class UiInput {
	private UiInput() {
	}

	public static boolean isLeftButton(int button) {
		// SDL numbers mouse buttons 1-based on 26.3+ (left=1, middle=2, right=3).
		//? if >=26.3
		return button == 1;
		//? else
		//return button == 0;
	}

	public static boolean isRightButton(int button) {
		//? if >=26.3
		return button == 3;
		//? else
		//return button == 1;
	}

	public static boolean isMiddleButton(int button) {
		//? if >=26.3
		return button == 2;
		//? else
		//return button == 2;
	}

	//? if >=1.21.9 {
	public static int buttonOf(MouseButtonEvent event) {
		//? if >=26.3
		return event.buttonInfo().button();
		//? else
		//return event.button();
	}

	public static int scanOf(KeyEvent event) {
		//? if >=26.3
		return event.keycode();
		//? else
		//return event.scancode();
	}
	//?}

	public static boolean isShiftDown() {
		//? if >=1.21.9 {
		return Minecraft.getInstance().hasShiftDown();
		//?} else {
		/*return net.minecraft.client.gui.screens.Screen.hasShiftDown();
		*///?}
	}

	public static boolean isControlDown() {
		//? if >=1.21.9 {
		return Minecraft.getInstance().hasControlDown();
		//?} else {
		/*return net.minecraft.client.gui.screens.Screen.hasControlDown();
		*///?}
	}

	public static String getClipboard() {
		return Minecraft.getInstance().keyboardHandler.getClipboard();
	}

	public static void setClipboard(String text) {
		Minecraft.getInstance().keyboardHandler.setClipboard(text != null ? text : "");
	}
}
