package com.tdm.tdm2.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name="datasets")
public class Dataset {

    @Id
    @GeneratedValue(strategy= GenerationType.UUID)
    private UUID id;

    @Column(nullable=false)
    private String name;

    private String description;

    @Column(nullable=false)
    private boolean masked;

    @Column(name="created_at", nullable=false, updatable=false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy="dataset", cascade=CascadeType.ALL, orphanRemoval=true)
    private List<Customer> customers = new ArrayList<>();

    @PrePersist
    protected void onCreate(){
        this.createdAt=LocalDateTime.now();
    }

    public Dataset(){}
    public Dataset(String name, String description, boolean masked) {
        this.name = name;
        this.description = description;
        this.masked = masked;
    }

    public void addCustomer(Customer customer){
        customers.add(customer);
        customer.setDataset(this);
    }
    // Getters and Setters
    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public boolean isMasked() { return masked; }
    public void setMasked(boolean masked) { this.masked = masked; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public List<Customer> getCustomers() { return customers; }
    public void setCustomers(List<Customer> customers) { this.customers = customers; }
}
