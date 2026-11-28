package ar.edu.utn.fintech.product.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name="products")
public class Product {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false) private Long customerId;
    @Column(nullable=false, length=80) private String name;
    @Column(nullable=false, length=30) private String type;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal amount;
    protected Product() {}
    public Product(Long customerId, String name, String type, BigDecimal amount) {
        this.customerId=customerId; this.name=name; this.type=type; this.amount=amount;
    }
    public void update(String name, String type, BigDecimal amount) {
        this.name = name; this.type = type; this.amount = amount;
    }
    public Long getId() { return id; }
    public Long getCustomerId() { return customerId; }
    public String getName() { return name; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
}
