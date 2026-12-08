package net.meowsers.peach.core;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.meowsers.peach.rendering.Spritesheet;
import net.meowsers.peach.rendering.Texture;

public class Assets {

	private static Map<String, Texture> textures = new HashMap<>();
	private static Map<Texture, String> texturePaths = new HashMap<>();
	
	public static Texture loadTexture(String name, String path) {
		if(textures.containsKey(name)) return textures.get(name);
		Texture tex = new Texture(path);
		textures.put(name, tex);
		texturePaths.put(tex, path);
		return tex;
	}
	
	public static Texture loadSubTexture(String name, Texture source, int x, int y, int width, int height) {
		if(textures.containsKey(name)) return textures.get(name);
		Texture cropped = source.subTexture(x, y, width, height);
		textures.put(name, cropped);
		return cropped;
	}

	public static Texture spritesheetSlot(String name, Spritesheet sheet, int slot) {
		if(textures.containsKey(name)) return textures.get(name);
		Texture cropped = sheet.getInSlot(slot);
		textures.put(name, cropped);
		return cropped;
	}
	
	public static void clear() {
		textures.clear();
		texturePaths.clear();
	}
	
	public static List<Texture> getTextures() {
		List<Texture> texList = new ArrayList<>();
		for(String name : textures.keySet()) {
			texList.add(textures.get(name));
		}
		return texList;
	}
	
}
