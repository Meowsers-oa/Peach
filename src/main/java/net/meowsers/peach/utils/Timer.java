package net.meowsers.peach.utils;

public class Timer {
	private static long startTime;
	private static long currentTime;
	private static long lastTime;
	private static long frames = 0;
	private static long fps;
	
	public static void init() {
		startTime = System.nanoTime();
		currentTime = startTime;
	}
	
	public static void update() {
		frames++;
		lastTime = currentTime;
		currentTime = System.nanoTime();
	}
	
	public static long startTime() { return startTime; }
	public static float deltaTime() { return (currentTime - lastTime) / 1000000000; }
	public static float fps() {return 1 / deltaTime(); }
	public static float fps(float deltaTime) { return 1 / deltaTime; }
	
}
