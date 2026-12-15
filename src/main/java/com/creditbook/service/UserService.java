package com.creditbook.service;
import com.creditbook.dto.StaffRequest;
import com.creditbook.dto.UserResponse;
import com.creditbook.entity.Branch;
import com.creditbook.entity.Role;
import com.creditbook.entity.User;
import com.creditbook.exception.BadRequestException;
import com.creditbook.exception.ResourceNotFoundException;
import com.creditbook.repository.BranchRepository;
import com.creditbook.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository userRepo;
    private final BranchRepository branchRepo;
    private final PasswordEncoder passwordEncoder;
    public UserResponse createStaff(StaffRequest r) {
        String email = r.email().trim().toLowerCase();
        if (userRepo.existsByEmail(email)) {
            throw new BadRequestException("A user with this email already exists");
        }
        Branch branch = branchRepo.findById(r.branchId())
                .orElseThrow(() -> new ResourceNotFoundException("Branch not found: " + r.branchId()));
        User u = new User();
        u.setName(r.name().trim());
        u.setEmail(email);
        u.setPasswordHash(passwordEncoder.encode(r.password()));
        u.setRole(Role.STAFF);
        u.setBranch(branch);
        return UserResponse.from(userRepo.save(u));
    }
    public List<UserResponse> list() {
        return userRepo.findAll().stream().map(UserResponse::from).toList();
    }
    public UserResponse setActive(Long id, boolean active) {
        User u = userRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + id));
        if (u.getRole() == Role.OWNER) {
            throw new BadRequestException("The owner login cannot be disabled");
        }
        u.setActive(active);
        return UserResponse.from(userRepo.save(u));
    }
}
