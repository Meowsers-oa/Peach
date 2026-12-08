package net.meowsers.peach.core;

import java.awt.Color;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL41;

import net.meowsers.peach.input.Input;


public class Window {
	private final long handle; 
	
	private int width, height, fWidth, fHeight, x, y;
	private String title;
	private Color bgColor = Color.BLACK;
	
	public Window(int width, int height, String title) {
		this.width = width;
		this.height = height;
		this.title = title;
		if(!Peach.isRunning()) throw new IllegalStateException("Could not create window: Peach not initialized!");
		
		GLFW.glfwDefaultWindowHints();
		GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MAJOR, 4);
		GLFW.glfwWindowHint(GLFW.GLFW_CONTEXT_VERSION_MINOR, 1);
		GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_PROFILE, GLFW.GLFW_OPENGL_CORE_PROFILE);
		GLFW.glfwWindowHint(GLFW.GLFW_OPENGL_FORWARD_COMPAT, 1);
		
		this.handle = GLFW.glfwCreateWindow(width, height, title, 0l, 0l);
		if(this.handle == 0) throw new IllegalStateException("Could not create window!");
		
		GLFW.glfwMakeContextCurrent(this.handle);
		GL.createCapabilities();
		
		GLFW.glfwSetFramebufferSizeCallback(this.handle, this::onFramebufferResize);
		GLFW.glfwSetWindowSizeCallback(this.handle, this::onWindowResize);
		
		GLFW.glfwSetWindowPos(this.handle, x, y);
		int[] fWidthArr = new int[1];
		int[] fHeightArr = new int[1];
		GLFW.glfwGetFramebufferSize(this.handle, fWidthArr, fHeightArr);
		this.fWidth = fWidthArr[0];
		this.fHeight = fHeightArr[0];
		
		GL41.glViewport(0, 0, fWidth, fHeight);
		GLFW.glfwSwapInterval(1); // VSync
		Input.attach(this.handle);
	}
	
	private void onFramebufferResize(long handle, int width, int height) {
		this.fWidth = width;
		this.fHeight = height;
	}
	
	private void onWindowResize(long handle, int width, int height) {
		this.width = width;
		this.height = height;
	}
	
	void beginFrame() {
		GL41.glViewport(0, 0, fWidth, fHeight);
		clear();
	}

	void finishFrame() {
		GLFW.glfwSwapBuffers(this.handle);
	}

	private void clear() {
		GL41.glClearColor(bgColor.getRed() / 255f, bgColor.getGreen() / 255f, bgColor.getBlue() / 255f, bgColor.getAlpha() / 255f);
		GL41.glClear(GL41.GL_COLOR_BUFFER_BIT | GL41.GL_DEPTH_BUFFER_BIT);
	}
	
	public void exit() {
		Callbacks.glfwFreeCallbacks(this.handle);
		Input.reset();
		GLFW.glfwDestroyWindow(this.handle);
		GL.setCapabilities(null);
	}
	
	
	// The reason why there are not specific getX, getHeight etc methods
	// is just cuz I'm too lazy ok leave me alone. I'd rather write this
	public void setDimensions(int width, int height) {
		this.width = width;
		this.height = height;
		GLFW.glfwSetWindowSize(this.handle, width, height);
	}

	public void setPosition(int x, int y) {
		this.x = x; 
		this.y = y;
		GLFW.glfwSetWindowPos(this.handle, x, y);
	}
	public void setTitle(String title) {
		this.title = title;
		GLFW.glfwSetWindowTitle(this.handle, title);
	}
	public void setBgColor(Color color) { this.bgColor = color; }
	public void close() {GLFW.glfwSetWindowShouldClose(this.handle, true);}
	
	public int getX() {return this.x;}
	public int getY() {return this.y;}
	public int getWidth() {return this.width;}
	public int getHeight() {return this.height;}
	public int getFWidth() {return this.fWidth;}
	public int getFHeight() {return this.fHeight;}
	public String getTitle() {return this.title;}
	public Color getColor() {return this.bgColor;}
	public boolean isOpen() { return !GLFW.glfwWindowShouldClose(this.handle); }
}
