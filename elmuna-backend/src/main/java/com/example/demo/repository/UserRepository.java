package com.example.demo.repository;

import com.example.demo.model.Role;
import com.example.demo.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByGuruId(Long guruId);
    boolean existsBySiswaNis(String siswaNis);
    Optional<User> findByGuruId(Long guruId);
    Optional<User> findBySiswaNis(String siswaNis);
    List<User> findByRole(Role role);
}