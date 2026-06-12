package com.example.quanlyphongtro_dajava.controller;

import com.example.quanlyphongtro_dajava.entity.Contract;
import com.example.quanlyphongtro_dajava.entity.Invoice;
import com.example.quanlyphongtro_dajava.repository.ContractRepository;
import com.example.quanlyphongtro_dajava.repository.InvoiceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/admin/hoa-don")
public class InvoiceController {

    @Autowired
    private InvoiceRepository invoiceRepository;

    @Autowired
    private ContractRepository contractRepository;

    // 1. Hiển thị danh sách Hóa đơn
    @GetMapping
    public String danhSachHoaDon(Model model) {
        List<Invoice> danhSach = invoiceRepository.findAll();
        model.addAttribute("danhSachHoaDon", danhSach);
        return "admin/quan-ly-hoa-don";
    }


    // Hàm hiển thị trang lập hóa đơn
    @GetMapping("/them")
    public String hienThiFormTaoHoaDon(Model model) {
        // Chỉ lấy những hợp đồng đang ở (ACTIVE) để xuất hóa đơn
        model.addAttribute("danhSachHopDong", contractRepository.findByStatus("ACTIVE"));

        return "admin/them-hoa-don";
    }
    // 3. Xử lý lưu và TỰ ĐỘNG TÍNH TOÁN khi Admin bấm "Lưu hóa đơn"
    @PostMapping("/them")
    public String luuHoaDonMoi(Invoice invoice) {
        // Tìm lại hợp đồng gốc trong database để lấy chính xác giá phòng
        Contract contract = contractRepository.findById(invoice.getContract().getId()).orElse(null);

        if (contract != null) {
            // 1. Lấy giá phòng từ hợp đồng sang
            BigDecimal roomCost = contract.getRentalPrice();
            invoice.setRoomCost(roomCost);

            // 2. Chống lỗi Null: Nếu Admin để trống ô nhập tiền điện/nước thì mặc định là 0đ
            BigDecimal electricity = invoice.getElectricityCost() != null ? invoice.getElectricityCost() : BigDecimal.ZERO;
            BigDecimal water = invoice.getWaterCost() != null ? invoice.getWaterCost() : BigDecimal.ZERO;
            BigDecimal other = invoice.getOtherServiceCost() != null ? invoice.getOtherServiceCost() : BigDecimal.ZERO;

            // 3. Thực hiện phép CỘNG dồn tất cả các chi phí
            BigDecimal total = roomCost.add(electricity).add(water).add(other);
            invoice.setTotalAmount(total); // Chốt Tổng tiền

            // 4. Nếu chưa chọn ngày lập, lấy luôn ngày hôm nay
            if (invoice.getInvoiceDate() == null) {
                invoice.setInvoiceDate(LocalDate.now());
            }

            // Mặc định hóa đơn mới sinh ra là "Chưa thanh toán"
            invoice.setStatus("UNPAID");

            // Lưu xuống Database
            invoiceRepository.save(invoice);
        }

        return "redirect:/admin/hoa-don";
    }

    // 4. Xác nhận Đã Thu Tiền
    @PostMapping("/thanh-toan/{id}")
    public String xacNhanThanhToan(@PathVariable Long id) {
        Invoice invoice = invoiceRepository.findById(id).orElse(null);
        if (invoice != null) {
            invoice.setStatus("PAID"); // Đổi trạng thái thành Đã thanh toán
            invoiceRepository.save(invoice);
        }
        return "redirect:/admin/hoa-don";
    }

    // XỬ LÝ LƯU HÓA ĐƠN TỪ FORM TỰ ĐỘNG TÍNH TOÁN
    @PostMapping("/luu")
    public String luuHoaDon(Invoice invoice) {
        // Lưu toàn bộ dữ liệu (tổng tiền, tiền điện, nước...) vào MySQL
        invoiceRepository.save(invoice);

        // Lưu xong thì tự động quay về trang danh sách hóa đơn
        return "redirect:/admin/hoa-don";
    }
}