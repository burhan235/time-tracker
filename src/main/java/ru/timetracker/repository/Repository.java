package ru.timetracker.repository;
import ru.timetracker.model.*;
import java.io.*;
import java.util.*;
public interface Repository {
    List<Task> loadTasks() throws IOException;
    List<WorkSession> loadSessions() throws IOException;
    void saveTask(Task task) throws IOException;
    void saveSession(WorkSession session) throws IOException;
}
