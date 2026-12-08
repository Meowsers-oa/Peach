package net.meowsers.peach.core;

import net.meowsers.peach.rendering.Renderer;

public abstract class Game {
	private Window window;

	void internalInit(int width, int height, String title) {
		window = new Window(width, height, title);
		Renderer.init();
		init();
	}

	public void init() {}
	public void update(float dt) {}
	public void render() {}
	public void exit() {}

	public Window window() { return window; }
}
