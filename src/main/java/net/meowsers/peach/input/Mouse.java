package net.meowsers.peach.input;

import java.nio.DoubleBuffer;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

public final class Mouse {
	private static final ButtonState buttons = new ButtonState();
	private static double x, y;
	private static double nextX, nextY;
	private static double deltaX, deltaY;
	private static double scrollX, scrollY;
	private static double pendingScrollX, pendingScrollY;

	private Mouse() {}

	public static void attach(long window) {
		reset();
		try (MemoryStack stack = MemoryStack.stackPush()) {
			DoubleBuffer cursorX = stack.mallocDouble(1);
			DoubleBuffer cursorY = stack.mallocDouble(1);
			GLFW.glfwGetCursorPos(window, cursorX, cursorY);
			x = nextX = cursorX.get(0);
			y = nextY = cursorY.get(0);
		}

		GLFW.glfwSetMouseButtonCallback(window,
				(handle, button, action, mods) -> buttons.onAction(button, action));
		GLFW.glfwSetCursorPosCallback(window, (handle, cursorX, cursorY) -> {
			nextX = cursorX;
			nextY = cursorY;
		});
		GLFW.glfwSetScrollCallback(window, (handle, offsetX, offsetY) -> {
			pendingScrollX += offsetX;
			pendingScrollY += offsetY;
		});
	}

	public static void update() {
		buttons.update();
		deltaX = nextX - x;
		deltaY = nextY - y;
		x = nextX;
		y = nextY;
		scrollX = pendingScrollX;
		scrollY = pendingScrollY;
		pendingScrollX = 0;
		pendingScrollY = 0;
	}

	public static void reset() {
		buttons.reset();
		x = y = nextX = nextY = 0;
		deltaX = deltaY = 0;
		scrollX = scrollY = pendingScrollX = pendingScrollY = 0;
	}

	public static boolean isDown(MouseButton button) { return buttons.isDown(button.getCode()); }
	public static boolean isPressed(MouseButton button) { return buttons.isPressed(button.getCode()); }
	public static boolean isReleased(MouseButton button) { return buttons.isReleased(button.getCode()); }

	public static double getX() { return x; }
	public static double getY() { return y; }

	public static double getDeltaX() { return deltaX; }
	public static double getDeltaY() { return deltaY; }
	public static double getScrollX() { return scrollX; }
	public static double getScrollY() { return scrollY; }
}
