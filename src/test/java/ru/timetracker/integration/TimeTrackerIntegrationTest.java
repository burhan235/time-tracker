package ru.timetracker.integration;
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

class TimeTrackerIntegrationTest {
    @TempDir Path temp;
    final Instant t=Fixtures.T;
    Fixtures.MutableClock clock=new Fixtures.MutableClock();
    TrackerFacade app;
    @BeforeEach void setup(){app=new TrackerFacade(new FileRepositoryFactory(temp).createRepository(),clock);}
    @Test void taskTimerHistoryReport() throws Exception {
        Task task=app.createTask("Учёба"); app.start(task.id()); clock.advance(7);
        assertEquals(Duration.ofSeconds(7),app.elapsed()); clock.advance(4);
        WorkSession w=app.stop(); assertEquals(Duration.ofSeconds(11),w.duration());
        assertEquals(List.of(w),app.history()); assertEquals("Учёба: 11 с\nИтого: 11 с",app.report(t,t.plusSeconds(12),new TextReportFormatter()));
    }
    @Test void restartPreservesData() throws Exception {
        Task task=app.createTask("Работа");app.start(task.id());clock.advance(5);WorkSession w=app.stop();
        TrackerFacade restarted=new TrackerFacade(new FileRepositoryFactory(temp).createRepository(),clock);
        assertEquals(List.of(task),restarted.listTasks());assertEquals(List.of(w),restarted.history());assertFalse(restarted.isActive());
    }
    @Test void bothStrategiesProduceSameTotal() throws Exception {
        Task task=app.createTask("A; B");app.start(task.id());clock.advance(11);app.stop();
        assertTrue(app.report(t,t.plusSeconds(20),new TextReportFormatter()).endsWith("Итого: 11 с"));
        assertTrue(app.report(t,t.plusSeconds(20),new CsvReportFormatter()).endsWith("Итого;11"));
    }
    @Test void secondStartAndInvalidStopAreRejected() throws Exception {
        Task a=app.createTask("A"), b=app.createTask("B"); assertThrows(IllegalStateException.class,app::stop);
        app.start(a.id());assertThrows(IllegalStateException.class,()->app.start(b.id()));clock.advance(2);
        assertEquals(a.id(),app.stop().taskId()); assertEquals(1,app.history().size());
    }
    @Test void reportClipsPeriodAndExcludesActive() throws Exception {
        Task a=app.createTask("A");app.start(a.id());clock.advance(10);app.stop();app.start(a.id());clock.advance(3);
        assertTrue(app.report(t.plusSeconds(2),t.plusSeconds(6),new TextReportFormatter()).endsWith("4 с"));
        assertTrue(app.report(t.plusSeconds(10),t.plusSeconds(15),new TextReportFormatter()).endsWith("0 с"));
    }
    @Test void corruptedFileIsPreserved() throws Exception {
        app.createTask("A");Path file=temp.resolve("tasks.tsv");Files.writeString(file,"bad");assertThrows(IOException.class,()->app.createTask("B"));
        assertEquals("bad",Files.readString(file));
    }
}

