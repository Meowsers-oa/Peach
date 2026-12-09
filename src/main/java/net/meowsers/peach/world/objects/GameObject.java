package net.meowsers.peach.world.objects;

import net.meowsers.peach.core.Peach;
import net.meowsers.peach.world.BoundingBox;

public abstract class GameObject {

	private float x, y;
	private float width, height;
	private boolean solid = true;
	
	public GameObject(float x, float y, float width, float height) {
		this.x = x;
		this.y = y;
		this.height = height;
		this.width = width;
		Peach.game().addGameObject(this);
	}

	public void update(float dt) {}
	public void render() {}
	
	public void setX(float x) {
		this.x = Peach.game().limitX(this, x);
	}
	public void setY(float y) {
		this.y = Peach.game().limitY(this, y);
	}
	public void setWidth(float width) {
		this.width = width;
	}
	public void setHeight(float height) {
		this.height = height;
	}

	public void setSolid(boolean solid) { this.solid = solid; }
	public boolean isSolid() { return this.solid; }
	
	public float x() {return this.x;}
	public float y() {return this.y;}
	public float width() {return this.width;}
	public float height() {return this.height;}
	public BoundingBox boundingBox() {return new BoundingBox(x, y, width, height);}

}
