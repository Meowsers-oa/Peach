package net.meowsers.peach.input;

import org.lwjgl.glfw.GLFW;

public final class Keyboard {
	private static final ButtonState keys = new ButtonState();

	private Keyboard() {}

	public static void attach(long window) {
		reset();
		GLFW.glfwSetKeyCallback(window, (handle, key, scancode, action, mods) -> {
			if (key != GLFW.GLFW_KEY_UNKNOWN) {
				keys.onAction(key, action);
			}
		});
	}

	public static void update() { keys.update(); }
	public static void reset() { keys.reset(); }
	public static boolean isDown(KeyboardKey key) { return keys.isDown(key.getCode()); }
	public static boolean isPressed(KeyboardKey key) { return keys.isPressed(key.getCode()); }
	public static boolean isReleased(KeyboardKey key) { return keys.isReleased(key.getCode()); }
}
