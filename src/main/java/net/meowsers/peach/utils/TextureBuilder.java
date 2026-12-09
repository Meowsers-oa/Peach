package net.meowsers.peach.utils;

import java.nio.ByteBuffer;
import java.util.List;

import net.meowsers.peach.rendering.Texture;

public class TextureBuilder {
	
	public static Texture leftTopToRightBottom(List<Texture> textures, int outWidth, int outHeight) {
		byte[] outPixels = new byte[outWidth * outHeight * 4];
		int x = 0, y = 0, rowHeight = 0;

		for (Texture texture : textures) {
			int texWidth = texture.getWidth();
			int texHeight = texture.getHeight();
			int rowBytes = texWidth * 4;
			ByteBuffer texPixels = texture.getPixels();

			for (int row = 0; row < texHeight; row++) {
				int source = row * rowBytes;
				int destination = ((y + row) * outWidth + x) * 4;
				texPixels.get(source, outPixels, destination, rowBytes);
			}

			x += texWidth;
			rowHeight = Math.max(rowHeight, texHeight);
			if (x == outWidth) {
				x = 0;
				y += rowHeight;
				rowHeight = 0;
			}
		}

		return new Texture(outWidth, outHeight, outPixels);
	}
	
}
