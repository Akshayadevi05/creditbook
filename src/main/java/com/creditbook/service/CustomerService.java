package com.creditbook.service;
import com.creditbook.dto.CustomerRequest;
import com.creditbook.dto.CustomerResponse;
import com.creditbook.entity.Customer;
import com.creditbook.exception.BadRequestException;
import com.creditbook.exception.ResourceNotFoundException;
import com.creditbook.repository.CustomerRepository;
import com.creditbook.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
@Service
@RequiredArgsConstructor
public class CustomerService {
    private final CustomerRepository customerRepo;
    private final TransactionRepository txRepo;
    private final BalanceService balanceService;
    public CustomerResponse create(CustomerRequest r) {
        if (customerRepo.existsByPhone(r.phone())) {
            throw new BadRequestException("A customer with this phone number already exists");
        }
        Customer c = new Customer();
        c.setName(r.name().trim());
        c.setPhone(r.phone());
        c.setAddress(r.address());
        return toResponse(customerRepo.save(c));
    }
    public CustomerResponse update(Long id, CustomerRequest r) {
        Customer c = find(id);
        if (customerRepo.existsByPhoneAndIdNot(r.phone(), id)) {
            throw new BadRequestException("Another customer already uses this phone number");
        }
        c.setName(r.name().trim());
        c.setPhone(r.phone());
        c.setAddress(r.address());
        return toResponse(customerRepo.save(c));
    }
    public CustomerResponse get(Long id) {
        return toResponse(find(id));
    }
    public List<CustomerResponse> list(String search) {
        List<Customer> customers = (search == null || search.isBlank())
                ? customerRepo.findAll()
                : customerRepo.findByNameContainingIgnoreCaseOrPhoneContaining(search, search);
        return customers.stream().map(this::toResponse).toList();
    }
    public void delete(Long id) {
        Customer c = find(id);
        if (txRepo.existsByCustomerId(id)) {
            throw new BadRequestException("Cannot delete: this customer has transactions");
        }
        customerRepo.delete(c);
    }
    private Customer find(Long id) {
        return customerRepo.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Customer not found: " + id));
    }
    private CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(
                c.getId(), c.getName(), c.getPhone(), c.getAddress(),
                balanceService.pendingBalance(c.getId()),
                balanceService.status(c.getId()));
    }
}

