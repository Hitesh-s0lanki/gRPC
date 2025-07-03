package com.grpc.user.repository;

import org.springframework.data.repository.CrudRepository;

import com.grpc.user.model.Customer;

public interface CustomerRepo extends CrudRepository<Customer, Integer> {
}
