package ru.timetracker.service;
import ru.timetracker.model.Report;
import java.util.*;
public final class CsvReportFormatter implements ReportFormatter {
    public String format(Report report, Map<UUID,String> names) { StringBuilder b=new StringBuilder("Задача;Секунды\n"); report.totals().forEach((id,d)->b.append('"').append(names.getOrDefault(id,id.toString()).replace("\"","\"\"")).append('"').append(';').append(d.toSeconds()).append('\n')); return b.append("Итого;").append(report.total().toSeconds()).toString(); }
}
