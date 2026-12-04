package ru.timetracker.service;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import java.io.*;
import java.time.*;
import java.util.*;
public final class TrackerFacade {
    private final TimeTrackerService timer; private final ReportService reports;
    public TrackerFacade(Repository repository, Clock clock) { timer=new TimeTrackerService(repository,clock); reports=new ReportService(repository); }
    public Task createTask(String n) throws IOException { return timer.createTask(n); }
    public List<Task> listTasks() throws IOException { return timer.listTasks(); }
    public void start(UUID id) throws IOException { timer.start(id); }
    public Duration elapsed() { return timer.elapsed(); }
    public WorkSession stop() throws IOException { return timer.stop(); }
    public boolean isActive() { return timer.isActive(); }
    public List<WorkSession> history() throws IOException { return reports.history(); }
    public Map<UUID,String> names() throws IOException { Map<UUID,String> names=new LinkedHashMap<>(); for(Task t:listTasks()) names.put(t.id(),t.name()); return names; }
    public String report(Instant from, Instant to, ReportFormatter formatter) throws IOException { return formatter.format(reports.generate(from,to),names()); }
}
