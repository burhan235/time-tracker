package ru.timetracker.service;
import ru.timetracker.model.*;
import ru.timetracker.repository.*;
import java.io.*;
import java.time.*;
import java.util.*;
public final class ReportService {
    private final Repository repository;
    public ReportService(Repository repository) { this.repository=repository; }
    public List<WorkSession> history() throws IOException { return repository.loadSessions(); }
    public Report generate(Instant from, Instant to) throws IOException {
        if(!from.isBefore(to)) throw new IllegalArgumentException("Начало периода должно быть раньше конца");
        Map<UUID,Duration> totals=new LinkedHashMap<>(); Duration total=Duration.ZERO;
        for(WorkSession w:history()) { Instant a=w.start().isAfter(from)?w.start():from; Instant b=w.end().isBefore(to)?w.end():to; if(a.isBefore(b)) { Duration d=Duration.between(a,b); totals.merge(w.taskId(),d,Duration::plus); total=total.plus(d); } }
        return new Report(totals,total);
    }
}
