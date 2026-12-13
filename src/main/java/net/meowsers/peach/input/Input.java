package net.meowsers.peach.input;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.system.MemoryStack;

public final class Input {
	private static long window;
	private static boolean focused;

	private Input() {}

	public static void attach(long handle) {
		if (window != 0) throw new IllegalStateException("Input is already attached to a window");
		if (handle == 0) throw new IllegalArgumentException("Input requires a window");
		Keyboard.reset();
		Mouse.reset();
		window = handle;
		focused = GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_FOCUSED) == GLFW.GLFW_TRUE;
		resetCursorMotion();
		Mouse.update();
		GLFW.glfwSetKeyCallback(handle, (w, key, scancode, action, mods) -> {
			if (focused) Keyboard.onAction(key, action);
		});
		GLFW.glfwSetMouseButtonCallback(handle, (w, button, action, mods) -> {
			if (focused) Mouse.onAction(button, action);
		});
		GLFW.glfwSetCursorPosCallback(handle, (w, x, y) -> Mouse.onPosition(x, y));
		GLFW.glfwSetScrollCallback(handle, (w, x, y) -> {
			if (focused) Mouse.onScroll(x, y);
		});
		GLFW.glfwSetWindowFocusCallback(handle, (w, hasFocus) -> {
			focused = hasFocus;
			if (!focused) {
				Keyboard.releaseAll();
				Mouse.releaseAll();
			}
			resetCursorMotion();
		});
	}

	private static void resetCursorMotion() {
		try (MemoryStack stack = MemoryStack.stackPush()) {
			var x = stack.mallocDouble(1);
			var y = stack.mallocDouble(1);
			GLFW.glfwGetCursorPos(window, x, y);
			Mouse.resetMotion(x.get(0), y.get(0));
		}
	}

	public static void update() {
		Keyboard.update();
		Mouse.update();
	}

	public static void reset() {
		window = 0;
		focused = false;
		Keyboard.reset();
		Mouse.reset();
	}
}
