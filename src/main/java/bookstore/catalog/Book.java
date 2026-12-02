package bookstore.catalog;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import org.salespointframework.catalog.Product;

import javax.money.MonetaryAmount;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Entity
public class Book extends Product {

    private String isbn;
    private String author;
    private String publisher;
    private int publishYear;

    @Enumerated(EnumType.STRING)
    private BookGenre genre;

    @Column(length = 1000)
    private String description;

    private String coverColor;

    @OneToMany(cascade = CascadeType.ALL, fetch = FetchType.EAGER)
    private List<Comment> comments = new ArrayList<>();

    @SuppressWarnings({"unused", "deprecation"})
    protected Book() {
    }

    public Book(String name, String isbn, String author, String publisher, int publishYear,
                BookGenre genre, MonetaryAmount price, String description, String coverColor) {
        super(name, price);
        this.isbn = isbn;
        this.author = author;
        this.publisher = publisher;
        this.publishYear = publishYear;
        this.genre = genre;
        this.description = description;
        this.coverColor = coverColor;
        this.addCategory(genre.name());
    }

    public String getIsbn() {
        return isbn;
    }

    public String getAuthor() {
        return author;
    }

    public String getPublisher() {
        return publisher;
    }

    public int getPublishYear() {
        return publishYear;
    }

    public BookGenre getGenre() {
        return genre;
    }

    public String getDescription() {
        return description;
    }

    public String getCoverColor() {
        return coverColor;
    }

    public void addComment(Comment comment) {
        this.comments.add(comment);
    }

    public List<Comment> getComments() {
        return Collections.unmodifiableList(comments);
    }

    public double getAverageRating() {
        if (comments.isEmpty()) {
            return 0.0;
        }
        return comments.stream()
                .mapToInt(Comment::getRating)
                .average()
                .orElse(0.0);
    }
}
