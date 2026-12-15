package com.creditbook.service;
import com.creditbook.dto.BranchRequest;
import com.creditbook.dto.BranchResponse;
import com.creditbook.entity.Branch;
import com.creditbook.exception.BadRequestException;
import com.creditbook.repository.BranchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BranchService {
    private final BranchRepository branchRepo;

    public BranchResponse create(BranchRequest r) {
        if (branchRepo.existsByName(r.name().trim())) {
            throw new BadRequestException("Branch name already exists");
        }
        Branch b = new Branch();
        b.setName(r.name().trim());
        b.setAddress(r.address());
        return BranchResponse.from(branchRepo.save(b));
    }

    public List<BranchResponse> list() {
        return branchRepo.findAll().stream().map(BranchResponse::from).toList();
    }
}