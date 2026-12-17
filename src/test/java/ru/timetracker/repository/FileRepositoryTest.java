package ru.timetracker.repository;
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

class FileRepositoryTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    @TempDir Path temp;
    FileRepository r;
    @BeforeEach void setup(){ r=new FileRepository(temp.resolve("data")); }
    Task a=new Task(A,"Учёба"), b=new Task(B,"Работа");
    void seed() throws IOException { r.saveTask(a); r.saveTask(b); }
    Path tasks(){return temp.resolve("data/tasks.tsv");}
    Path sessions(){return temp.resolve("data/sessions.tsv");}

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"missing", "one", "multiple", "unicode", "corrupt", "duplicate"})
    void loadTasks(String scenario) throws Exception {
        switch (scenario) {
            case "missing" -> { assertTrue(r.loadTasks().isEmpty()); }
            case "one" -> { r.saveTask(a); assertEquals(List.of(a),r.loadTasks()); }
            case "multiple" -> { seed(); assertEquals(List.of(a,b),r.loadTasks()); }
            case "unicode" -> { Task t=new Task(A,"Строка;☃"); r.saveTask(t); assertEquals(List.of(t),r.loadTasks()); }
            case "corrupt" -> { seed(); Files.writeString(tasks(),"bad"); assertThrows(IOException.class,r::loadTasks); }
            case "duplicate" -> { seed(); String line=Files.readAllLines(tasks()).get(0); Files.writeString(tasks(),line+"\n"+line); assertThrows(IOException.class,r::loadTasks); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"createsDir", "roundtrip", "append", "tabs", "limit", "corruptPreserved"})
    void saveTask(String scenario) throws Exception {
        switch (scenario) {
            case "createsDir" -> { r.saveTask(a); assertTrue(Files.exists(tasks())); }
            case "roundtrip" -> { r.saveTask(a); assertEquals(List.of(a),new FileRepository(temp.resolve("data")).loadTasks()); }
            case "append" -> { seed(); assertEquals(List.of(a,b),r.loadTasks()); }
            case "tabs" -> { Task t=new Task(A,"a\tb"); r.saveTask(t); assertEquals(t,r.loadTasks().get(0)); }
            case "limit" -> { Task t=new Task(A,"x".repeat(100)); r.saveTask(t); assertEquals(t,r.loadTasks().get(0)); }
            case "corruptPreserved" -> { seed(); Files.writeString(tasks(),"bad"); assertThrows(IOException.class,()->r.saveTask(a)); assertEquals("bad",Files.readString(tasks())); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"missing", "one", "multiple", "damaged", "unknownTask", "duplicate"})
    void loadSessions(String scenario) throws Exception {
        switch (scenario) {
            case "missing" -> { assertTrue(r.loadSessions().isEmpty()); }
            case "one" -> { seed(); WorkSession w=Fixtures.session(A,0,4); r.saveSession(w); assertEquals(List.of(w),r.loadSessions()); }
            case "multiple" -> { seed(); WorkSession w=Fixtures.session(A,0,3),v=Fixtures.session(B,3,7); r.saveSession(w); r.saveSession(v); assertEquals(List.of(w,v),r.loadSessions()); }
            case "damaged" -> { seed(); Files.writeString(sessions(),"bad"); assertThrows(IOException.class,r::loadSessions); }
            case "unknownTask" -> { seed(); Files.writeString(sessions(),UUID.randomUUID()+"\t"+UUID.randomUUID()+"\t"+T+"\t"+T.plusSeconds(1)); assertThrows(IOException.class,r::loadSessions); }
            case "duplicate" -> { seed(); r.saveSession(Fixtures.session(A,0,2)); String line=Files.readAllLines(sessions()).get(0); Files.writeString(sessions(),line+"\n"+line); assertThrows(IOException.class,r::loadSessions); }
            default -> fail("Неизвестный сценарий");
        }
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"one", "append", "zero", "restart", "unfinished", "corruptPreserved"})
    void saveSession(String scenario) throws Exception {
        switch (scenario) {
            case "one" -> { seed(); WorkSession w=Fixtures.session(A,0,4); r.saveSession(w); assertEquals(w,r.loadSessions().get(0)); }
            case "append" -> { seed(); r.saveSession(Fixtures.session(A,0,4)); r.saveSession(Fixtures.session(B,4,8)); assertEquals(2,r.loadSessions().size()); }
            case "zero" -> { seed(); r.saveSession(Fixtures.session(A,0,0)); assertEquals(Duration.ZERO,r.loadSessions().get(0).duration()); }
            case "restart" -> { seed(); WorkSession w=Fixtures.session(A,2,9); r.saveSession(w); assertEquals(List.of(w),new FileRepository(temp.resolve("data")).loadSessions()); }
            case "unfinished" -> { seed(); assertThrows(NullPointerException.class,()->r.saveSession(new WorkSession(B,A,T,null))); assertFalse(Files.exists(sessions())); }
            case "corruptPreserved" -> { seed(); Files.writeString(sessions(),"bad"); assertThrows(IOException.class,()->r.saveSession(Fixtures.session(A,0,1))); assertEquals("bad",Files.readString(sessions())); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
