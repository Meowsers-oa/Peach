package net.meowsers.peach.input;

public final class Keyboard {
	private static final ButtonState keys = new ButtonState();

	private Keyboard() {}

	static void onAction(int key, int action) { keys.onAction(key, action); }
	static void update() { keys.update(); }
	static void releaseAll() { keys.releaseAll(); }
	static void reset() { keys.reset(); }

	public static boolean isDown(KeyboardKey key) { return keys.isDown(key.getCode()); }
	public static boolean isPressed(KeyboardKey key) { return keys.isPressed(key.getCode()); }
	public static boolean isReleased(KeyboardKey key) { return keys.isReleased(key.getCode()); }
}
