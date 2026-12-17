package ru.timetracker.service;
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

class CsvReportFormatterTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    Report one(){return new Report(Map.of(A,Duration.ofSeconds(11)),Duration.ofSeconds(11));}
    Report two(){Map<UUID,Duration> m=new LinkedHashMap<>();m.put(A,Duration.ofSeconds(4));m.put(B,Duration.ofSeconds(2));return new Report(m,Duration.ofSeconds(6));}
    ReportFormatter f=new CsvReportFormatter();

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"empty", "one", "fallback", "quotes", "separator", "two"})
    void format(String scenario) throws Exception {
        switch (scenario) {
            case "empty" -> { assertEquals("Задача;Секунды\nИтого;0",f.format(new Report(Map.of(),Duration.ZERO),Map.of())); }
            case "one" -> { assertEquals("Задача;Секунды\n\"Учёба\";11\nИтого;11",f.format(one(),Map.of(A,"Учёба"))); }
            case "fallback" -> { assertTrue(f.format(one(),Map.of()).contains("\""+A+"\";11")); }
            case "quotes" -> { assertTrue(f.format(one(),Map.of(A,"a\"b")).contains("\"a\"\"b\";11")); }
            case "separator" -> { assertTrue(f.format(one(),Map.of(A,"a;b")).contains("\"a;b\";11")); }
            case "two" -> { assertEquals("Задача;Секунды\n\"A\";4\n\"B\";2\nИтого;6",f.format(two(),Map.of(A,"A",B,"B"))); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
