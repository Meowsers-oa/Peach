package net.meowsers.peach.rendering;

import net.meowsers.peach.core.Resource;

public class Spritesheet {
	private final Resource image;
	private final Texture tex;
	private final int sheetWidth, sheetHeight;
	private final int spriteWidth, spriteHeight;

	public Spritesheet(Resource image, int spriteWidth, int spriteHeight) {
		if(spriteWidth <= 0 || spriteHeight <= 0) {
			throw new IllegalArgumentException("Sprite dimensions must be positive");
		}
		this.image = image;
		this.tex = new Texture(image);
		this.spriteWidth = spriteWidth;
		this.spriteHeight = spriteHeight;
		this.sheetWidth = tex.getWidth();
		this.sheetHeight = tex.getHeight();
	}

	public Texture slot(int index) {
		int columns = sheetWidth / spriteWidth;
		int rows = sheetHeight / spriteHeight;
		if(index < 0 || index >= (long) columns * rows) {
			throw new IndexOutOfBoundsException("Sprite slot: " + index);
		}

		int x = (index % columns) * spriteWidth;
		int y = (index / columns) * spriteHeight;
		return tex.subTexture(x, y, spriteWidth, spriteHeight);
	}

	public void destroy() { tex.destroy(); }

}
