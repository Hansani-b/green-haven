
package com.greenhaven.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.greenhaven.backend.entity.User;
import com.greenhaven.backend.entity.UserRole;
import com.greenhaven.backend.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("User not found with ID: " + id));
    }

    public User updateUserStatus(Long id, boolean active) {
        User user = getUserById(id);
        user.setActive(active);
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }

    public long getTotalCustomers() {
        return userRepository.countByRole(UserRole.CUSTOMER);
    }
}
