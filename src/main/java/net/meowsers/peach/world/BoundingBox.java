package net.meowsers.peach.world;

public record BoundingBox(float x, float y, float width, float height) {
	public boolean intersects(BoundingBox box) {
		if(box == this) return false;
	    return (this.x < box.x() + box.width() && this.x + this.width > box.x() && this.y < box.y() + box.height() && this.y + this.height > box.y());
	}
	
}
