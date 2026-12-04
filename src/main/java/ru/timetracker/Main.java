package ru.timetracker;
import ru.timetracker.repository.*;
import ru.timetracker.service.*;
import ru.timetracker.ui.*;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import java.nio.charset.StandardCharsets;
public final class Main {
    public static void main(String[] args) {
        try { RepositoryFactory factory=new FileRepositoryFactory(Path.of(args.length==0?"data":args[0])); Repository repository=factory.createRepository(); repository.loadTasks(); repository.loadSessions(); TrackerFacade facade=new TrackerFacade(repository,Clock.systemUTC()); new ConsoleUI(facade,new Scanner(System.in,StandardCharsets.UTF_8)).run(); }
        catch(Exception e) { System.err.println("Не удалось запустить приложение: "+e.getMessage()); System.exit(1); }
    }
}
