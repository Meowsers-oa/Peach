package net.meowsers.peach.world;

import java.util.HashMap;
import java.util.Map;

import net.meowsers.peach.rendering.Spritesheet;
import net.meowsers.peach.rendering.Texture;

public class Tilemap {
	private final Spritesheet sheet;
	private final Map<Integer, Texture> tiles;
	
	public Tilemap(Spritesheet sheet) {
		this.sheet = sheet;
		int numTiles = (sheet.width() / sheet.spriteSize()) * (sheet.height() / sheet.spriteSize());
		tiles = HashMap.newHashMap(numTiles);
		for(int i = 0; i < numTiles; i++) {
			Texture tex = sheet.getInSlot(i);
			tiles.put(i, tex);
		}
	}

	public Texture getById(int id) {
		return this.tiles.get(id);
	}
	
	public Map<Integer, Texture> getTiles() { return this.tiles; }
	
}
