package ru.timetracker;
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

class MainTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    @TempDir Path temp;
    String execute(String input) {
        InputStream oldIn=System.in;PrintStream oldOut=System.out;ByteArrayOutputStream b=new ByteArrayOutputStream();
        try(PrintStream capture=new PrintStream(b,true,StandardCharsets.UTF_8)){
            System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));System.setOut(capture);
            Main.main(new String[]{temp.toString()});return b.toString(StandardCharsets.UTF_8);
        }finally{System.setIn(oldIn);System.setOut(oldOut);}
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"exit", "create", "list", "history", "unknown", "persistent"})
    void mainEntry(String scenario) throws Exception {
        switch (scenario) {
            case "exit" -> { assertTrue(execute("0\n").contains("0 Выход")); }
            case "create" -> { assertTrue(execute("1\nУчёба\n0\n").contains("Создана задача")); assertTrue(Files.exists(temp.resolve("tasks.tsv"))); }
            case "list" -> { assertTrue(execute("2\n0\n").contains("Нет задач")); }
            case "history" -> { assertTrue(execute("6\n0\n").contains("История пуста")); }
            case "unknown" -> { assertTrue(execute("x\n0\n").contains("Неизвестная команда")); }
            case "persistent" -> { execute("1\nУчёба\n0\n"); assertTrue(execute("2\n0\n").contains("Учёба")); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
