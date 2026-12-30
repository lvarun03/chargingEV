package com.evcharging.service;

import com.evcharging.dto.UserRegistrationDto;
import com.evcharging.entity.User;

import java.util.List;

public interface UserService {

    User registerCustomer(UserRegistrationDto registrationDto);

    User findByEmail(String email);

    User findById(Long id);

    List<User> findAllCustomers();

    long countCustomers();

    boolean emailExists(String email);
}
