package net.meowsers.peach.core;


public abstract class Application {
	private Window window;
	
	public Window window() { return this.window; }
	
	public void internalInit(int width, int height, String title) {
		this.window = new Window(width, height, title);
		init();
	}
	public void internalUpdate(float dt) {
		window.update();
		update(dt);
	}

	
	public void internalExit() {
		exit();
	}
	
	public void init() {}
	public void update(float dt) {}
	public void exit() {}
}
