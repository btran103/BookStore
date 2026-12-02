package bookstore.customer;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import org.salespointframework.useraccount.UserAccount;

@Entity
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fullName;
    private String address;
    private String phone;

    @OneToOne
    private UserAccount userAccount;

    @SuppressWarnings("unused")
    protected Customer() {
    }

    public Customer(UserAccount userAccount, String fullName, String address, String phone) {
        this.userAccount = userAccount;
        this.fullName = fullName;
        this.address = address;
        this.phone = phone;
    }

    public Long getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getAddress() {
        return address;
    }

    public String getPhone() {
        return phone;
    }

    public UserAccount getUserAccount() {
        return userAccount;
    }
}
