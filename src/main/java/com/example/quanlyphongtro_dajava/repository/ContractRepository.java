package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Contract;
import com.example.quanlyphongtro_dajava.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ContractRepository extends JpaRepository<Contract, Long> {
    List<Contract> findByStatus(String status);
    // TÌM KIẾM MỚI: Lấy tất cả hợp đồng dựa theo thực thể Khách thuê (User)
    List<Contract> findByTenant(User tenant);
}