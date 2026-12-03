package net.meowsers.peach.rendering;

import java.awt.Color;
import java.util.Objects;

import net.meowsers.peach.core.Peach;

public class Render {

	public static final Texture DEFAULT_TEX = new Texture(Renderer.whiteTexRes);
	
	public static void triangle(int x1, int y1, int x2, int y2, int x3, int y3, Texture tex, Color tint) {
		triangle(x1, y1, x2, y2, x3, y3, tex, tint, 0);
	}

	public static void triangle(int x1, int y1, int x2, int y2, int x3, int y3, Texture tex, Color tint, int layer) {
		Renderer.submit(layer, Objects.requireNonNull(tex),
				vertex(x1, y1, 0, 0, tint),
				vertex(x2, y2, 0, 1, tint),
				vertex(x3, y3, 1, 0, tint),
				null);
	}

	public static void rect(float x, float y, float width, float height, Texture tex, Color tint) {
		rect(x, y, width, height, tex, tint, 0);
	}

	public static void rect(float x, float y, float width, float height, Texture tex, Color tint, int layer) {
		Renderer.submit(layer, Objects.requireNonNull(tex),
				vertex(x, y + height, 0, 0, tint),
				vertex(x + width, y + height, 1, 0, tint),
				vertex(x, y, 0, 1, tint),
				vertex(x + width, y, 1, 1, tint));
	}

	private static Vertex vertex(float x, float y, float u, float v, Color tint) {
		return new Vertex(x, y, 0,
				tint.getRed() / 255f, tint.getGreen() / 255f,
				tint.getBlue() / 255f, tint.getAlpha() / 255f, u, v);
	}
}
