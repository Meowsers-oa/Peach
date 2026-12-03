package net.meowsers.peach.core;

import org.lwjgl.glfw.GLFW;

import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.utils.Timer;

public class Peach {
	private static boolean running = false;
	private static Application app;
	private static float dt;
	
	public static void run(Application app, int width, int height, String title) {
		try {
			init(app, width, height, title);
			update();
		} catch (Exception e) {
			e.printStackTrace();
		} finally {
			exit();
		}
	}

	
	private static void init(Application app, int width, int height, String title) {
		if(!GLFW.glfwInit()) throw new IllegalStateException("Could not initialize glfw!");
		running = true;
		Timer.init();
		app.internalInit(width, height, title);
		Renderer.init();
		Peach.app = app;
	}
	
	private static void update() {
		while(running) {
			Timer.update();
			dt = Timer.deltaTime();
			running = app.window().isOpen(); // Might want to change this a bit later if some other systems depend on the engine running, but we'll see
			Renderer.beginBatch();
			
			app.internalUpdate(dt);
			
			int width = app.window().getWidth();
			int height = app.window().getHeight();
			if(width <= 0 || height <= 0) continue;

			Renderer.getShader().bind();
			Renderer.getShader().send2f("windowSize", width, height);
			Renderer.drawBatch();
		}
	}
	
	private static void exit() {
		app.internalExit();
		app.window().exit();
		running = false;
		GLFW.glfwTerminate();
	}
	
	
	public static boolean isRunning() { return running; }
	public static void requestExit() {
		// maybe I'll utilize this more in the future, we'll see
		// I just thought it might be useful in a way
		// Like I suppose an app could request to exit, but maybe the 
		// engine is still doing something. so it like close the app itself
		// but the engine will finish whatever it's doing before finishing
		// but idk
		running = false;
	}
}
