package net.meowsers.peach.input;

import java.util.BitSet;

import org.lwjgl.glfw.GLFW;

final class ButtonState {
	private final BitSet down = new BitSet();
	private final BitSet pressed = new BitSet();
	private final BitSet released = new BitSet();
	private final BitSet pendingPresses = new BitSet();
	private final BitSet pendingReleases = new BitSet();

	void onAction(int code, int action) {
		if (action == GLFW.GLFW_PRESS && !down.get(code)) {
			down.set(code);
			pendingPresses.set(code);
		} else if (action == GLFW.GLFW_RELEASE && down.get(code)) {
			down.clear(code);
			pendingReleases.set(code);
		}
	}

	void update() {
		pressed.clear();
		pressed.or(pendingPresses);
		pendingPresses.clear();
		released.clear();
		released.or(pendingReleases);
		pendingReleases.clear();
	}

	void reset() {
		down.clear();
		pendingPresses.clear();
		pendingReleases.clear();
		update();
	}

	boolean isDown(int code) { return down.get(code); }
	boolean isPressed(int code) { return pressed.get(code); }
	boolean isReleased(int code) { return released.get(code); }
}
