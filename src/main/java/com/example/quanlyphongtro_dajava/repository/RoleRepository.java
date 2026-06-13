package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RoleRepository extends JpaRepository<Role, Integer> {
    // Hàm lấy quyền (Role) để gán cho user mới
    Role findByName(String name);
}