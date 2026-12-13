package net.meowsers.peach.input;

public final class Mouse {
	private static final ButtonState buttons = new ButtonState();
	private static double x, y, nextX, nextY;
	private static double deltaX, deltaY, scrollX, scrollY;
	private static double pendingScrollX, pendingScrollY;
	private static boolean resetMotion;

	private Mouse() {}

	static void onAction(int button, int action) { buttons.onAction(button, action); }
	static void onPosition(double cursorX, double cursorY) {
		nextX = cursorX;
		nextY = cursorY;
	}
	static void onScroll(double offsetX, double offsetY) {
		pendingScrollX += offsetX;
		pendingScrollY += offsetY;
	}
	static void resetMotion(double cursorX, double cursorY) {
		onPosition(cursorX, cursorY);
		resetMotion = true;
		pendingScrollX = pendingScrollY = 0;
	}
	static void releaseAll() { buttons.releaseAll(); }

	static void update() {
		buttons.update();
		deltaX = resetMotion ? 0 : nextX - x;
		deltaY = resetMotion ? 0 : nextY - y;
		x = nextX;
		y = nextY;
		resetMotion = false;
		scrollX = pendingScrollX;
		scrollY = pendingScrollY;
		pendingScrollX = pendingScrollY = 0;
	}

	static void reset() {
		buttons.reset();
		x = y = nextX = nextY = 0;
		deltaX = deltaY = scrollX = scrollY = 0;
		pendingScrollX = pendingScrollY = 0;
		resetMotion = false;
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
