package net.meowsers.peach.world.objects;

import net.meowsers.peach.input.Keyboard;
import net.meowsers.peach.input.KeyboardKey;
import net.meowsers.peach.rendering.SpriteAnimation;
import net.meowsers.peach.rendering.Texture;

public class Player extends SpriteObject {

	public float moveSpeed = 100; 
	
	public Player(float x, float y, Texture sprite) {
		super(x, y, sprite.getWidth(), sprite.getHeight(), sprite);
	}
	
	@Override
	public void update(float dt) {
		if(Keyboard.isDown(KeyboardKey.W)) y -= moveSpeed * dt;
		if(Keyboard.isDown(KeyboardKey.S)) y += moveSpeed * dt;
		if(Keyboard.isDown(KeyboardKey.A)) x -= moveSpeed * dt;
		if(Keyboard.isDown(KeyboardKey.D)) x += moveSpeed * dt;
		super.update(dt);
	}

	
}
