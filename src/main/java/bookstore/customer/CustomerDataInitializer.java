package bookstore.customer;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.Role;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

@Component
@Order(5)
class CustomerDataInitializer implements DataInitializer {

    private final UserAccountManagement userAccountManagement;
    private final CustomerManagement customerManagement;

    CustomerDataInitializer(UserAccountManagement userAccountManagement, CustomerManagement customerManagement) {
        Assert.notNull(userAccountManagement, "UserAccountManagement must not be null!");
        Assert.notNull(customerManagement, "CustomerManagement must not be null!");
        this.userAccountManagement = userAccountManagement;
        this.customerManagement = customerManagement;
    }

    @Override
    public void initialize() {
        if (userAccountManagement.findByUsername("boss").isPresent()) {
            return;
        }

        userAccountManagement.create("boss", UnencryptedPassword.of("123"), Role.of("BOSS"));

        customerManagement.createCustomer(new RegistrationForm(
                "anh", "Nguyễn Minh Anh", "123", "144 Xuân Thủy, Cầu Giấy, Hà Nội", "0912345678"
        ));
        customerManagement.createCustomer(new RegistrationForm(
                "bao", "Trần Quốc Bảo", "123", "268 Lý Thường Kiệt, Quận 10, TP.HCM", "0987654321"
        ));
    }
}
