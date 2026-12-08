package net.meowsers.peach.rendering;

import static org.lwjgl.stb.STBImage.*;

import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.Objects;

import org.lwjgl.BufferUtils;
import org.lwjgl.system.MemoryStack;

public class Texture {
	private final int width, height;
	private final byte[] pixels;
	private long revision;

	public Texture(String path) {
		try (InputStream stream = Texture.class.getClassLoader().getResourceAsStream(path);
				MemoryStack stack = MemoryStack.stackPush()) {
			if (stream == null) throw new IllegalArgumentException("Texture not found: " + path);
			byte[] bytes = stream.readAllBytes();
			ByteBuffer image = BufferUtils.createByteBuffer(bytes.length);
			image.put(bytes).flip();
			IntBuffer width = stack.mallocInt(1);
			IntBuffer height = stack.mallocInt(1);
			IntBuffer channels = stack.mallocInt(1);
			stbi_set_flip_vertically_on_load(false);
			ByteBuffer decoded = stbi_load_from_memory(image, width, height, channels, STBI_rgb_alpha);
			if (decoded == null) throw new IllegalArgumentException("Could not decode " + path + ": " + stbi_failure_reason());
			try {
				this.width = width.get(0);
				this.height = height.get(0);
				this.pixels = new byte[byteCount(this.width, this.height)];
				decoded.get(0, this.pixels);
			} finally {
				stbi_image_free(decoded);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read texture: " + path, e);
		}
	}

	/** RGBA bytes, with rows starting at the top of the image. */
	public Texture(int width, int height, byte[] pixels) {
		if (pixels.length != byteCount(width, height)) throw new IllegalArgumentException("Expected width * height * 4 RGBA bytes");
		this.width = width;
		this.height = height;
		this.pixels = pixels.clone();
	}

	private static int byteCount(int width, int height) {
		if (width <= 0 || height <= 0) throw new IllegalArgumentException("Texture dimensions must be positive");
		return Math.multiplyExact(Math.multiplyExact(width, height), 4);
	}

	private int offset(int x, int y) {
		if (x < 0 || y < 0 || x >= width || y >= height) throw new IndexOutOfBoundsException("Pixel outside texture: " + x + ", " + y);
		return (y * width + x) * 4;
	}

	public Color getPixel(int x, int y) {
		int i = offset(x, y);
		return new Color(Byte.toUnsignedInt(pixels[i]), Byte.toUnsignedInt(pixels[i + 1]),
				Byte.toUnsignedInt(pixels[i + 2]), Byte.toUnsignedInt(pixels[i + 3]));
	}

	public void setPixel(int x, int y, Color color) {
		Objects.requireNonNull(color);
		int i = offset(x, y);
		pixels[i] = (byte) color.getRed();
		pixels[i + 1] = (byte) color.getGreen();
		pixels[i + 2] = (byte) color.getBlue();
		pixels[i + 3] = (byte) color.getAlpha();
		revision++;
	}

	public void setPixels(byte[] pixels) {
		if (pixels.length != this.pixels.length) throw new IllegalArgumentException("Pixel data size must match the texture");
		System.arraycopy(pixels, 0, this.pixels, 0, pixels.length);
		revision++;
	}

	public Texture subTexture(int x, int y, int width, int height) {
		if (x < 0 || y < 0 || width <= 0 || height <= 0
				|| x > this.width - width || y > this.height - height) {
			throw new IllegalArgumentException("Crop must fit inside the texture");
		}

		byte[] cropped = new byte[width * height * 4];
		for (int row = 0; row < height; row++) {
			int source = ((y + row) * this.width + x) * 4;
			int destination = row * width * 4;
			System.arraycopy(pixels, source, cropped, destination, width * 4);
		}
		return new Texture(width, height, cropped);
	}

	public ByteBuffer getPixels() { return ByteBuffer.wrap(pixels).asReadOnlyBuffer(); }
	public int getWidth() { return width; }
	public int getHeight() { return height; }
	long revision() { return revision; }
}
