package bookstore.catalog;

import org.javamoney.moneta.Money;
import org.salespointframework.core.DataInitializer;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.time.LocalDateTime;

import static org.salespointframework.core.Currencies.EURO;

@Component
@Order(10)
class CatalogDataInitializer implements DataInitializer {

    private final BookCatalog bookCatalog;

    CatalogDataInitializer(BookCatalog bookCatalog) {
        Assert.notNull(bookCatalog, "BookCatalog must not be null!");
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void initialize() {
        if (bookCatalog.findAll().iterator().hasNext()) {
            return;
        }

        Book cleanCode = new Book(
                "Clean Code: A Handbook of Agile Software Craftsmanship",
                "978-0132350884",
                "Robert C. Martin",
                "Prentice Hall",
                2008,
                BookGenre.PROGRAMMING,
                Money.of(34.99, EURO),
                "Cuốn sách kinh điển về nghệ thuật viết mã sạch, nguyên tắc đặt tên, thiết kế hàm, tái cấu trúc và tư duy kỹ sư phần mềm chuyên nghiệp.",
                "#1e3a5f"
        );
        cleanCode.addComment(new Comment("Nguyễn Minh Anh", "Sách cực kỳ hữu ích cho sinh viên CNTT và lập trình viên Java!", 5, LocalDateTime.now().minusDays(3)));
        bookCatalog.save(cleanCode);

        Book ddd = new Book(
                "Domain-Driven Design: Tackling Complexity in Software",
                "978-0321125215",
                "Eric Evans",
                "Addison-Wesley",
                2003,
                BookGenre.PROGRAMMING,
                Money.of(42.50, EURO),
                "Nền tảng lý thuyết về Domain Model, Aggregate, Repository và Ubiquitous Language — cũng là triết lý thiết kế cốt lõi của Salespoint Framework.",
                "#2c5282"
        );
        ddd.addComment(new Comment("Trần Quốc Bảo", "Đọc xong hiểu sâu hơn hẳn cách Salespoint tổ chức Catalog, Inventory và Order.", 5, LocalDateTime.now().minusDays(2)));
        bookCatalog.save(ddd);

        Book springInAction = new Book(
                "Spring in Action (6th Edition)",
                "978-1617297571",
                "Craig Walls",
                "Manning Publications",
                2022,
                BookGenre.PROGRAMMING,
                Money.of(39.00, EURO),
                "Hướng dẫn toàn diện xây dựng ứng dụng web với Spring Boot, Spring MVC, Spring Data JPA và Spring Security qua các ví dụ thực tế.",
                "#276749"
        );
        bookCatalog.save(springInAction);

        Book nhaGiaKim = new Book(
                "Nhà Giả Kim (The Alchemist)",
                "978-0062315007",
                "Paulo Coelho",
                "NXB Hội Nhà Văn",
                2020,
                BookGenre.FICTION,
                Money.of(12.90, EURO),
                "Hành trình theo đuổi vận mệnh của chàng chăn cừu Santiago qua sa mạc Ai Cập, truyền cảm hứng về ước mơ và lòng dũng cảm.",
                "#b7791f"
        );
        nhaGiaKim.addComment(new Comment("Lê Thảo Vy", "Một tác phẩm nhẹ nhàng, sâu sắc, đọc lại lần nào cũng thấy ý nghĩa.", 5, LocalDateTime.now().minusDays(5)));
        bookCatalog.save(nhaGiaKim);

        Book sapiens = new Book(
                "Sapiens: Lược Sử Loài Người",
                "978-0062316097",
                "Yuval Noah Harari",
                "NXB Tri Thức",
                2021,
                BookGenre.HISTORY,
                Money.of(19.50, EURO),
                "Bức tranh toàn cảnh về hành trình tiến hóa của loài người từ thời đồ đá đến kỷ nguyên công nghệ hiện đại.",
                "#742a2a"
        );
        bookCatalog.save(sapiens);

        Book briefHistory = new Book(
                "Lược Sử Thời Gian (A Brief History of Time)",
                "978-0553380163",
                "Stephen Hawking",
                "NXB Trẻ",
                2019,
                BookGenre.SCIENCE,
                Money.of(16.80, EURO),
                "Khám phá những bí ẩn vĩ đại nhất của vũ trụ: Vụ Nổ Lớn, hố đen, không-thời gian và cơ học lượng tử.",
                "#44337a"
        );
        bookCatalog.save(briefHistory);

        Book zeroToOne = new Book(
                "Zero to One: Không Đến Một",
                "978-0804139298",
                "Peter Thiel",
                "Crown Business",
                2014,
                BookGenre.BUSINESS,
                Money.of(21.00, EURO),
                "Tư duy khởi nghiệp đột phá: làm thế nào để xây dựng sản phẩm MVP độc đáo và tạo ra giá trị mới thay vì sao chép.",
                "#285e61"
        );
        bookCatalog.save(zeroToOne);

        Book designPatterns = new Book(
                "Design Patterns: Elements of Reusable OO Software",
                "978-0201633610",
                "Erich Gamma, Richard Helm, Ralph Johnson, John Vlissides",
                "Addison-Wesley",
                1994,
                BookGenre.PROGRAMMING,
                Money.of(45.00, EURO),
                "23 mẫu thiết kế hướng đối tượng kinh điển của nhóm Gang of Four (GoF) giúp kiến trúc phần mềm linh hoạt và dễ bảo trì.",
                "#4a5568"
        );
        bookCatalog.save(designPatterns);
    }
}
