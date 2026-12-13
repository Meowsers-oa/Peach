package net.meowsers.peach.core;

import java.util.Objects;

import net.meowsers.peach.input.Input;
import net.meowsers.peach.rendering.Renderer;
import net.meowsers.peach.utils.Timer;

public final class Peach {
	private static Game game;
	private static Window window;
	private static boolean running;

	private Peach() {}

	public static void run(Game game, int width, int height, String title) {
		if(running) throw new IllegalStateException("Peach is already running!");
		Peach.game = Objects.requireNonNull(game);
		init(width, height, title);
		while(running && window.isOpen()) {
			update();
			if(running && window.isOpen()) render();
		}
		exit();
	}

	private static void init(int width, int height, String title) {
		window = new Window(width, height, title);
		game.setWindow(window);
		Renderer.init();
		Input.attach(window.getHandle());
		Timer.init();
		running = true;
		game.init();
	}

	private static void update() {
		window.pollEvents();
		Input.update();
		if(!running || !window.isOpen()) return;
		Timer.update();
		Timer.runScheduledTasks();
		if(running && window.isOpen()) game.update(Timer.deltaTime());
	}

	private static void render() {
		window.clear();
		Renderer.beginBatch();
		game.render();
		Renderer.endFrame(window.getWidth(), window.getHeight());
		window.swapBuffers();
	}

	private static void exit() {
		game.exit();
		Timer.exit();
		Input.reset();
		Renderer.destroy();
		window.exit();
		running = false;
		window = null;
		game = null;
	}

	public static boolean isRunning() { return running; }
	public static void requestExit() { running = false; }
	public static Game game() { return game; }
}
