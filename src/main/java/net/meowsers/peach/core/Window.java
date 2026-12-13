package net.meowsers.peach.core;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL41.*;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

public class Window {
	private final long handle;
	private int width, height;
	private final GLFWErrorCallback errorCallback;

	public Window(int width, int height, String title) {
		this.width = width;
		this.height = height;
		errorCallback = GLFWErrorCallback.createPrint(System.err);
		errorCallback.set();
		if(!glfwInit()) throw new IllegalStateException("Could not initialize GLFW!");
		glfwDefaultWindowHints();
		glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
		glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 1);
		glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
		glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
		handle = glfwCreateWindow(width, height, title, 0, 0);
		if(handle == 0) throw new IllegalStateException("Could not create window!");
		glfwMakeContextCurrent(handle);
		GL.createCapabilities();
		glfwSwapInterval(1);

		int[] framebufferWidth = new int[1], framebufferHeight = new int[1];
		glfwGetFramebufferSize(handle, framebufferWidth, framebufferHeight);
		glViewport(0, 0, framebufferWidth[0], framebufferHeight[0]);
		glfwSetFramebufferSizeCallback(handle, (window, w, h) -> glViewport(0, 0, w, h));
		glfwSetWindowSizeCallback(handle, (window, w, h) -> { this.width = w; this.height = h; });
		glClearColor(0.12f, 0.14f, 0.17f, 1);
	}

	public void pollEvents() { glfwPollEvents(); }
	public void clear() { glClear(GL_COLOR_BUFFER_BIT); }
	public void swapBuffers() { glfwSwapBuffers(handle); }
	public boolean isOpen() { return !glfwWindowShouldClose(handle); }
	public void close() { glfwSetWindowShouldClose(handle, true); }
	public long getHandle() { return this.handle; }
	public int getWidth() { return this.width; }
	public int getHeight() { return this.height; }

	public void exit() {
		Callbacks.glfwFreeCallbacks(handle);
		glfwDestroyWindow(handle);
		GL.setCapabilities(null);
		glfwTerminate();
		glfwSetErrorCallback(null);
		errorCallback.free();
	}
}
