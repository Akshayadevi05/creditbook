package com.creditbook.repository;
import com.creditbook.entity.Branch;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BranchRepository extends JpaRepository<Branch, Long> {
    boolean existsByName(String name);
}
