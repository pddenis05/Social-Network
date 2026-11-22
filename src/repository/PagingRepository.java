package repository;

import domain.Entity;
import utils.paging.Page;
import utils.paging.Pageable;

/**
 * Extension of {@link Repository} supporting paginated retrieval of entities.
 *
 * @param <ID> the type of the entity identifier
 * @param <E>  the type of the entity extending {@link Entity}
 */
public interface PagingRepository<ID, E extends Entity<ID>> extends Repository<ID, E> {
    /**
     * Retrieves a specific page of entities.
     *
     * @param pageable the pagination parameters (page number and page size)
     * @return a {@link Page} containing the requested slice of entities and the total count
     */
    Page<E> findAllOnPage(Pageable pageable);
}