package com.example.datvexemphim.controller;

import com.example.datvexemphim.config.VNPAYConfig;
import com.example.datvexemphim.service.PaymentService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@RestController
@RequestMapping("/api/payment")
@CrossOrigin("*")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @GetMapping("/create-payment")
    public ResponseEntity<?> createPayment(HttpServletRequest request,
                                           @RequestParam long amount,
                                           @RequestParam String orderInfo) {
        String url = paymentService.createPaymentUrl(amount, orderInfo, request);
        Map<String, String> result = new HashMap<>();
        result.put("status", "OK");
        result.put("url", url);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/vnpay-callback")
    public ResponseEntity<?> paymentCallback(@RequestParam Map<String, String> queryParams) {
        String vnp_SecureHash = queryParams.get("vnp_SecureHash");

        // 1. Tạo bản sao tham số để kiểm tra chữ ký
        Map<String, String> fields = new HashMap<>(queryParams);
        fields.remove("vnp_SecureHash");
        fields.remove("vnp_SecureHashType");

        // 2. Sắp xếp và build chuỗi băm
        List<String> fieldNames = new ArrayList<>(fields.keySet());
        Collections.sort(fieldNames);
        StringBuilder hashData = new StringBuilder();
        Iterator<String> itr = fieldNames.iterator();
        while (itr.hasNext()) {
            String fieldName = itr.next();
            String fieldValue = fields.get(fieldName);
            if ((fieldValue != null) && (fieldValue.length() > 0)) {
                hashData.append(fieldName);
                hashData.append('=');
                // VNPAY 2.1.0 trả về đã encoded, dùng thẳng tham số từ request
                hashData.append(URLEncoder.encode(fieldValue, StandardCharsets.UTF_8));
                if (itr.hasNext()) {
                    hashData.append('&');
                }
            }
        }

        // 3. So sánh chữ ký để đảm bảo giao dịch không bị thay đổi
        String checkSum = VNPAYConfig.hmacSHA512(VNPAYConfig.vnp_HashSecret, hashData.toString());

        Map<String, String> response = new HashMap<>();
        if (checkSum.equalsIgnoreCase(vnp_SecureHash)) {
            String vnp_ResponseCode = queryParams.get("vnp_ResponseCode");
            if ("00".equals(vnp_ResponseCode)) {
                response.put("status", "Success");
                response.put("message", "Thanh toán thành công");
                response.put("txnRef", queryParams.get("vnp_TxnRef"));
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "Fail");
                response.put("message", "Giao dịch thất bại (Mã lỗi: " + vnp_ResponseCode + ")");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
            }
        } else {
            response.put("status", "Fail");
            response.put("message", "Chữ ký không hợp lệ - Giao dịch có thể đã bị can thiệp");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
        }
    }
}