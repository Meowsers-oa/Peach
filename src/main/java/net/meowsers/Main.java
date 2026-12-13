package net.meowsers;

import java.awt.Color;

import net.meowsers.peach.core.Game;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.rendering.Render;

public class Main extends Game {
	public static void main(String[] args) {
		Peach.run(new Main(), 1000, 625, "Peach");
	}

	@Override
	public void init() {}

	@Override
	public void update(float dt) {}

	@Override
	public void render() {
		Render.rect(40, 40, 160, 100, Render.DEFAULT_TEX, new Color(238, 153, 125));
		Render.triangle(240, 140, 320, 40, 400, 140, Render.DEFAULT_TEX, new Color(125, 183, 166));
		Render.text("Peach", 40, 180, 32, Color.WHITE);
	}

	@Override
	public void exit() {}
}
