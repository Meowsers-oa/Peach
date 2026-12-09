package net.meowsers.peach.world.objects;

import net.meowsers.peach.core.Peach;

public abstract class GameObject {

	public float x, y;
	public float width, height;
	
	public GameObject(float x, float y, float width, float height) {
		this.x = x;
		this.y = y;
		this.height = height;
		this.width = width;
		Peach.game().addGameObject(this);
	}

	public void update(float dt) {}
	public void render() {}
	

}
