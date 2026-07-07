package com.banking.controllers;

import com.banking.advice.ApiResponse;
import com.banking.models.dto.InternationalTransferRequest;
import com.banking.models.services.InternationalTransferService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/international-transfers")
@RequiredArgsConstructor
public class InternationalTransferController {

    private final InternationalTransferService transferService;

    @PostMapping
    public ResponseEntity<ApiResponse<String>> initiateTransfer(
            @Valid @RequestBody InternationalTransferRequest request) {
        
        // Lấy thông tin email của Customer đang đăng nhập từ Security Context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String email = authentication.getName();

        // Thực hiện giao dịch chuyển tiền quốc tế
        String result = transferService.executeTransfer(request, email);

        // Phản hồi kết quả về client theo chuẩn REST API
        return ResponseEntity.ok(ApiResponse.success(result, "Transaction completed successfully"));
    }
}
