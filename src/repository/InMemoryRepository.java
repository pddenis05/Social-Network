package repository;

import domain.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * In memory implementation of the Repository interface
 * @param <ID>
 * @param <E>
 */
public class InMemoryRepository<ID, E extends Entity<ID>> implements Repository<ID,E> {

    private final Map<ID,E> entities;
    public InMemoryRepository()
    {
        entities = new HashMap<>();
    }
    @Override
    public E find(ID id) {
        if(id==null)
            throw new IllegalArgumentException("ID cannot be empty.");
        return entities.get(id);
    }

    @Override
    public Iterable<E> findAll() {
        return entities.values();
    }

    @Override
    public E save(E entity) {
        if(entity==null)
            throw new IllegalArgumentException("Entity cannot be null");
        if(entities.containsKey(entity.getId()))
            return entity;
        entities.put(entity.getId(),entity);
        return null;
    }

    @Override
    public E delete(ID id) {
        if(id==null)
            throw new IllegalArgumentException("ID cannot be null");
        return entities.remove(id);
    }

    @Override
    public E update(E entity) {
        if (entity == null) {
            throw new IllegalArgumentException("Entity cannot be null");
        }
        if (!entities.containsKey(entity.getId())) {
            return entity;
        }
        entities.put(entity.getId(), entity);
        return null;
    }
}
