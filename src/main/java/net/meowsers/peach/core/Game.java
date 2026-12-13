package net.meowsers.peach.core;

public abstract class Game {
	private Window window;

	void setWindow(Window window) { this.window = window; }
	public Window window() { return this.window; }

	public void init() {}
	public void update(float dt) {}
	public void render() {}
	public void exit() {}
}
