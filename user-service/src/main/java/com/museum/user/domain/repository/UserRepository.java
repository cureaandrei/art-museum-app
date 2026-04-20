
package com.museum.user.domain.repository;

import com.museum.user.domain.model.User;
import com.museum.user.domain.model.UserRole;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    List<User> findAll();
    List<User> findByRole(UserRole role);
    void deleteById(UUID id);
}
