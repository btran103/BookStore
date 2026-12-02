package bookstore.catalog;

import org.salespointframework.catalog.Catalog;
import org.springframework.data.domain.Sort;
import org.springframework.data.util.Streamable;

public interface BookCatalog extends Catalog<Book> {

    Sort DEFAULT_SORT = Sort.by("name").ascending();

    Streamable<Book> findByGenre(BookGenre genre, Sort sort);

    default Streamable<Book> findByGenre(BookGenre genre) {
        return findByGenre(genre, DEFAULT_SORT);
    }

    Streamable<Book> findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(String name, String author);
}
