package net.meowsers.peach.core;

import java.util.ArrayList;
import java.util.List;

import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.world.BoundingBox;
import net.meowsers.peach.world.objects.GameObject;

public abstract class Game {
	private Window window;
	private List<GameObject> objects = new ArrayList<>();
	private List<GameObject> colliders = new ArrayList<>();

	void internalInit(int width, int height, String title) {
		window = new Window(width, height, title);
		Renderer.init();
		init();
	}

	void internalUpdate(float dt) {
		objects.forEach(object -> {object.update(dt);});
		update(dt);
	}

	public float limitX(GameObject object, float x) {
		if (!object.isSolid() || !colliders.contains(object)) return x;
		BoundingBox box = object.boundingBox();
		for (GameObject other : colliders) {
			if (object == other || !other.isSolid()) continue;
			BoundingBox wall = other.boundingBox();
			if (box.y() >= wall.y() + wall.height() || box.y() + box.height() <= wall.y()) continue;
			if (box.x() + box.width() <= wall.x()) {
				x = Math.min(x, wall.x() - box.width());
			} else if (box.x() >= wall.x() + wall.width()) {
				x = Math.max(x, wall.x() + wall.width());
			}
		}
		return x;
	}

	public float limitY(GameObject object, float y) {
		if (!object.isSolid() || !colliders.contains(object)) return y;
		BoundingBox box = object.boundingBox();
		for (GameObject other : colliders) {
			if (object == other || !other.isSolid()) continue;
			BoundingBox wall = other.boundingBox();
			if (box.x() >= wall.x() + wall.width() || box.x() + box.width() <= wall.x()) continue;
			if (box.y() + box.height() <= wall.y()) {
				y = Math.min(y, wall.y() - box.height());
			} else if (box.y() >= wall.y() + wall.height()) {
				y = Math.max(y, wall.y() + wall.height());
			}
		}
		return y;
	}
	
	public void init() {}
	public void update(float dt) {}
	public void render() {}
	public void exit() {}

	public Window window() { return window; }
	public List<GameObject> gameObjects() {return this.objects;}
	public void addGameObject(GameObject object) { this.objects.add(object); }
	public void addCollider(GameObject object) {
		if (!colliders.contains(object)) colliders.add(object);
	}
}
