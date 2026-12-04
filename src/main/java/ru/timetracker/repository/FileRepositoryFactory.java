package ru.timetracker.repository;
import java.nio.file.Path;
public final class FileRepositoryFactory extends RepositoryFactory {
    private final Path directory;
    public FileRepositoryFactory(Path directory) { this.directory=directory; }
    @Override public Repository createRepository() { return new FileRepository(directory); }
}
