package repository;

import domain.Entity;
import exceptions.RepositoryException;
import exceptions.ValidateException;
import validation.Validator;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

/**
 * Abstract class extending InMemoryRepository, that saves the changes in a .csv file.
 *
 * @param <ID> the identifier type
 * @param <E> the entity type
 */
public abstract class AbstractFileRepository<ID, E extends Entity<ID>> extends InMemoryRepository<ID, E> {
    private final String fileName;
    private final Validator<E> validator;

    public AbstractFileRepository(String fileName, Validator<E> validator) {
        super();
        this.fileName = fileName;
        this.validator = validator;
        loadData();
    }

    private void loadData() {
        File file = new File(fileName);
        if (!file.exists()) {
            return;
        }

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            int lineNumber = 0;
            while ((line = br.readLine()) != null) {
                lineNumber++;
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    List<String> attributes = Arrays.asList(line.split(";", -1));
                    E entity = extractEntity(attributes);
                    if (validator != null) {
                        validator.validate(entity);
                    }
                    super.save(entity);
                } catch (ValidateException | IllegalArgumentException e) {
                    System.err.println("Corrupted line at line " + lineNumber + " in " + fileName + ": " + e.getMessage());
                } catch (RepositoryException e) {
                    System.err.println("Corrupted line at line " + lineNumber + " in " + fileName + ": " + e.getMessage());
                }
            }
        } catch (IOException e) {
            throw new RepositoryException("Error at reading from file: " + fileName, e);
        }
    }

    private void writeToFile() {
        File file = new File(fileName);
        File parentDir = file.getParentFile();
        if (parentDir != null && !parentDir.exists()) {
            parentDir.mkdirs();
        }

        try (BufferedWriter bw = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(file, false), StandardCharsets.UTF_8))) {
            for (E entity : super.findAll()) {
                bw.write(createEntityAsString(entity));
                bw.newLine();
            }
        } catch (IOException e) {
            throw new RepositoryException("Error at writing in file: " + fileName, e);
        }
    }

    public abstract E extractEntity(List<String> attributes);

    public abstract String createEntityAsString(E Entity);

    @Override
    public E save(E entity) {
        E result = super.save(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }

    @Override
    public E delete(ID id) {
        E result = super.delete(id);
        if (result != null) {
            writeToFile();
        }
        return result;
    }

    @Override
    public E update(E entity) {
        E result = super.update(entity);
        if (result == null) {
            writeToFile();
        }
        return result;
    }
}