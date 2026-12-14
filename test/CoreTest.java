import ru.chtozdes.wtf.config.WtfConfig;
import ru.chtozdes.wtf.core.EventPicker;
import ru.chtozdes.wtf.core.Scheduler;

import java.util.*;

/** Тесты логики без Minecraft (нужен только gson.jar):
 *  javac -encoding UTF-8 -cp gson.jar -d out src/main/java/ru/chtozdes/wtf/{core,config}/*.java test/CoreTest.java
 *  java -cp out:gson.jar CoreTest   (в Windows разделитель «;») */
public class CoreTest {
	static int checks;

	static void check(boolean ok, String what) {
		checks++;
		if (!ok) throw new AssertionError(what);
	}

	public static void main(String[] args) throws Exception {
		List<EventPicker.Candidate> all = new ArrayList<>();
		for (int i = 0; i < 18; i++) all.add(new EventPicker.Candidate("e" + i, 1 + i % 5));
		all.add(new EventPicker.Candidate("zero", 0));
		EventPicker picker = new EventPicker();
		UUID player = UUID.randomUUID();
		Random random = new Random(1);
		Deque<String> last = new ArrayDeque<>();
		for (int i = 0; i < 5000; i++) {
			String id = picker.pick(player, all, Set.of(), i, 0, 6, random);
			check(id != null && !id.equals("zero"), "вес 0 не выбирается");
			check(!last.contains(id), "повтор внутри истории: " + id);
			picker.remember(player, id, i);
			last.addFirst(id);
			if (last.size() > 6) last.removeLast();
		}
		picker.clear();
		List<EventPicker.Candidate> one = List.of(new EventPicker.Candidate("a", 1));
		check("a".equals(picker.pick(player, one, Set.of(), 0, 100, 6, random)), "первый выбор");
		picker.remember(player, "a", 0);
		check(picker.pick(player, one, Set.of(), 1000, 100, 0, random) == null, "глобальный повтор запрещён");
		picker.remember(player, "b", 1);
		check(picker.pick(player, one, Set.of(), 50, 100, 0, random) == null, "перезарядка");
		check("a".equals(picker.pick(player, one, Set.of(), 100, 100, 0, random)), "перезарядка кончилась");
		check(picker.pick(player, one, Set.of("a"), 100, 0, 0, random) == null, "исключения");

		List<Throwable> errors = new ArrayList<>();
		Scheduler scheduler = new Scheduler(errors::add);
		int[] ticks = {0}, ends = {0};
		check(scheduler.start("x", 3, age -> { ticks[0]++; return true; }, () -> ends[0]++), "старт");
		check(!scheduler.start("x", 3, age -> true, () -> {}), "дубликат");
		for (int i = 0; i < 10; i++) scheduler.tick();
		check(ticks[0] == 3 && ends[0] == 1 && scheduler.size() == 0, "длительность и однократное завершение");
		scheduler.start("boom", 100, age -> { throw new IllegalStateException(); }, () -> ends[0]++);
		scheduler.tick();
		check(errors.size() == 1 && ends[0] == 2 && scheduler.size() == 0, "ошибка не роняет сервер, уборка выполнена");
		scheduler.start("parent", 100, age -> { scheduler.start("child" + age, 5, a -> true, () -> {}); scheduler.stop("parent"); return true; }, () -> ends[0]++);
		scheduler.tick();
		check(ends[0] == 3 && scheduler.size() == 1, "изменение во время тика");
		scheduler.stopAll();
		check(scheduler.size() == 0, "stopAll");
		java.nio.file.Path dir = java.nio.file.Files.createTempDirectory("wtf");
		java.nio.file.Path file = dir.resolve("wtf.json");
		java.nio.file.Files.writeString(file, "{\"insanityLevel\": 99, \"minIntervalSeconds\": 500, \"maxIntervalSeconds\": 10, \"events\": null}");
		WtfConfig config = WtfConfig.load(file);
		check(config.insanityLevel == 4 && config.maxIntervalSeconds == 500 && config.events != null, "исправление значений");
		config.save(file);
		check(WtfConfig.load(file).minIntervalSeconds == 500, "сохранение и чтение");
		java.nio.file.Files.writeString(file, "{ сломано");
		check(WtfConfig.load(file).insanityLevel == 2 && java.nio.file.Files.exists(dir.resolve("wtf.json.broken")), "повреждённый файл");
		System.out.println("OK, проверок: " + checks);
	}
}
