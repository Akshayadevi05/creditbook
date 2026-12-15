
package com.creditbook.dto;

import com.creditbook.entity.ShopSettings;

import java.math.BigDecimal;

public record SettingsResponse(

        String shopName,
        BigDecimal fineAmount,
        int graceDays,
        int defaultCreditDays

) {

    public static SettingsResponse from(ShopSettings s) {

        return new SettingsResponse(
                s.getShopName(),
                s.getFineAmount(),
                s.getGraceDays(),
                s.getDefaultCreditDays()
        );
    }
}
