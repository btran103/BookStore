package bookstore.inventory;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

@Component
@Order(20)
class InventoryDataInitializer implements DataInitializer {

    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final BookCatalog bookCatalog;

    InventoryDataInitializer(UniqueInventory<UniqueInventoryItem> inventory, BookCatalog bookCatalog) {
        Assert.notNull(inventory, "Inventory must not be null!");
        Assert.notNull(bookCatalog, "BookCatalog must not be null!");
        this.inventory = inventory;
        this.bookCatalog = bookCatalog;
    }

    @Override
    public void initialize() {
        int index = 0;
        for (Book book : bookCatalog.findAll()) {
            if (inventory.findByProduct(book).isEmpty()) {
                // Give varied realistic stock (including one low-stock item for demo)
                long initialQty = switch (index % 4) {
                    case 0 -> 15;
                    case 1 -> 8;
                    case 2 -> 3;
                    default -> 12;
                };
                inventory.save(new UniqueInventoryItem(book, Quantity.of(initialQty)));
            }
            index++;
        }
    }
}
