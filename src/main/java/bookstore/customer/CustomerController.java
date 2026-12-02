package bookstore.customer;

import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.Errors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class CustomerController {

    private final CustomerManagement customerManagement;

    public CustomerController(CustomerManagement customerManagement) {
        this.customerManagement = customerManagement;
    }

    @GetMapping("/register")
    public String register(Model model) {
        model.addAttribute("form", new RegistrationForm());
        return "register";
    }

    @PostMapping("/register")
    public String registerNew(@Valid @ModelAttribute("form") RegistrationForm form,
                              Errors result,
                              RedirectAttributes redirectAttributes) {
        if (form.getUsername() != null && !form.getUsername().isBlank()
                && customerManagement.usernameExists(form.getUsername())) {
            result.rejectValue("username", "duplicate", "Tên đăng nhập này đã được sử dụng.");
        }

        if (result.hasErrors()) {
            return "register";
        }

        customerManagement.createCustomer(form);
        redirectAttributes.addFlashAttribute("successMessage",
                "Đăng ký thành công! Bạn có thể đăng nhập bằng tài khoản \"" + form.getUsername() + "\".");
        return "redirect:/login";
    }

    @GetMapping("/customers")
    @PreAuthorize("hasRole('BOSS')")
    public String customers(Model model) {
        model.addAttribute("customerList", customerManagement.findAll().toList());
        return "customers";
    }
}
