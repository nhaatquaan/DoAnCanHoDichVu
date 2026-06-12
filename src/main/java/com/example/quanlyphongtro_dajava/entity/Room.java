package com.example.quanlyphongtro_dajava.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    // ĐÃ BỔ SUNG TRƯỜNG NÀY (Ánh xạ với cột description dạng TEXT trong MySQL)
    @Column(columnDefinition = "TEXT")
    private String description;

    private String address;
    private Double area;
    private BigDecimal price;
    private String status; // Trạng thái: AVAILABLE, RENTED, MAINTENANCE
    @Column(name = "electricity_fee")
    private String electricityFee;

    @Column(name = "water_fee")
    private String waterFee;

    @Column(name = "parking_fee")
    private String parkingFee;

    @Column(name = "service_fee")
    private String serviceFee;
    // Nối quan hệ Nhiều-Nhiều với bảng Tiện ích
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "room_amenities",
            joinColumns = @JoinColumn(name = "room_id"),
            inverseJoinColumns = @JoinColumn(name = "amenity_id")
    )
    private java.util.List<Amenity> amenities;
    // Nối quan hệ Nhiều-Một với bảng Loại phòng
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "ward")
    private String ward;

    @Column(name = "district")
    private String district;

    @Column(name = "city")
    private String city;
}