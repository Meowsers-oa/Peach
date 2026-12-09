package net.meowsers.peach.world.objects;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;

import net.meowsers.peach.rendering.Render;
import net.meowsers.peach.rendering.SpriteAnimation;
import net.meowsers.peach.rendering.Spritesheet;
import net.meowsers.peach.rendering.Texture;
import net.meowsers.peach.world.BoundingBox;

public class SpriteObject extends GameObject {

	private Texture texture;
	private int renderScale = 1;
	private List<Texture> currentAnimationFrames = new ArrayList<>();
	private SpriteAnimation currentAnimation;
	private int animationFrame;
	private double animationTime;
	
	public SpriteObject(float x, float y, float width, float height, Texture sprite) {
		super(x, y, width, height);
		this.texture = sprite;
	}

	@Override
	public void render() {
		Render.rect(x(), y(), width() * renderScale, height() * renderScale, texture, Color.WHITE);
	}

	@Override
	public BoundingBox boundingBox() {
		return new BoundingBox(x(), y(), width() * renderScale, height() * renderScale);
	}
	
	public void setTexture(Texture texture) { this.texture = texture; }
	public Texture texture() { return this.texture; }
	public void renderScale(int scale) { this.renderScale = scale; }
	public int renderScale() { return this.renderScale; }
	
	public void prepareAnimation(Spritesheet sheet, SpriteAnimation animation) {
		this.currentAnimation = animation;
		currentAnimationFrames.clear();
		for(int i = animation.slotFrom(); i <= animation.slotTo(); i++) {
			currentAnimationFrames.add(sheet.getInSlot(i));
		}
		animationFrame = 0;
		animationTime = 0;
		this.texture = currentAnimationFrames.get(0);
	}
	
	public void animationPlay(float dt) {
		if (currentAnimation == null) return;
		animationTime += dt;
		double frameDuration = 1.0 / currentAnimation.fps();
		while (animationTime >= frameDuration) {
			animationTime -= frameDuration;
			if (animationFrame < currentAnimationFrames.size() - 1) {
				animationFrame++;
			} else if (currentAnimation.loop()) {
				animationFrame = 0;
			} else {
				animationTime = 0;
				break;
			}
		}
		this.texture = currentAnimationFrames.get(animationFrame);
	}
	
}
