package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Role;
import com.example.quanlyphongtro_dajava.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Thêm 2 hàm này để check trùng lặp khi khách đăng ký
    User findByUsername(String username);
    User findByEmail(String email);

    List<User> findByRole(Role tenantRole);
}