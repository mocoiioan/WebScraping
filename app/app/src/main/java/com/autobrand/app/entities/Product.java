package com.autobrand.app.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.ColumnDefault;

@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column
        private String pictureURL;

        @Column(unique = true, nullable = false)
        private String productName;

        @Column(nullable = false)
        private String productPrice;

        @Column
        @ColumnDefault("0.0")
        private String productPriceRON;

        @Column(length = 5000)
        private String productDescription;

        public Product(String pictureURL, String productName, String productPrice, String productPriceRON, String productDescription) {
                this.pictureURL = pictureURL;
                this.productName = productName;
                this.productPrice = productPrice;
                this.productPriceRON = productPriceRON;
                this.productDescription = productDescription;
        }
}
