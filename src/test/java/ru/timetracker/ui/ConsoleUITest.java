package ru.timetracker.ui;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import ru.timetracker.service.*;
import ru.timetracker.ui.*;
import ru.timetracker.support.*;
import java.util.*;
import java.time.*;
import java.io.*;
import java.nio.file.*;
import java.nio.charset.StandardCharsets;

class ConsoleUITest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Fixtures.MemoryRepository r=new Fixtures.MemoryRepository();
    TrackerFacade f=new TrackerFacade(r,new Fixtures.MutableClock());
    String run(String commands) {
        PrintStream original=System.out; ByteArrayOutputStream out=new ByteArrayOutputStream();
        try (PrintStream capture=new PrintStream(out,true,StandardCharsets.UTF_8); Scanner in=new Scanner(commands)) {
            System.setOut(capture); new ConsoleUI(f,in).run();
            return out.toString(StandardCharsets.UTF_8);
        } finally {System.setOut(original);}
    }
    String menu(){
        PrintStream original=System.out; ByteArrayOutputStream out=new ByteArrayOutputStream();
        try (PrintStream capture=new PrintStream(out,true,StandardCharsets.UTF_8);Scanner in=new Scanner("")) {
          System.setOut(capture);new ConsoleUI(f,in).showMenu();return out.toString(StandardCharsets.UTF_8);
        } finally{System.setOut(original);}
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"create", "list", "start", "elapsed", "stop", "report", "exit"})
    void showMenu(String scenario) throws Exception {
        switch (scenario) {
            case "create" -> { assertTrue(menu().contains("1 Создать задачу")); }
            case "list" -> { assertTrue(menu().contains("2 Список")); }
            case "start" -> { assertTrue(menu().contains("3 Старт")); }
            case "elapsed" -> { assertTrue(menu().contains("4 Время")); }
            case "stop" -> { assertTrue(menu().contains("5 Стоп")); }
            case "report" -> { assertTrue(menu().contains("7 Отчёт")); }
            case "exit" -> { assertTrue(menu().contains("0 Выход")); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"exit", "create", "emptyList", "unknown", "invalidStart", "activeExit", "emptyHistory"})
    void runScenarios(String scenario) throws Exception {
        switch (scenario) {
            case "exit" -> { assertTrue(run("0\n").contains("0 Выход")); }
            case "create" -> { assertTrue(run("1\nУчёба\n0\n").contains("Создана задача")); assertEquals("Учёба",r.tasks.get(0).name()); }
            case "emptyList" -> { assertTrue(run("2\n0\n").contains("Нет задач")); }
            case "unknown" -> { assertTrue(run("bad\n0\n").contains("Неизвестная команда")); }
            case "invalidStart" -> { assertTrue(run("3\nbad\n0\n").contains("Ошибка:")); }
            case "activeExit" -> { r.tasks.add(new Task(A,"A")); String out=run("3\n"+A+"\n0\n5\n0\n"); assertTrue(out.contains("Сначала остановите таймер")); assertEquals(1,r.sessions.size()); }
            case "emptyHistory" -> { assertTrue(run("6\n0\n").contains("История пуста")); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
