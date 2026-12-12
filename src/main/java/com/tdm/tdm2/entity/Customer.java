package com.tdm.tdm2.entity;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="customers")
public class Customer {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id;

    @Column(name="first_name", nullable=false)
    private String firstName;

    @Column(name="last_name", nullable=false)
    private String lastName;

    @Column(nullable=false)
    private String email;

    @Column(nullable=false, length=11)
    private String ssn;

    @Column(nullable=false, length=2)
    private String state;

    @Column(name="credit_score", nullable=false)
    private int creditScore;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="dataset_id", nullable=false)
    private Dataset dataset;

    @OneToMany(mappedBy="customer", cascade=CascadeType.ALL, orphanRemoval = true)
    private List<Account> accounts = new ArrayList<>();

    public Customer(){}
    public Customer(String firstName, String lastName, String email, String ssn, String state, int creditScore) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.ssn = ssn;
        this.state = state;
        this.creditScore = creditScore;
    }

    // Helper method to keep both sides of the relationship in sync
    public void addAccount(Account account){
        accounts.add(account);
        account.setCustomer(this);
    }

    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSsn() { return ssn; }
    public void setSsn(String ssn) { this.ssn = ssn; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public int getCreditScore() { return creditScore; }
    public void setCreditScore(int creditScore) { this.creditScore = creditScore; }

    public Dataset getDataset() { return dataset; }
    public void setDataset(Dataset dataset) { this.dataset = dataset; }

    public List<Account> getAccounts() { return accounts; }
    public void setAccounts(List<Account> accounts) { this.accounts = accounts; }
}
