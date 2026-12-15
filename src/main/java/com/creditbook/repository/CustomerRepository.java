package com.creditbook.repository;
import com.creditbook.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CustomerRepository extends JpaRepository<Customer, Long> {
    boolean existsByPhone(String phone);

    boolean existsByPhoneAndIdNot(String phone, Long id);

    List<Customer> findByNameContainingIgnoreCaseOrPhoneContaining(String name, String phone);
}