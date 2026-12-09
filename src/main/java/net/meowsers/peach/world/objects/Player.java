package net.meowsers.peach.world.objects;

import net.meowsers.peach.core.Peach;
import net.meowsers.peach.core.Window;
import net.meowsers.peach.input.Keyboard;
import net.meowsers.peach.input.KeyboardKey;
import net.meowsers.peach.rendering.Texture;

public class Player extends SpriteObject {

	private float moveSpeed = 100; 
	private boolean allowOffBounds = false;
	
	public Player(float x, float y, Texture sprite) {
		super(x, y, sprite.getWidth(), sprite.getHeight(), sprite);
	}
	
	@Override
	public void update(float dt) {
		if(Keyboard.isDown(KeyboardKey.W)) setY(y() - moveSpeed * dt);
		if(Keyboard.isDown(KeyboardKey.S)) setY(y() + moveSpeed * dt);
		if(Keyboard.isDown(KeyboardKey.A)) setX(x() - moveSpeed * dt);
		if(Keyboard.isDown(KeyboardKey.D)) setX(x() + moveSpeed * dt);

		if (!allowOffBounds) {
			Window window = Peach.game().window();
			float maxX = window.getRenderWidth() - width() * renderScale();
			float maxY = window.getRenderHeight() - height() * renderScale();
			setX(Math.clamp(x(), 0, maxX));
			setY(Math.clamp(y(), 0, maxY));
		}
		super.update(dt);
	}

	
}
