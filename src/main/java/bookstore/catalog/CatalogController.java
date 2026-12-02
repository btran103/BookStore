package bookstore.catalog;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.time.BusinessTime;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
public class CatalogController {

    private final BookCatalog bookCatalog;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BusinessTime businessTime;

    public CatalogController(BookCatalog bookCatalog,
                             UniqueInventory<UniqueInventoryItem> inventory,
                             BusinessTime businessTime) {
        this.bookCatalog = bookCatalog;
        this.inventory = inventory;
        this.businessTime = businessTime;
    }

    @GetMapping("/")
    public String index(Model model) {
        List<Book> featuredBooks = bookCatalog.findAll().stream().limit(4).toList();
        model.addAttribute("featuredBooks", featuredBooks);
        model.addAttribute("stockMap", buildStockMap(featuredBooks));
        model.addAttribute("totalBooks", bookCatalog.count());
        model.addAttribute("genres", BookGenre.values());
        return "index";
    }

    @GetMapping("/catalog")
    public String catalog(@RequestParam(required = false) BookGenre genre,
                          @RequestParam(required = false) String keyword,
                          Model model) {
        List<Book> books;
        String activeTitle = "Tất cả đầu sách";

        if (keyword != null && !keyword.isBlank()) {
            String trimmed = keyword.trim();
            books = bookCatalog.findByNameContainingIgnoreCaseOrAuthorContainingIgnoreCase(trimmed, trimmed).toList();
            activeTitle = "Kết quả tìm kiếm: \"" + trimmed + "\"";
        } else if (genre != null) {
            books = bookCatalog.findByGenre(genre).toList();
            activeTitle = "Thể loại: " + genre.getDisplayName();
        } else {
            books = bookCatalog.findAll().toList();
        }

        model.addAttribute("books", books);
        model.addAttribute("stockMap", buildStockMap(books));
        model.addAttribute("genres", BookGenre.values());
        model.addAttribute("selectedGenre", genre);
        model.addAttribute("keyword", keyword != null ? keyword : "");
        model.addAttribute("activeTitle", activeTitle);
        return "catalog";
    }

    @GetMapping("/book/{book}")
    public String detail(@PathVariable Book book, Model model) {
        Quantity quantity = inventory.findByProductIdentifier(book.getId())
                .map(UniqueInventoryItem::getQuantity)
                .orElse(Quantity.NONE);

        model.addAttribute("book", book);
        model.addAttribute("quantity", quantity);
        model.addAttribute("orderable", quantity.isGreaterThan(Quantity.NONE));
        return "detail";
    }

    @PostMapping("/book/{book}/comments")
    @PreAuthorize("isAuthenticated()")
    public String addComment(@PathVariable Book book,
                             @RequestParam("comment") String text,
                             @RequestParam("rating") int rating,
                             @LoggedIn Optional<UserAccount> userAccount,
                             RedirectAttributes redirectAttributes) {
        if (text == null || text.isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Vui lòng nhập nội dung đánh giá.");
            return "redirect:/book/" + book.getId();
        }

        String authorName = userAccount.map(UserAccount::getUsername).orElse("Khách hàng");
        book.addComment(new Comment(authorName, text.trim(), rating, businessTime.getTime()));
        bookCatalog.save(book);

        redirectAttributes.addFlashAttribute("successMessage", "Cảm ơn bạn đã gửi đánh giá!");
        return "redirect:/book/" + book.getId();
    }

    private Map<ProductIdentifier, Long> buildStockMap(List<Book> books) {
        Map<ProductIdentifier, Long> stockMap = new HashMap<>();
        for (Book book : books) {
            long amount = inventory.findByProductIdentifier(book.getId())
                    .map(item -> item.getQuantity().getAmount().longValue())
                    .orElse(0L);
            stockMap.put(book.getId(), amount);
        }
        return stockMap;
    }
}
