package com.hcl.store;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(unique = true)
    public Long sourceId;

    public String title;
    public BigDecimal price;
    public String category;

    @Column(length = 2000)
    public String description;

    @Column(length = 1000)
    public String image;
}
