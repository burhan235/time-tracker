package ru.timetracker.service;
import ru.timetracker.model.Report;
import java.util.*;
public interface ReportFormatter { String format(Report report, Map<UUID,String> names); }
