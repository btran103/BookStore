package bookstore.order;

import bookstore.catalog.Book;
import org.salespointframework.accountancy.Accountancy;
import org.salespointframework.accountancy.AccountancyEntry;
import org.salespointframework.core.Currencies;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderCompletionFailure;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.order.OrderStatus;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccount;
import org.salespointframework.useraccount.web.LoggedIn;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.SessionAttributes;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.money.MonetaryAmount;
import java.util.Optional;

@Controller
@SessionAttributes("cart")
public class OrderController {

    private final OrderManagement<Order> orderManagement;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final Accountancy accountancy;

    public OrderController(OrderManagement<Order> orderManagement,
                           UniqueInventory<UniqueInventoryItem> inventory,
                           Accountancy accountancy) {
        this.orderManagement = orderManagement;
        this.inventory = inventory;
        this.accountancy = accountancy;
    }

    @ModelAttribute("cart")
    public Cart initializeCart() {
        return new Cart();
    }

    @PostMapping("/cart")
    public String addBookToCart(@RequestParam("pid") Book book,
                                @RequestParam(value = "number", defaultValue = "1") int number,
                                @ModelAttribute Cart cart,
                                RedirectAttributes redirectAttributes) {
        int amount = Math.max(1, Math.min(number, 20));

        long availableStock = inventory.findByProductIdentifier(book.getId())
                .map(item -> item.getQuantity().getAmount().longValue())
                .orElse(0L);

        long currentInCart = cart.getQuantity(book).getAmount().longValue();

        if (availableStock <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Sách \"" + book.getName() + "\" hiện đã hết hàng.");
            return "redirect:/book/" + book.getId();
        }

        if (currentInCart + amount > availableStock) {
            redirectAttributes.addFlashAttribute("errorMessage",
                    "Chỉ còn " + availableStock + " cuốn trong kho (giỏ hàng đã có " + currentInCart + " cuốn).");
            return "redirect:/cart";
        }

        cart.addOrUpdateItem(book, Quantity.of(amount));
        redirectAttributes.addFlashAttribute("successMessage",
                "Đã thêm " + amount + " cuốn \"" + book.getName() + "\" vào giỏ hàng.");
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String basket(@ModelAttribute Cart cart, Model model) {
        model.addAttribute("cart", cart);
        return "cart";
    }

    @PostMapping("/cart/remove")
    public String removeItem(@RequestParam("itemId") String itemId,
                             @ModelAttribute Cart cart,
                             RedirectAttributes redirectAttributes) {
        cart.removeItem(itemId);
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa sản phẩm khỏi giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/cart/clear")
    public String clearCart(@ModelAttribute Cart cart, RedirectAttributes redirectAttributes) {
        cart.clear();
        redirectAttributes.addFlashAttribute("successMessage", "Đã xóa toàn bộ giỏ hàng.");
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    @PreAuthorize("isAuthenticated()")
    public String checkout(@ModelAttribute Cart cart,
                           @LoggedIn Optional<UserAccount> userAccount,
                           RedirectAttributes redirectAttributes) {
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Giỏ hàng đang trống.");
            return "redirect:/cart";
        }

        return userAccount.map(account -> {
            Order order = new Order(account.getId(), Cash.CASH);
            cart.addItemsTo(order);

            try {
                orderManagement.payOrder(order);
                orderManagement.completeOrder(order);
                cart.clear();
                redirectAttributes.addFlashAttribute("successMessage",
                        "Đặt hàng thành công! Đơn hàng đã được thanh toán và tự động cập nhật tồn kho.");
                return "redirect:/orders/my";
            } catch (OrderCompletionFailure ex) {
                redirectAttributes.addFlashAttribute("errorMessage",
                        "Không thể hoàn tất đơn hàng vì số lượng tồn kho không đủ. Vui lòng kiểm tra lại giỏ hàng.");
                return "redirect:/cart";
            }
        }).orElse("redirect:/login");
    }

    @GetMapping("/orders/my")
    @PreAuthorize("isAuthenticated()")
    public String myOrders(@LoggedIn UserAccount userAccount, Model model) {
        var orders = orderManagement.findBy(userAccount).toList();
        model.addAttribute("orders", orders);
        return "my-orders";
    }

    @GetMapping("/orders")
    @PreAuthorize("hasRole('BOSS')")
    public String allOrders(Model model) {
        var completedOrders = orderManagement.findBy(OrderStatus.COMPLETED).toList();
        MonetaryAmount totalRevenue = accountancy.findAll().stream()
                .map(AccountancyEntry::getValue)
                .reduce(Currencies.ZERO_EURO, MonetaryAmount::add);

        model.addAttribute("ordersCompleted", completedOrders);
        model.addAttribute("totalRevenue", totalRevenue);
        model.addAttribute("accountancyEntries", accountancy.findAll().toList());
        return "orders";
    }
}
