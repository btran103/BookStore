package bookstore.catalog;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

import java.time.LocalDateTime;

@Entity
public class Comment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String authorName;
    private String text;
    private int rating;
    private LocalDateTime date;

    @SuppressWarnings("unused")
    protected Comment() {
    }

    public Comment(String authorName, String text, int rating, LocalDateTime date) {
        this.authorName = authorName;
        this.text = text;
        this.rating = Math.max(1, Math.min(5, rating));
        this.date = date;
    }

    public Long getId() {
        return id;
    }

    public String getAuthorName() {
        return authorName;
    }

    public String getText() {
        return text;
    }

    public int getRating() {
        return rating;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
