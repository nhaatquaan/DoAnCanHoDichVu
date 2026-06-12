package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Invoice;
import com.example.quanlyphongtro_dajava.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface InvoiceRepository extends JpaRepository<Invoice, Long> {
    // Tự động tìm Hóa đơn dựa vào Khách thuê nằm trong Hợp đồng
    List<Invoice> findByContractTenant(User tenant);
}