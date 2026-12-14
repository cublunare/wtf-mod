package ru.chtozdes.wtf.core;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntPredicate;

/** Временные эффекты: тикают заданное время и гарантированно убирают за собой. */
public class Scheduler {
	private static final class Task {
		final int duration;
		final IntPredicate tick;
		final Runnable end;
		int age;

		Task(int duration, IntPredicate tick, Runnable end) {
			this.duration = duration;
			this.tick = tick;
			this.end = end;
		}
	}

	private final Map<String, Task> tasks = new LinkedHashMap<>();
	private final java.util.function.Consumer<Throwable> errors;

	public Scheduler(java.util.function.Consumer<Throwable> errors) {
		this.errors = errors;
	}

	public boolean isRunning(String key) {
		return tasks.containsKey(key);
	}

	/**
	 * @param tick вызывается каждый тик с возрастом эффекта; false — закончить досрочно
	 * @return false, если эффект с таким ключом уже идёт
	 */
	public boolean start(String key, int durationTicks, IntPredicate tick, Runnable end) {
		if (tasks.containsKey(key)) return false;
		tasks.put(key, new Task(durationTicks, tick, end));
		return true;
	}

	public void tick() {
		for (Map.Entry<String, Task> entry : new ArrayList<>(tasks.entrySet())) {
			Task task = entry.getValue();
			if (tasks.get(entry.getKey()) != task) continue;
			boolean keep;
			try {
				keep = task.tick.test(task.age) && ++task.age < task.duration;
			} catch (RuntimeException e) {
				errors.accept(e);
				keep = false;
			}
			if (!keep) stop(entry.getKey());
		}
	}

	public void stop(String key) {
		Task task = tasks.remove(key);
		if (task == null) return;
		try {
			task.end.run();
		} catch (RuntimeException e) {
			errors.accept(e);
		}
	}

	public void stopAll() {
		List<String> keys = new ArrayList<>(tasks.keySet());
		keys.forEach(this::stop);
	}

	public int size() {
		return tasks.size();
	}
}
