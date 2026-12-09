package net.meowsers.peach.core;

import java.util.ArrayList;
import java.util.List;

import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.world.objects.GameObject;

public abstract class Game {
	private Window window;
	private List<GameObject> objects = new ArrayList<>();

	void internalInit(int width, int height, String title) {
		window = new Window(width, height, title);
		Renderer.init();
		init();
	}

	void internalUpdate(float dt) {
		objects.forEach(object -> {object.update(dt);});
		update(dt);
	}
	
	public void init() {}
	public void update(float dt) {}
	public void render() {}
	public void exit() {}

	public Window window() { return window; }
	public List<GameObject> gameObjects() {return this.objects;}
	public void addGameObject(GameObject object) { this.objects.add(object); }
}
