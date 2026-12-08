package net.meowsers.peach.core;

import java.util.Objects;

import net.meowsers.peach.audio.AudioHandler;

import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.input.Input;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;

public final class Peach {
	private static boolean running;
	private static Game app;
	private static GLFWErrorCallback errorCallback, previousCallback;

	public static void run(Game app, int width, int height, String title) {
		init(app, width, height, title);
		update();
		exit();
	}

	private static void init(Game app, int width, int height, String title) {
		Objects.requireNonNull(app);
		if (running) throw new IllegalStateException("Peach is already running!");
		Peach.app = app;
		errorCallback = GLFWErrorCallback.createPrint(System.err);
		previousCallback = GLFW.glfwSetErrorCallback(errorCallback);
		if (!GLFW.glfwInit()) throw new IllegalStateException("Could not initialize GLFW!");
		running = true;
		app.internalInit(width, height, title);
	}

	private static void update() {
		Window window = app.window();
		double lastTime = GLFW.glfwGetTime();
		while (running && window.isOpen()) {
			GLFW.glfwPollEvents();
			Input.update();
			if (!running || !window.isOpen()) break;
			
			double now = GLFW.glfwGetTime();
			float dt = (float) (now - lastTime);
			lastTime = now;
			
			app.update(dt);
			
			window.beginFrame();
			Renderer.beginBatch();
			app.render();
			Renderer.endFrame(window.getWidth(), window.getHeight());
			window.finishFrame();
		}
	}

	private static void exit() {
		app.exit();
		
		Assets.clear();
		
		AudioHandler.exit();
		Renderer.destroy();
		app.window().exit();
		running = false;
		GLFW.glfwTerminate();
		GLFW.glfwSetErrorCallback(previousCallback);
		errorCallback.free();
	}
	
	public static boolean isRunning() { return running; }
	public static void requestExit() { running = false; }
}
