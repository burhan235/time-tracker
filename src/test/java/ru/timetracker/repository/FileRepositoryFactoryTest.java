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

class FileRepositoryFactoryTest {
    static final Instant T = Fixtures.T;
    static final UUID A = Fixtures.A, B = Fixtures.B;
    @TempDir Path dir;

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {"productType", "fresh", "missing", "sharedPath", "isolated", "contract"})
    void createRepository(String scenario) throws Exception {
        switch (scenario) {
            case "productType" -> { assertInstanceOf(FileRepository.class,new FileRepositoryFactory(dir).createRepository()); }
            case "fresh" -> { RepositoryFactory f=new FileRepositoryFactory(dir); assertNotSame(f.createRepository(),f.createRepository()); }
            case "missing" -> { assertTrue(new FileRepositoryFactory(dir.resolve("new")).createRepository().loadTasks().isEmpty()); }
            case "sharedPath" -> { RepositoryFactory f=new FileRepositoryFactory(dir); f.createRepository().saveTask(new Task(A,"A")); assertEquals(1,f.createRepository().loadTasks().size()); }
            case "isolated" -> { new FileRepositoryFactory(dir.resolve("a")).createRepository().saveTask(new Task(A,"A")); assertTrue(new FileRepositoryFactory(dir.resolve("b")).createRepository().loadTasks().isEmpty()); }
            case "contract" -> { RepositoryFactory f=new FileRepositoryFactory(dir); Repository r=f.createRepository(); r.saveTask(new Task(A,"A")); r.saveSession(Fixtures.session(A,0,2)); assertEquals(1,r.loadSessions().size()); }
            default -> fail("Неизвестный сценарий");
        }
    }

}
