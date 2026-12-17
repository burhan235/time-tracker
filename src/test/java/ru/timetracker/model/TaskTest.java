package ru.timetracker.model;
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

class TaskTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"one", "max100", "blank", "over100", "nullName", "nullId"})
    void constructorValidation(String scenario) throws Exception {
        switch (scenario) {
            case "one" -> { assertEquals("A",new Task(A,"A").name()); }
            case "max100" -> { assertEquals(100,new Task(A,"x".repeat(100)).name().length()); }
            case "blank" -> { assertThrows(IllegalArgumentException.class,()->new Task(A,"  ")); }
            case "over100" -> { assertThrows(IllegalArgumentException.class,()->new Task(A,"x".repeat(101))); }
            case "nullName" -> { assertThrows(IllegalArgumentException.class,()->new Task(A,null)); }
            case "nullId" -> { assertThrows(IllegalArgumentException.class,()->new Task(null,"A")); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"id1", "id2", "id3", "id4", "id5", "id6"})
    void getId(String scenario) throws Exception {
        switch (scenario) {
            case "id1" -> { UUID id=new UUID(0,1); assertEquals(id,new Task(id,"Задача").getId()); }
            case "id2" -> { UUID id=new UUID(0,2); assertEquals(id,new Task(id,"Задача").getId()); }
            case "id3" -> { UUID id=new UUID(0,3); assertEquals(id,new Task(id,"Задача").getId()); }
            case "id4" -> { UUID id=new UUID(0,4); assertEquals(id,new Task(id,"Задача").getId()); }
            case "id5" -> { UUID id=new UUID(0,5); assertEquals(id,new Task(id,"Задача").getId()); }
            case "id6" -> { UUID id=new UUID(0,6); assertEquals(id,new Task(id,"Задача").getId()); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"name1", "name2", "name3", "name4", "name5", "name6"})
    void getName(String scenario) throws Exception {
        switch (scenario) {
            case "name1" -> { String name="A"; assertEquals(name,new Task(A,name).getName()); }
            case "name2" -> { String name="Учёба"; assertEquals(name,new Task(A,name).getName()); }
            case "name3" -> { String name="x".repeat(100); assertEquals(name,new Task(A,name).getName()); }
            case "name4" -> { String name="A B"; assertEquals(name,new Task(A,name).getName()); }
            case "name5" -> { String name="данные;1"; assertEquals(name,new Task(A,name).getName()); }
            case "name6" -> { String name="123"; assertEquals(name,new Task(A,name).getName()); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
