package com.creditbook.controller;
import com.creditbook.dto.StaffRequest;
import com.creditbook.dto.UserResponse;
import com.creditbook.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createStaff(@Valid @RequestBody StaffRequest request) {
        return userService.createStaff(request);
    }

    @GetMapping
    public List<UserResponse> list() {
        return userService.list();
    }

    // /api/users/2/status?active=false disables, active=true enables again
    @PutMapping("/{id}/status")
    public UserResponse setStatus(@PathVariable Long id, @RequestParam boolean active) {
        return userService.setActive(id, active);
    }
}