package net.meowsers.peach.core;

import static org.lwjgl.opengl.GL41.*;

final class RenderTarget {
	final int width, height;
	private final int framebuffer, color, depth;

	RenderTarget(int width, int height) {
		this.width = width;
		this.height = height;
		framebuffer = glGenFramebuffers();
		color = glGenRenderbuffers();
		depth = glGenRenderbuffers();

		glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
		glBindRenderbuffer(GL_RENDERBUFFER, color);
		glRenderbufferStorage(GL_RENDERBUFFER, GL_RGBA8, width, height);
		glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_COLOR_ATTACHMENT0, GL_RENDERBUFFER, color);
		glBindRenderbuffer(GL_RENDERBUFFER, depth);
		glRenderbufferStorage(GL_RENDERBUFFER, GL_DEPTH_COMPONENT24, width, height);
		glFramebufferRenderbuffer(GL_FRAMEBUFFER, GL_DEPTH_ATTACHMENT, GL_RENDERBUFFER, depth);

		int status = glCheckFramebufferStatus(GL_FRAMEBUFFER);
		glBindRenderbuffer(GL_RENDERBUFFER, 0);
		glBindFramebuffer(GL_FRAMEBUFFER, 0);
		if (status != GL_FRAMEBUFFER_COMPLETE) {
			destroy();
			throw new IllegalStateException("Could not create render target: " + status);
		}
	}

	void bind() {
		glBindFramebuffer(GL_FRAMEBUFFER, framebuffer);
		glViewport(0, 0, width, height);
	}

	void present(int windowWidth, int windowHeight) {
		glBindFramebuffer(GL_DRAW_FRAMEBUFFER, 0);
		glBindFramebuffer(GL_READ_FRAMEBUFFER, framebuffer);
		if (windowWidth > 0 && windowHeight > 0) {
			double scale = Math.min((double) windowWidth / width, (double) windowHeight / height);
			int scaledWidth = Math.max(1, (int) Math.round(width * scale));
			int scaledHeight = Math.max(1, (int) Math.round(height * scale));
			int left = (windowWidth - scaledWidth) / 2;
			int bottom = (windowHeight - scaledHeight) / 2;
			glClearBufferfv(GL_COLOR, 0, new float[] {0, 0, 0, 1});
			glBlitFramebuffer(0, 0, width, height, left, bottom, left + scaledWidth, bottom + scaledHeight,
					GL_COLOR_BUFFER_BIT, GL_NEAREST);
		}
		glBindFramebuffer(GL_FRAMEBUFFER, 0);
		glViewport(0, 0, windowWidth, windowHeight);
	}

	void destroy() {
		glDeleteFramebuffers(framebuffer);
		glDeleteRenderbuffers(color);
		glDeleteRenderbuffers(depth);
	}
}
