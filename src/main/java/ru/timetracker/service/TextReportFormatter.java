package ru.timetracker.service;
import ru.timetracker.model.Report;
import java.util.*;
public final class TextReportFormatter implements ReportFormatter {
    public String format(Report report, Map<UUID,String> names) { StringBuilder b=new StringBuilder(); report.totals().forEach((id,d)->b.append(names.getOrDefault(id,id.toString())).append(": ").append(d.toSeconds()).append(" с\n")); return b.append("Итого: ").append(report.total().toSeconds()).append(" с").toString(); }
}
