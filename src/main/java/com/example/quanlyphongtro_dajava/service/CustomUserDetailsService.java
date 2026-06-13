package com.example.quanlyphongtro_dajava.service;

import com.example.quanlyphongtro_dajava.entity.User;
import com.example.quanlyphongtro_dajava.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collections;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username);

        if (user == null) {
            throw new UsernameNotFoundException("Không tìm thấy tài khoản!");
        }

        // IN RA ĐỂ KIỂM TRA MẬT KHẨU THẬT SỰ TRONG DB
        System.out.println("--- KIỂM TRA ĐĂNG NHẬP ---");
        System.out.println("User tìm thấy: " + user.getUsername());
        System.out.println("Pass lấy từ DB: " + user.getPassword());

        // Kiểm tra xem Role có bị null không
        String roleName = (user.getRole() != null) ? user.getRole().getName() : "ROLE_UNKNOWN";
        System.out.println("Role tìm thấy: " + roleName);

        SimpleGrantedAuthority authority = new SimpleGrantedAuthority(roleName);

        String plainTextPassword = "{noop}" + user.getPassword();

        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(), // Xóa chữ "{noop}" đi, chỉ để user.getPassword()
                Collections.singletonList(authority)
        );
    }
}