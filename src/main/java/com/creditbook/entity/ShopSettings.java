
package com.creditbook.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "shop_settings")
@Getter
@Setter
@NoArgsConstructor
public class ShopSettings {

    // Only one settings row
    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private String shopName;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal fineAmount;

    private int graceDays;

    private int defaultCreditDays;
}
