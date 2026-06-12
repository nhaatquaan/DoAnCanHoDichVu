package com.example.quanlyphongtro_dajava.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "contracts")
public class Contract {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ: 1 Hợp đồng thuộc về 1 Khách thuê (User)
    @ManyToOne
    @JoinColumn(name = "tenant_id", nullable = false)
    private User tenant;

    // Quan hệ: 1 Hợp đồng gắn với 1 Căn phòng (Room)
    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private BigDecimal deposit; // Tiền cọc

    @Column(name = "rental_price", nullable = false)
    private BigDecimal rentalPrice; // Giá thuê chốt trên hợp đồng

    // Trạng thái hợp đồng: ACTIVE (Đang có hiệu lực), EXPIRED (Đã hết hạn), TERMINATED (Đã chấm dứt)
    private String status = "ACTIVE";
}