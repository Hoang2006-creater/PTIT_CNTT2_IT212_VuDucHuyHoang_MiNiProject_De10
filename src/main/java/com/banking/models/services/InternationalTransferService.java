package com.banking.models.services;

import com.banking.exceptions.BusinessException;
import com.banking.exceptions.KycVerificationRequiredException;
import com.banking.models.constant.KycStatus;
import com.banking.models.dto.InternationalTransferRequest;
import com.banking.models.entities.Customer;
import com.banking.models.repositories.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class InternationalTransferService {

    private final CustomerRepository customerRepository;
    private static final BigDecimal EXCHANGE_RATE_VND_TO_USD = new BigDecimal("25000");
    private static final BigDecimal KYC_THRESHOLD_USD = new BigDecimal("1000");

    @Transactional
    public String executeTransfer(InternationalTransferRequest request, String customerEmail) {
        // 1. Tìm thông tin khách hàng từ email người dùng đăng nhập
        Customer customer = customerRepository.findByEmail(customerEmail)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND.value(), "Customer not found with email: " + customerEmail));

        BigDecimal amount = request.getAmount();
        String currency = request.getCurrency();
        BigDecimal amountInUsd;

        // 2. Quy đổi tiền tệ sang USD dùng tỷ giá cố định 1 USD = 25,000 VND
        if ("USD".equalsIgnoreCase(currency)) {
            amountInUsd = amount;
        } else if ("VND".equalsIgnoreCase(currency)) {
            // Sử dụng HALF_UP và scale = 4 để đảm bảo độ chính xác cho tiền tệ
            amountInUsd = amount.divide(EXCHANGE_RATE_VND_TO_USD, 4, RoundingMode.HALF_UP);
        } else {
            throw new BusinessException(HttpStatus.BAD_REQUEST.value(), "Unsupported currency: " + currency);
        }

        // 3. Kiểm tra điều kiện KYC
        // Sử dụng compareTo để so sánh BigDecimal thay vì equals
        if (amountInUsd.compareTo(KYC_THRESHOLD_USD) > 0) {
            if (customer.getKycStatus() != KycStatus.VERIFIED) {
                throw new KycVerificationRequiredException(
                        "Giao dịch bị từ chối do tài khoản chưa hoàn tất xác minh danh tính eKYC."
                );
            }
        }

        // 4. Giả lập thực hiện giao dịch thành công
        return "Transfer Success";
    }
}
