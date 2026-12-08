package net.meowsers.peach.rendering;

public class Spritesheet {

	private final int spriteSize;
	private final int sheetWidth, sheetHeight; 
	private final Texture texture;
	
	public Spritesheet(Texture texture, int spriteSize) {
		this.texture = texture;
		this.spriteSize = spriteSize;
		this.sheetWidth = texture.getWidth();
		this.sheetHeight = texture.getHeight();
	}
	
	
	public Texture getInSlot(int slot) {
		int row = slot % sheetHeight;
		int column = slot / sheetWidth;
		int subX = row * spriteSize, subY = column * spriteSize;
		
		return texture.subTexture(subX, subY, spriteSize, spriteSize);
	}
	
	
}
