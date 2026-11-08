package repository;
import domain.Entity;
import exceptions.RepositoryException;
import validation.Validator;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.StreamSupport;

public class FileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID,E> {
    private final Path filePath;
    private final Validator<E> validator;
    private final Function<String,E> lineToEntity;
    private final Function<E,String> entityToLine;
    /**
     * Constructs a generic file-backed repository using functional adapters for serialization.
     *
     * @param fileName the file path where entities are persisted
     * @param validator the entity validator to ensure constraints prior to persisting
     * @param lineToEntity the {@link Function} mapping a raw CSV string to an entity instance
     * @param entityToLine the {@link Function} formatting an entity instance into a CSV string
     * @throws NullPointerException if any argument is null
     * @throws exceptions.RepositoryException if reading corrupt data or initializing storage fails
     */
    public FileRepository(String fileName, Validator<E> validator, Function<String, E> lineToEntity, Function<E, String> entityToLine) {
        this.filePath = Paths.get(fileName);
        this.validator = Objects.requireNonNull(validator);
        this.lineToEntity = Objects.requireNonNull(lineToEntity);
        this.entityToLine = Objects.requireNonNull(entityToLine);
        loadData();
    }

    private void loadData() {
        if (!Files.exists(filePath)) {
            return;
        }

        try (java.util.stream.Stream<String> stream = Files.lines(filePath)) {
            List<String> lines = stream.collect(Collectors.toList());
            IntStream.range(0, lines.size())
                    .forEach(index -> {
                        String line = lines.get(index).trim();
                        if (line.isEmpty()) {
                            return;
                        }
                        try {
                            E entity = lineToEntity.apply(line);
                            validator.validate(entity);
                            super.save(entity);
                        } catch (Exception e) {
                            throw new RepositoryException("Corrupt data at line " + (index + 1) + ": " + e.getMessage(), e);
                        }
                    });
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read from file: " + filePath, e);
        }
    }

    private void writeToFile() {
        try {
            List<String> lines = StreamSupport.stream(super.findAll().spliterator(), false).map(entityToLine)
                    .collect(Collectors.toList());

            Files.write(filePath, lines);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to write to file: " + filePath, e);
        }
    }

    @Override
    public E save(E entity) {
        E res = super.save(entity);
        if (res == null) {
            writeToFile();
        }
        return res;
    }

    @Override
    public E delete(ID id) {
        E res = super.delete(id);
        if (res != null) {
            writeToFile();
        }
        return res;
    }

    @Override
    public E update(E entity) {
        E res = super.update(entity);
        if (res == null) {
            writeToFile();
        }
        return res;
    }
}
