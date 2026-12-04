package ru.timetracker.ui;
import ru.timetracker.service.*;
import ru.timetracker.model.*;
import java.io.*;
import java.time.*;
import java.util.*;
public final class ConsoleUI {
    private final TrackerFacade app; private final Scanner in;
    public ConsoleUI(TrackerFacade app, Scanner in) { this.app=app; this.in=in; }
    private String ask(String prompt) { System.out.print(prompt+": "); return in.nextLine().strip(); }
    public void showMenu() { System.out.println("\n1 Создать задачу | 2 Список | 3 Старт | 4 Время | 5 Стоп | 6 История | 7 Отчёт | 0 Выход"); }
    public void run() {
        while(true) { showMenu(); if(!in.hasNextLine()) { if(app.isActive()) System.out.println("Ввод закрыт: незавершённый сеанс не сохранён"); return; }
            try { switch(in.nextLine().strip()) {
                case "1" -> System.out.println("Создана задача: "+app.createTask(ask("Название")).id());
                case "2" -> { var tasks=app.listTasks(); if(tasks.isEmpty()) System.out.println("Нет задач"); for(Task t:tasks) System.out.println(t.id()+" | "+t.name()); }
                case "3" -> { app.start(UUID.fromString(ask("ID задачи"))); System.out.println("Таймер запущен"); }
                case "4" -> System.out.println("Прошло секунд: "+app.elapsed().toSeconds());
                case "5" -> System.out.println("Сеанс сохранён; секунд: "+app.stop().duration().toSeconds());
                case "6" -> { var names=app.names(); var sessions=app.history(); if(sessions.isEmpty()) System.out.println("История пуста"); for(WorkSession w:sessions) System.out.println(names.get(w.taskId())+" | "+w.start()+" | "+w.end()+" | "+w.duration().toSeconds()+" с"); }
                case "7" -> { LocalDate a=LocalDate.parse(ask("Начало (ГГГГ-ММ-ДД)")); LocalDate b=LocalDate.parse(ask("Конец, не включается (ГГГГ-ММ-ДД)")); ZoneId z=ZoneId.systemDefault(); String f=ask("Формат: 1 текст, 2 CSV"); ReportFormatter formatter=switch(f) { case "1" -> new TextReportFormatter(); case "2" -> new CsvReportFormatter(); default -> throw new IllegalArgumentException("Неизвестный формат"); }; System.out.println(app.report(a.atStartOfDay(z).toInstant(),b.atStartOfDay(z).toInstant(),formatter)); }
                case "0" -> { if(app.isActive()) System.out.println("Сначала остановите таймер"); else return; }
                default -> System.out.println("Неизвестная команда");
            }} catch(IOException | RuntimeException e) { System.out.println("Ошибка: "+e.getMessage()); if(!in.hasNextLine()) return; }
        }
    }
}
