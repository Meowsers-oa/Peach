package net.meowsers.peach.rendering;

public class Spritesheet {

	private final int spriteSize;
	private final int sheetWidth, sheetHeight; 
	private Texture texture;
	
	public Spritesheet(Texture texture, int spriteSize) {
		this.texture = texture;
		this.spriteSize = spriteSize;
		this.sheetWidth = texture.getWidth();
		this.sheetHeight = texture.getHeight();
	}
	
	
	public Texture getInSlot(int slot) {
		int columns = sheetWidth / spriteSize;
		int subX = (slot % columns) * spriteSize;
		int subY = (slot / columns) * spriteSize;
		
		return texture.subTexture(subX, subY, spriteSize, spriteSize);
	}
	
	public int spriteSize() { return this.spriteSize; }
	public int width() { return this.sheetWidth; }
	public int height() { return this.sheetHeight; }
	
}
