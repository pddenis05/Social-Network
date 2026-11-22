package utils.paging;

/**
 * Represents a single page of results along with the total number of available elements.
 *
 * @param <E> the type of elements contained in the page
 */
public class Page<E> {
    private final Iterable<E> elementsOnPage;
    private final int totalNumberOfElements;

    /**
     * Constructs a page of elements.
     *
     * @param elementsOnPage        the elements retrieved for the requested page
     * @param totalNumberOfElements the total count of elements across all pages
     */
    public Page(Iterable<E> elementsOnPage, int totalNumberOfElements)
    {
        this.elementsOnPage = elementsOnPage;
        this.totalNumberOfElements = totalNumberOfElements;
    }

    public Iterable<E> getElementsOnPage() {
        return elementsOnPage;
    }

    public int getTotalNumberOfElements() {
        return totalNumberOfElements;
    }
}
