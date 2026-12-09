package net.meowsers;

import java.awt.Color;
import java.util.Arrays;

import net.meowsers.peach.core.Assets;
import net.meowsers.peach.core.Game;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.rendering.Render;
import net.meowsers.peach.rendering.SpriteAnimation;
import net.meowsers.peach.rendering.Spritesheet;
import net.meowsers.peach.rendering.Texture;
import net.meowsers.peach.utils.TextureBuilder;
import net.meowsers.peach.utils.Timer;
import net.meowsers.peach.world.objects.Player;
import net.meowsers.peach.world.objects.SpriteObject;

public class Main extends Game {
	public static void main(String[] args) { Peach.run(new Main(), 1000, 1000 * 10/16, "Peach"); }

	private String fpsText = "XX FPS";
	
	private Spritesheet sheet = new Spritesheet(Assets.loadTexture("spritesheetTex", "textures/spritesheet.png"), 32);
	private Player player;
	private SpriteAnimation testAnim = new SpriteAnimation(1, 10, 12, true);
	private Texture[] tiles;
	private Texture worldTexture;
	private SpriteObject collisionTestObj;
	
	@Override
	public void init() {
		window().setBgColor(new Color(32, 36, 44));
		window().setRenderResolution(window().getWidth() / 4, window().getHeight() / 4);
		window().printStats();
		this.player = new Player(100, 50, Assets.spritesheetSlot("playerTex", sheet, 0));
		this.player.renderScale(2);
		this.collisionTestObj = new SpriteObject(10, 10, 50, 50, Assets.spritesheetSlot("collisionTestTex", sheet, 20));
		addCollider(player);
		addCollider(collisionTestObj);
		Timer.every(1000, () -> {
			updateFPS();
			System.out.println("FPS: " + fpsText); 
		});
		this.player.prepareAnimation(sheet, testAnim);
		int tileSize = sheet.spriteSize();
		int columns = Math.ceilDiv(window().getRenderWidth(), tileSize);
		int rows = Math.ceilDiv(window().getRenderHeight(), tileSize);
		this.tiles = new Texture[columns * rows];
		for(int i = 0; i < tiles.length; i++) {
			tiles[i] = (i % columns + i / columns) % 2 == 0 ? sheet.getInSlot(0) : sheet.getInSlot(4);
		}
		
		this.worldTexture = TextureBuilder.leftTopToRightBottom(Arrays.asList(tiles), columns * tileSize, rows * tileSize);
	}

	@Override
	public void update(float dt) { 
		
		this.player.animationPlay(dt);
	}

	@Override
	public void render() {
		Render.rect(0, 0, worldTexture.getWidth(), worldTexture.getHeight(), worldTexture, Color.WHITE);
		collisionTestObj.render();
		player.render();
	}

	@Override
	public void exit() { }
	
	
	
	private void updateFPS() {
		int fps = (int) Timer.averageFPS(1000);
		fpsText = fps + " FPS";
	}
	
	
}
