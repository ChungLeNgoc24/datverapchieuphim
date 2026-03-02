package com.example.datvexemphim.entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "account")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Account {
    @Id
    @Column(name = "username", length = 45)
    private String username; // Khóa chính là VARCHAR(45)

    @Column(nullable = false)
    private String password;

    @Builder.Default
    @Column(name = "is_delete")
    private Boolean isDelete = false; // BIT(1) trong SQL tương ứng Boolean

    @Builder.Default
    @Column(name = "is_enable")
    private Boolean isEnable = true;

    @Column(name = "verification_code")
    private String verificationCode;

    /**
     * mappedBy trỏ đến biến 'account' trong AccountRole.java
     * CascadeType.ALL để tự động INSERT/UPDATE bảng account_role
     */
    @OneToMany(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.EAGER, orphanRemoval = true)
    @Builder.Default
    private Set<AccountRole> accountRoles = new HashSet<>();

    /**
     * mappedBy trỏ đến biến 'account' trong Customer.java
     */
    @OneToOne(mappedBy = "account", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Customer customer;

    // --- HELPER METHODS: ĐẢM BẢO ĐỒNG BỘ 2 CHIỀU ---

    /**
     * Dùng hàm này thay vì getAccountRoles().add()
     * Để chắc chắn Hibernate lấy được username gán vào bảng account_role
     */
    public void addAccountRole(AccountRole accountRole) {
        if (this.accountRoles == null) {
            this.accountRoles = new HashSet<>();
        }
        this.accountRoles.add(accountRole);
        accountRole.setAccount(this); // Thiết lập phía chủ sở hữu (AccountRole)
    }

    /**
     * Dùng hàm này để gán quan hệ 1-1 với Customer
     */
    public void setCustomer(Customer customer) {
        this.customer = customer;
        if (customer != null) {
            customer.setAccount(this); // Thiết lập phía đối diện
        }
    }
}