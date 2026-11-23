package ar.edu.utn.fintech.customer.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name="customers", uniqueConstraints={@UniqueConstraint(name="uk_customer_document",columnNames="document"), @UniqueConstraint(name="uk_customer_email",columnNames="email")})
public class Customer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, length=120) private String name;
    @Column(nullable=false, length=40) private String document;
    @Column(nullable=false, length=150) private String email;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal balance;
    protected Customer() {}
    public Customer(String name, String document, String email, BigDecimal balance) {
        update(name, document, email, balance);
    }
    public void update(String name, String document, String email, BigDecimal balance) {
        this.name=name; this.document=document; this.email=email; this.balance=balance;
    }
    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDocument() { return document; }
    public String getEmail() { return email; }
    public BigDecimal getBalance() { return balance; }
}
