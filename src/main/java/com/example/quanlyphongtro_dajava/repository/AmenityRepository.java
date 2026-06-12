package com.example.quanlyphongtro_dajava.repository;

import com.example.quanlyphongtro_dajava.entity.Amenity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AmenityRepository extends JpaRepository<Amenity, Integer> {
}