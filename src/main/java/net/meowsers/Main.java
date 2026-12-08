package net.meowsers;

import java.awt.Color;

import net.meowsers.peach.core.Game;
import net.meowsers.peach.core.Peach;
import net.meowsers.peach.rendering.Render;

public class Main extends Game {
	public static void main(String[] args) {
		Peach.run(new Main(), 1000, 1000 * 10/16, "Peach");
	}

	@Override
	public void init() {
		window().setBgColor(new Color(32, 36, 44));
	}

	@Override
	public void update(float dt) {
	}

	@Override
	public void render() {
		Render.rect(80, 100, 240, 140, Render.DEFAULT_TEX, new Color(255, 170, 125));
		Render.text("Peach", 80, 40, 36, Color.WHITE);
	}

	@Override
	public void exit() {
	}
}
