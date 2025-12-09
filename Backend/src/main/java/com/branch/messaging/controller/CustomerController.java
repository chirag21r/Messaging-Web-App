package com.branch.messaging.controller;

import com.branch.messaging.entity.Customer;
import com.branch.messaging.service.CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/customers")
@CrossOrigin(origins = "*")
public class CustomerController {
    
    @Autowired
    private CustomerService customerService;
    
    @GetMapping
    public ResponseEntity<List<Customer>> getAllCustomers() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }
    
    @GetMapping("/{userId}")
    public ResponseEntity<Customer> getCustomerByUserId(@PathVariable Long userId) {
        return customerService.getCustomerByUserId(userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{userId}")
    public ResponseEntity<Customer> updateCustomerInfo(
            @PathVariable Long userId,
            @RequestBody Map<String, String> updates) {
        Customer customer = customerService.updateCustomerInfo(
            userId,
            updates.get("phoneNumber"),
            updates.get("email"),
            updates.get("externalProfile"),
            updates.get("internalInfo")
        );
        return ResponseEntity.ok(customer);
    }
}

