package com.vistula.crudrest.service;

import com.vistula.crudrest.model.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class CustomerService {
    private final Map<Long, Customer> storage = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(1);

    public CustomerService() {
        create(new Customer(null, "John", "Doe", "john.doe@example.com"));
        create(new Customer(null, "Anna", "Kowalska", "anna.kowalska@example.com"));
        create(new Customer(null, "Marek", "Nowak", "marek.nowak@example.com"));
    }

    public List<Customer> findAll(String name) {
        if (name == null || name.isBlank()) {
            return new ArrayList<>(storage.values());
        }
        String query = name.toLowerCase();
        return storage.values().stream()
                .filter(c -> c.getFirstName().toLowerCase().contains(query)
                        || c.getLastName().toLowerCase().contains(query))
                .toList();
    }

    public Customer findById(Long id) {
        Customer customer = storage.get(id);
        if (customer == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found with id: " + id);
        }
        return customer;
    }

    public Customer create(Customer customer) {
        validate(customer);
        long id = idSequence.getAndIncrement();
        Customer created = new Customer(id, customer.getFirstName(), customer.getLastName(), customer.getEmail());
        storage.put(id, created);
        return created;
    }

    public Customer update(Long id, Customer customer) {
        if (!storage.containsKey(id)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found with id: " + id);
        }
        validate(customer);
        Customer updated = new Customer(id, customer.getFirstName(), customer.getLastName(), customer.getEmail());
        storage.put(id, updated);
        return updated;
    }

    public void delete(Long id) {
        if (storage.remove(id) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Customer not found with id: " + id);
        }
    }

    public long count() {
        return storage.size();
    }

    private void validate(Customer c) {
        if (c == null
                || c.getFirstName() == null || c.getFirstName().isBlank()
                || c.getLastName() == null || c.getLastName().isBlank()
                || c.getEmail() == null || c.getEmail().isBlank()
                || !c.getEmail().contains("@")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "First name, last name, and valid email are required");
        }
    }
}
