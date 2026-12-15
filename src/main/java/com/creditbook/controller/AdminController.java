// ---------- File 3: AdminController.java ----------
package com.creditbook.controller;
import com.creditbook.service.FineService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.Map;
@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {
    private final FineService fineService;
    // manual trigger so we can test the fine job in Postman without waiting for midnight
    @PostMapping("/apply-fines")
    public Map<String, Integer> applyFines() {
        return Map.of("finesAdded", fineService.applyFines());
    }
}
