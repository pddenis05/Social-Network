package repository;

import domain.Entity;

/**
 * Generic CRUD Repository Interface
 * @param <ID> the entity identifier type
 * @param <E> the entity type
 */
public interface Repository<ID, E extends Entity<ID>> {
    /**
     * Finds and entity by its unique identifier
     * @param id the identifier of the entity, must not be null
     * @return the entity with the specified identifier, null if its not found
     * @throws IllegalArgumentException if id is null
     */
    E find(ID id);

    /**
     * Retrieves all stored entities
     * @return an iterable containing all entities
     */
    Iterable<E> findAll();

    /**
     * Saves a new entity in the repository
     * @param entity the entity to be saved
     * @return null if the entity was saved, or the existing entity if the id already exists
     * @throws IllegalArgumentException if the entity is null
     */
    E save(E entity);

    /**
     * Deletes an entity from the repository
     * @param id the id of the entity to remove
     * @return the removed entity, or null if no such entity was found.
     * @throws IllegalArgumentException if the id is null
     */
    E delete(ID id);

    /**
     * Updates  an existing entity
     * @param entity the entity with the updated fields, must not be null
     * @return null if the entity was updated, or the entity itself if it does not exist
     * @throws IllegalArgumentException if the entity is null
     */
    E update(E entity);
}
