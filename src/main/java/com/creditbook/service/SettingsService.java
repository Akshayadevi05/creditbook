
package com.creditbook.service;

import com.creditbook.dto.SettingsRequest;
import com.creditbook.entity.ShopSettings;
import com.creditbook.repository.ShopSettingsRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class SettingsService {

    private final ShopSettingsRepository repo;

    @Value("${app.fine.amount}")
    private BigDecimal startFineAmount;

    @Value("${app.fine.grace-days}")
    private int startGraceDays;

    @Value("${app.default-credit-days}")
    private int startCreditDays;

    public ShopSettings get() {
        return repo.findById(1L)
                .orElseGet(() -> repo.save(defaults()));
    }

    public ShopSettings update(SettingsRequest r) {

        ShopSettings s = get();

        s.setShopName(r.shopName().trim());
        s.setFineAmount(r.fineAmount());
        s.setGraceDays(r.graceDays());
        s.setDefaultCreditDays(r.defaultCreditDays());

        return repo.save(s);
    }

    private ShopSettings defaults() {

        ShopSettings s = new ShopSettings();

        s.setShopName("Murugan Stores");
        s.setFineAmount(startFineAmount);
        s.setGraceDays(startGraceDays);
        s.setDefaultCreditDays(startCreditDays);

        return s;
    }
}
