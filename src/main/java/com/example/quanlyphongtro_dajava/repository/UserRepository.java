package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Role;
import com.example.quanlyphongtro_dajava.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Tìm tất cả user đang đóng vai trò (Role) cụ thể
    List<User> findByRole(Role role);
    // Tìm User bằng username (dùng khi đăng nhập)
    User findByUsername(String username);
}