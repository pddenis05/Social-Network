package utils.paging;

/**
 * Encapsulates pagination parameters (zero-based page index and page size).
 */
public class Pageable {
    private final int pageNumber;
    private final int pageSize;

    /**
     * Constructs a pagination request.
     *
     * @param pageNumber zero-based page number (must be >= 0)
     * @param pageSize   maximum number of elements per page (must be > 0)
     * @throws IllegalArgumentException if pageNumber is negative or pageSize is not positive
     */
    public Pageable(int pageNumber,int pageSize)
    {
        if(pageNumber<0)
            throw new IllegalArgumentException("Page number must be greater than or equal to 0");
        if(pageSize<=0)
            throw new IllegalArgumentException("Page size must be greater than 0.");

        this.pageNumber = pageNumber;
        this.pageSize = pageSize;
    }

    public int getPageNumber()
    {
        return pageNumber;
    }
    public int getPageSize()
    {
        return pageSize;
    }
}
