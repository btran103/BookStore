package bookstore;

import bookstore.catalog.Book;
import bookstore.catalog.BookCatalog;
import bookstore.catalog.BookGenre;
import bookstore.customer.CustomerManagement;
import bookstore.customer.RegistrationForm;
import org.junit.jupiter.api.Test;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Transactional
class BookStoreIntegrationTests {

    @Autowired BookCatalog bookCatalog;
    @Autowired UniqueInventory<UniqueInventoryItem> inventory;
    @Autowired OrderManagement<Order> orderManagement;
    @Autowired UserAccountManagement userAccounts;
    @Autowired CustomerManagement customerManagement;
    @Autowired Accountancy accountancy;

    @Test
    void dataInitializersSeedBooksInventoryAndAccounts() {
        assertThat(bookCatalog.findAll()).hasSize(8);
        assertThat(bookCatalog.findByGenre(BookGenre.PROGRAMMING)).hasSize(4);
        assertThat(inventory.findAll()).hasSize(8);
        assertThat(userAccounts.findByUsername("boss")).isPresent();
        assertThat(userAccounts.findByUsername("anh")).isPresent();
    }

    @Test
    void registerNewCustomerCreatesUserAccount() {
        var form = new RegistrationForm("testuser", "Nguyễn Văn Test", "secret", "Hà Nội", "0901234567");
        var customer = customerManagement.createCustomer(form);

        assertThat(customer.getId()).isNotNull();
        assertThat(userAccounts.findByUsername("testuser")).isPresent();
    }

    @Test
    void checkoutDeductsInventoryAndRecordsAccountancyEntry() {
        Book book = bookCatalog.findAll().iterator().next();
        long stockBefore = inventory.findByProduct(book).orElseThrow().getQuantity().getAmount().longValue();
        long entriesBefore = accountancy.findAll().stream().count();

        var customerAccount = userAccounts.findByUsername("anh").orElseThrow();
        Cart cart = new Cart();
        cart.addOrUpdateItem(book, Quantity.of(2));

        Order order = new Order(customerAccount.getId(), Cash.CASH);
        cart.addItemsTo(order);
        orderManagement.payOrder(order);
        orderManagement.completeOrder(order);

        long stockAfter = inventory.findByProduct(book).orElseThrow().getQuantity().getAmount().longValue();
        long entriesAfter = accountancy.findAll().stream().count();

        assertThat(order.isCompleted()).isTrue();
        assertThat(stockAfter).isEqualTo(stockBefore - 2);
        assertThat(entriesAfter).isGreaterThan(entriesBefore);
    }
}
