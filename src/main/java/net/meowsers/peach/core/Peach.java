package net.meowsers.peach.core;

import java.util.Objects;

import net.meowsers.peach.audio.AudioHandler;

import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.input.Input;
import net.meowsers.peach.utils.Timer;

import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;

public final class Peach {
	private static boolean running;
	private static Game app;
	private static GLFWErrorCallback errorCallback, previousCallback;

	public static void run(Game app, int width, int height, String title) {
		Objects.requireNonNull(app);
		init(app, width, height, title);
		update();
		exit();
	}

	private static void init(Game app, int width, int height, String title) {
		Peach.app = app;
		System.out.println(app == null ? "null" : "not null");
		if (running) throw new IllegalStateException("Peach is already running!");
		Peach.app = app;
		errorCallback = GLFWErrorCallback.createPrint(System.err);
		previousCallback = GLFW.glfwSetErrorCallback(errorCallback);
		if (!GLFW.glfwInit()) throw new IllegalStateException("Could not initialize GLFW!");
		running = true;
		Timer.init();
		app.internalInit(width, height, title);
	}

	private static void update() {
		Window window = app.window();
		while (running && window.isOpen()) {
			GLFW.glfwPollEvents();
			Input.update();
			if (!running || !window.isOpen()) break;
			
			Timer.update();
			Timer.runScheduledTasks();
			
			app.internalUpdate(Timer.deltaTime());
			
			window.beginFrame();
			Renderer.beginBatch();
			app.render();
			Renderer.endFrame(window.getRenderWidth(), window.getRenderHeight());
			window.finishFrame();
		}
	}

	private static void exit() {
		app.exit();
		Timer.exit();
		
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
	public static Game game() { return Peach.app; }
}
