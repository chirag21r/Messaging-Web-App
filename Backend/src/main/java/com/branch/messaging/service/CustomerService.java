package com.branch.messaging.service;

import com.branch.messaging.entity.Customer;
import com.branch.messaging.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CustomerService {
    
    @Autowired
    private CustomerRepository customerRepository;
    
    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }
    
    public Optional<Customer> getCustomerByUserId(Long userId) {
        return customerRepository.findByUserId(userId);
    }
    
    public Customer updateCustomerInfo(Long userId, String phoneNumber, String email, 
                                      String externalProfile, String internalInfo) {
        Optional<Customer> customerOpt = customerRepository.findByUserId(userId);
        Customer customer;
        
        if (customerOpt.isPresent()) {
            customer = customerOpt.get();
        } else {
            customer = new Customer();
            customer.setUserId(userId);
        }
        
        if (phoneNumber != null) customer.setPhoneNumber(phoneNumber);
        if (email != null) customer.setEmail(email);
        if (externalProfile != null) customer.setExternalProfile(externalProfile);
        if (internalInfo != null) customer.setInternalInfo(internalInfo);
        
        return customerRepository.save(customer);
    }
}

