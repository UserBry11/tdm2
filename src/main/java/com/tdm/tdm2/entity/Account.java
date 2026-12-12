package com.tdm.tdm2.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name="accounts")
public class Account {
    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id;

    @Column(name="account_number", nullable=false, length=28)
    private String accountNumber;

    @Column(name="account_type", nullable=false)
    private String accountType;

    @Column(nullable=false, precision=15, scale=2)
    private BigDecimal balance;

    @Column(nullable=false)
    private String status;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="customer_id",nullable=false)
    private Customer customer;

    public Account(){}
    public Account(String accountNumber, String accountType, BigDecimal balance, String status) {
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.status = status;
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }

    public String getAccountType() { return accountType; }
    public void setAccountType(String accountType) { this.accountType = accountType; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public Customer getCustomer() { return customer; }
    public void setCustomer(Customer customer) { this.customer = customer; }
}
