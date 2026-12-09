package net.meowsers.peach.utils;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

public class Timer {
	private static final long NANOS_PER_SECOND = TimeUnit.SECONDS.toNanos(1);
	private static final ArrayDeque<Long> frameTimes = new ArrayDeque<>();
	private static final List<Task> scheduledTasks = new ArrayList<>();

	private static long startTime;
	private static long currentTime;
	private static long lastTime;
	private static long fpsHistory = NANOS_PER_SECOND;
	
	public static void init() {
		exit();
		startTime = currentTime = lastTime = System.nanoTime();
		fpsHistory = NANOS_PER_SECOND;
	}
	
	public static void update() {
		lastTime = currentTime;
		currentTime = System.nanoTime();

		if (frameTimes.isEmpty() || currentTime != frameTimes.getLast()) {
			frameTimes.addLast(currentTime);
		}
		while (frameTimes.size() > 2 && currentTime - frameTimes.getFirst() > fpsHistory) {
			Long oldest = frameTimes.removeFirst();
			if (currentTime - frameTimes.getFirst() < fpsHistory) {
				frameTimes.addFirst(oldest);
				break;
			}
		}
	}

	public static Task every(long milliseconds, Runnable action) {
		Task task = new Task(intervalNanos(milliseconds), Objects.requireNonNull(action));
		scheduledTasks.add(task);
		return task;
	}

	public static void runScheduledTasks() {
		int taskCount = scheduledTasks.size();
		try {
			for (int i = 0; i < taskCount; i++) {
				Task task = scheduledTasks.get(i);
				long overdue = currentTime - task.nextRun;
				if (!task.cancelled && overdue >= 0) {
					task.nextRun = currentTime - overdue % task.interval + task.interval;
					task.action.run();
				}
			}
		} finally {
			scheduledTasks.removeIf(task -> task.cancelled);
		}
	}

	public static float averageFPS(long milliseconds) {
		long interval = intervalNanos(milliseconds);
		fpsHistory = Math.max(fpsHistory, interval);
		if (frameTimes.size() < 2) {
			return 0f;
		}

		Iterator<Long> samples = frameTimes.descendingIterator();
		long newer = samples.next();
		long remaining = interval;
		double frames = 0;
		while (remaining > 0 && samples.hasNext()) {
			long older = samples.next();
			long duration = newer - older;
			long overlap = Math.min(remaining, duration);
			frames += (double) overlap / duration;
			remaining -= overlap;
			newer = older;
		}

		return (float) (frames * NANOS_PER_SECOND / (interval - remaining));
	}

	private static long intervalNanos(long milliseconds) {
		if (milliseconds <= 0) {
			throw new IllegalArgumentException("Milliseconds must be positive");
		}
		return TimeUnit.MILLISECONDS.toNanos(milliseconds);
	}

	public static void exit() {
		scheduledTasks.clear();
		frameTimes.clear();
	}
	
	public static long startTime() { return startTime; }
	public static float deltaTime() { return (currentTime - lastTime) / 1_000_000_000f; }
	public static float fps() {return 1 / deltaTime(); }
	public static float fps(float deltaTime) { return 1 / deltaTime; }

	public static final class Task {
		private final long interval;
		private final Runnable action;
		private long nextRun;
		private boolean cancelled;

		private Task(long interval, Runnable action) {
			this.interval = interval;
			this.action = action;
			nextRun = System.nanoTime() + interval;
		}

		public void cancel() {
			cancelled = true;
		}
	}
}
