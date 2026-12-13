package net.meowsers;

import static org.lwjgl.glfw.GLFW.*;
import static org.lwjgl.opengl.GL41.*;

import java.awt.Color;

import org.lwjgl.glfw.Callbacks;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.opengl.GL;

import net.meowsers.peach.input.Input;
import net.meowsers.peach.rendering.Render;
import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.utils.Timer;

public class Main {
	private long window;
	private int width = 1000, height = 625;
	private GLFWErrorCallback errorCallback;

	public static void main(String[] args) {
		Main main = new Main();
		main.init();
		while(!glfwWindowShouldClose(main.window)) main.update();
		main.exit();
	}

	private void init() {
		errorCallback = GLFWErrorCallback.createPrint(System.err);
		errorCallback.set();
		if(!glfwInit()) throw new IllegalStateException("Could not initialize GLFW!");
		glfwDefaultWindowHints();
		glfwWindowHint(GLFW_CONTEXT_VERSION_MAJOR, 4);
		glfwWindowHint(GLFW_CONTEXT_VERSION_MINOR, 1);
		glfwWindowHint(GLFW_OPENGL_PROFILE, GLFW_OPENGL_CORE_PROFILE);
		glfwWindowHint(GLFW_OPENGL_FORWARD_COMPAT, GLFW_TRUE);
		window = glfwCreateWindow(width, height, "Peach", 0, 0);
		if(window == 0) throw new IllegalStateException("Could not create window!");
		glfwMakeContextCurrent(window);
		GL.createCapabilities();
		glfwSwapInterval(1);

		int[] framebufferWidth = new int[1], framebufferHeight = new int[1];
		glfwGetFramebufferSize(window, framebufferWidth, framebufferHeight);
		glViewport(0, 0, framebufferWidth[0], framebufferHeight[0]);
		glfwSetFramebufferSizeCallback(window, (handle, w, h) -> glViewport(0, 0, w, h));
		glfwSetWindowSizeCallback(window, (handle, w, h) -> { width = w; height = h; });
		glClearColor(0.12f, 0.14f, 0.17f, 1);
		Renderer.init();
		Input.attach(window);
		Timer.init();
	}

	private void update() {
		glfwPollEvents();
		Input.update();
		Timer.update();
		Timer.runScheduledTasks();
		glClear(GL_COLOR_BUFFER_BIT);
		Renderer.beginBatch();

		Render.rect(40, 40, 160, 100, Render.DEFAULT_TEX, new Color(238, 153, 125));
		Render.triangle(240, 140, 320, 40, 400, 140, Render.DEFAULT_TEX, new Color(125, 183, 166));
		Render.text("Peach", 40, 180, 32, Color.WHITE);

		Renderer.endFrame(width, height);
		glfwSwapBuffers(window);
	}

	private void exit() {
		Timer.exit();
		Input.reset();
		Renderer.destroy();
		Callbacks.glfwFreeCallbacks(window);
		glfwDestroyWindow(window);
		GL.setCapabilities(null);
		glfwTerminate();
		glfwSetErrorCallback(null);
		errorCallback.free();
	}
}
