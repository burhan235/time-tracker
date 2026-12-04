package ru.timetracker.repository;
import ru.timetracker.model.*;
import org.apache.commons.io.FileUtils;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.*;
import java.util.*;
public final class FileRepository implements Repository {
    private final Path tasks, sessions;
    public FileRepository(Path directory) { tasks=directory.resolve("tasks.tsv"); sessions=directory.resolve("sessions.tsv"); }
    private List<String> read(Path path) throws IOException {
        if (Files.notExists(path)) return new ArrayList<>();
        return FileUtils.readLines(path.toFile(), StandardCharsets.UTF_8);
    }
    private void append(Path path, String line) throws IOException {
        List<String> lines=read(path); lines.add(line);
        Files.createDirectories(path.toAbsolutePath().getParent());
        Path tmp=Files.createTempFile(path.toAbsolutePath().getParent(), "tracker-", ".tmp");
        try { Files.write(tmp, lines, StandardCharsets.UTF_8); Files.move(tmp,path,StandardCopyOption.REPLACE_EXISTING,StandardCopyOption.ATOMIC_MOVE); }
        finally { Files.deleteIfExists(tmp); }
    }
    public List<Task> loadTasks() throws IOException {
        List<Task> result=new ArrayList<>(); Set<UUID> ids=new HashSet<>();
        try { for(String line:read(tasks)) { String[] s=line.split("\t",-1); if(s.length!=2) throw new IllegalArgumentException(); Task t=new Task(UUID.fromString(s[0]),new String(Base64.getDecoder().decode(s[1]),StandardCharsets.UTF_8)); if(!ids.add(t.id())) throw new IllegalArgumentException(); result.add(t); } }
        catch(RuntimeException e) { throw new IOException("Повреждён файл задач",e); } return result;
    }
    public List<WorkSession> loadSessions() throws IOException {
        List<WorkSession> result=new ArrayList<>(); Set<UUID> ids=new HashSet<>(); Set<UUID> taskIds=new HashSet<>(); for(Task t:loadTasks()) taskIds.add(t.id());
        try { for(String line:read(sessions)) { String[] s=line.split("\t",-1); if(s.length!=4) throw new IllegalArgumentException(); WorkSession w=new WorkSession(UUID.fromString(s[0]),UUID.fromString(s[1]),Instant.parse(s[2]),Instant.parse(s[3])); if(!ids.add(w.id()) || !taskIds.contains(w.taskId())) throw new IllegalArgumentException(); result.add(w); } }
        catch(RuntimeException e) { throw new IOException("Повреждён файл сеансов",e); } return result;
    }
    public void saveTask(Task t) throws IOException { loadTasks(); append(tasks,t.id()+"\t"+Base64.getEncoder().encodeToString(t.name().getBytes(StandardCharsets.UTF_8))); }
    public void saveSession(WorkSession w) throws IOException { loadSessions(); Objects.requireNonNull(w.end()); append(sessions,w.id()+"\t"+w.taskId()+"\t"+w.start()+"\t"+w.end()); }
}
