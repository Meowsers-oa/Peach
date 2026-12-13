package net.meowsers.peach.input;

import java.util.BitSet;

import org.lwjgl.glfw.GLFW;

final class ButtonState {
	private final BitSet down = new BitSet();
	private final BitSet pressed = new BitSet();
	private final BitSet released = new BitSet();
	private final BitSet pendingDown = new BitSet();
	private final BitSet pendingPresses = new BitSet();
	private final BitSet pendingReleases = new BitSet();

	void onAction(int code, int action) {
		if (code < 0) return;
		if (action == GLFW.GLFW_PRESS && !pendingDown.get(code)) {
			pendingDown.set(code);
			pendingPresses.set(code);
		} else if (action == GLFW.GLFW_RELEASE && pendingDown.get(code)) {
			pendingDown.clear(code);
			pendingReleases.set(code);
		}
	}

	void update() {
		down.clear();
		down.or(pendingDown);
		pressed.clear();
		pressed.or(pendingPresses);
		released.clear();
		released.or(pendingReleases);
		pendingPresses.clear();
		pendingReleases.clear();
	}

	void releaseAll() {
		pendingReleases.or(pendingDown);
		pendingDown.clear();
		pendingPresses.clear();
	}

	void reset() {
		pendingDown.clear();
		pendingPresses.clear();
		pendingReleases.clear();
		update();
	}

	boolean isDown(int code) { return down.get(code); }
	boolean isPressed(int code) { return pressed.get(code); }
	boolean isReleased(int code) { return released.get(code); }
}
