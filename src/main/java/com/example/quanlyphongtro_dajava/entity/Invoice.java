package com.example.quanlyphongtro_dajava.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "invoices")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Hóa đơn được sinh ra dựa trên 1 Hợp đồng cụ thể
    @ManyToOne
    @JoinColumn(name = "contract_id", nullable = false)
    private Contract contract;

    @Column(name = "invoice_date", nullable = false)
    private LocalDate invoiceDate;

    // Tiền phòng (Tự động copy từ hợp đồng sang)
    @Column(name = "room_cost", nullable = false)
    private BigDecimal roomCost;

    // Tiền điện, nước, dịch vụ phát sinh trong tháng
    @Column(name = "electricity_cost")
    private BigDecimal electricityCost;

    @Column(name = "water_cost")
    private BigDecimal waterCost;

    @Column(name = "other_service_cost")
    private BigDecimal otherServiceCost;

    // Tổng tiền = Tiền phòng + Điện + Nước + Dịch vụ
    @Column(name = "total_amount", nullable = false)
    private BigDecimal totalAmount;

    // Trạng thái: UNPAID (Chưa thu), PAID (Đã thu)
    private String status = "UNPAID";
}