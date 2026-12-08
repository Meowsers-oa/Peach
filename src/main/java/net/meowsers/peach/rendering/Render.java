package net.meowsers.peach.rendering;

import java.awt.Color;
import java.util.Objects;

public class Render {

	public static Texture DEFAULT_TEX;
	
	public static void triangle(int x1, int y1, int x2, int y2, int x3, int y3, Texture tex, Color tint) {
		triangle(x1, y1, x2, y2, x3, y3, tex, tint, 0);
	}

	public static void triangle(int x1, int y1, int x2, int y2, int x3, int y3, Texture tex, Color tint, int layer) {
		Renderer.submit(layer, Objects.requireNonNull(tex), vertex(x1, y1, 0, 0, tint), vertex(x2, y2, 0, 1, tint), vertex(x3, y3, 1, 0, tint), null);
	}
	

	public static void rect(float x, float y, float width, float height, Texture tex, Color tint) {
		rect(x, y, width, height, tex, tint, 0);
	}

	public static void rect(float x, float y, float width, float height, Texture tex, Color tint, int layer) {
		Renderer.submit(layer, Objects.requireNonNull(tex), vertex(x, y + height, 0, 0, tint), vertex(x + width, y + height, 1, 0, tint), vertex(x, y, 0, 1, tint), vertex(x + width, y, 1, 1, tint));
	}

	
	public static Vertex vertex(float x, float y, float u, float v, Color tint) {
		return new Vertex(x, y, 0, tint.getRed() / 255f, tint.getGreen() / 255f, tint.getBlue() / 255f, tint.getAlpha() / 255f, u, v);
	}
	
	
	public static void text(String text, float x, float y, float size, Color color) {
		Renderer.textRenderer.draw(text, x, y, size, color);
	}
}
