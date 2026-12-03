package net.meowsers.peach.rendering;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;

import org.lwjgl.BufferUtils;
import org.lwjgl.system.MemoryStack;
import static org.lwjgl.stb.STBImage.*;
import static org.lwjgl.opengl.GL41.*;

import net.meowsers.peach.core.Resource;

public class Texture {

	private int id;
	private final int width, height;

	private Texture(int id, int width, int height) {
		this.id = id;
		this.width = width;
		this.height = height;
	}

	public Texture(Resource resource) {
		try (InputStream stream = Texture.class.getClassLoader().getResourceAsStream(resource.data());
				MemoryStack stack = MemoryStack.stackPush()) {
			if(stream == null) throw new IllegalArgumentException("Texture not found!");
			byte[] bytes = stream.readAllBytes();
			ByteBuffer image = BufferUtils.createByteBuffer(bytes.length);
			image.put(bytes).flip();

			IntBuffer width = stack.mallocInt(1);
			IntBuffer height = stack.mallocInt(1);
			IntBuffer channels = stack.mallocInt(1);

			stbi_set_flip_vertically_on_load(true);

			ByteBuffer pixels = stbi_load_from_memory(image, width, height, channels, STBI_rgb_alpha);
			if(pixels == null) throw new IllegalStateException("Could not decode " + resource.data()+ ": " + stbi_failure_reason());



			try {
				this.width = width.get(0);
				this.height = height.get(0);
				this.id = glGenTextures();

				glBindTexture(GL_TEXTURE_2D, id);
				glTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, this.width, this.height,
						0, GL_RGBA, GL_UNSIGNED_BYTE, pixels);
				configureTexture();
				glBindTexture(GL_TEXTURE_2D, 0);
			} finally {
				stbi_image_free(pixels);
			}
		} catch (IOException e) {
			throw new IllegalStateException("Could not read texture: " + resource.data(), e);
		}

	}

	private static void configureTexture() {
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MIN_FILTER, GL_NEAREST_MIPMAP_NEAREST);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_MAG_FILTER, GL_NEAREST);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_S, GL_CLAMP_TO_EDGE);
		glTexParameteri(GL_TEXTURE_2D, GL_TEXTURE_WRAP_T, GL_CLAMP_TO_EDGE);
		glGenerateMipmap(GL_TEXTURE_2D);
	}

	/** Copies a rectangle measured in pixels from the top-left of this image. */
	public Texture subTexture(int x, int y, int width, int height) {
		if(id == 0) throw new IllegalStateException("Texture has been destroyed");
		if(x < 0 || y < 0 || width <= 0 || height <= 0
				|| x > this.width - width || y > this.height - height) {
			throw new IllegalArgumentException("Crop must fit inside the texture");
		}

		int previousFramebuffer = glGetInteger(GL_READ_FRAMEBUFFER_BINDING);
		int previousTexture = glGetInteger(GL_TEXTURE_BINDING_2D);
		int framebuffer = glGenFramebuffers();
		try {
			glBindFramebuffer(GL_READ_FRAMEBUFFER, framebuffer);
			glFramebufferTexture2D(GL_READ_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_TEXTURE_2D, id, 0);
			glReadBuffer(GL_COLOR_ATTACHMENT0);
			if(glCheckFramebufferStatus(GL_READ_FRAMEBUFFER) != GL_FRAMEBUFFER_COMPLETE) {
				throw new IllegalStateException("Could not read the texture for cropping");
			}

			int croppedId = glGenTextures();
			glBindTexture(GL_TEXTURE_2D, croppedId);
			glCopyTexImage2D(GL_TEXTURE_2D, 0, GL_RGBA8, x, this.height - y - height, width, height, 0);
			configureTexture();
			return new Texture(croppedId, width, height);
		} finally {
			glBindTexture(GL_TEXTURE_2D, previousTexture);
			glBindFramebuffer(GL_READ_FRAMEBUFFER, previousFramebuffer);
			glDeleteFramebuffers(framebuffer);
		}
	}

	public void bind(int unit) {
		glActiveTexture(GL_TEXTURE0 + unit);
		glBindTexture(GL_TEXTURE_2D, id);
	}

	public void destroy() {
		glDeleteTextures(id);
		id = 0;
	}

	public int getWidth() { return width; }
	public int getHeight() { return height; }

}
