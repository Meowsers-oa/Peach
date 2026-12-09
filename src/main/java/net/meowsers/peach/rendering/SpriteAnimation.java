package net.meowsers.peach.rendering;

public record SpriteAnimation(int slotFrom, int slotTo, int fps, boolean loop) {
	public SpriteAnimation {
		if (slotFrom < 0 || slotTo < slotFrom) throw new IllegalArgumentException("Invalid animation slot range");
		if (fps <= 0) throw new IllegalArgumentException("Animation FPS must be positive");
	}
}
