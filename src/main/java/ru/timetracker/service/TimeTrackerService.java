package ru.timetracker.service;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import java.io.*;
import java.time.*;
import java.util.*;
public final class TimeTrackerService {
    private final Repository repository;
    private final Clock clock;
    private WorkSession active;
    public TimeTrackerService(Repository repository, Clock clock) { this.repository=repository; this.clock=clock; }
    public Task createTask(String name) throws IOException { Task t=new Task(UUID.randomUUID(),name.strip()); repository.saveTask(t); return t; }
    public List<Task> listTasks() throws IOException { return repository.loadTasks(); }
    public boolean isActive() { return active!=null; }
    public void start(UUID taskId) throws IOException {
        if(isActive()) throw new IllegalStateException("Таймер уже запущен");
        if(listTasks().stream().noneMatch(t->t.id().equals(taskId))) throw new IllegalArgumentException("Задача не найдена");
        active=new WorkSession(UUID.randomUUID(),taskId,clock.instant(),null);
    }
    public Duration elapsed() { if(!isActive()) throw new IllegalStateException("Нет активного сеанса"); Duration d=Duration.between(active.start(),clock.instant()); return d.isNegative()?Duration.ZERO:d; }
    public WorkSession stop() throws IOException { if(!isActive()) throw new IllegalStateException("Нет активного сеанса"); WorkSession completed=active.finish(clock.instant()); repository.saveSession(completed); active=null; return completed; }
}
