package bookstore.inventory;

import org.salespointframework.inventory.InventoryItem.InventoryItemIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@PreAuthorize("hasRole('BOSS')")
public class InventoryController {

    private final UniqueInventory<UniqueInventoryItem> inventory;

    public InventoryController(UniqueInventory<UniqueInventoryItem> inventory) {
        this.inventory = inventory;
    }

    @GetMapping("/stock")
    public String stock(Model model) {
        var items = inventory.findAll().toList();
        long totalUnits = items.stream()
                .mapToLong(item -> item.getQuantity().getAmount().longValue())
                .sum();
        long lowStockCount = items.stream()
                .filter(item -> item.getQuantity().getAmount().longValue() < 5)
                .count();

        model.addAttribute("stock", items);
        model.addAttribute("totalUnits", totalUnits);
        model.addAttribute("lowStockCount", lowStockCount);
        return "stock";
    }

    @PostMapping("/stock/restock")
    public String restock(@RequestParam("itemId") InventoryItemIdentifier itemId,
                          @RequestParam("amount") long amount,
                          RedirectAttributes redirectAttributes) {
        if (amount <= 0) {
            redirectAttributes.addFlashAttribute("errorMessage", "Số lượng nhập kho phải lớn hơn 0.");
            return "redirect:/stock";
        }

        inventory.findById(itemId).ifPresent(item -> {
            item.increaseQuantity(Quantity.of(amount));
            inventory.save(item);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Đã nhập thêm " + amount + " cuốn cho \"" + item.getProduct().getName() + "\".");
        });

        return "redirect:/stock";
    }
}
