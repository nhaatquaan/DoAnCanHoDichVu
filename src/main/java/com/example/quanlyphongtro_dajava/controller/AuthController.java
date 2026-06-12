package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Room;
import com.example.quanlyphongtro_dajava.repository.RoomRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class AuthController {

    @Autowired
    private RoomRepository roomRepository;



    @GetMapping("/login")
    public String trangDangNhap() {
        return "login";
    }
}