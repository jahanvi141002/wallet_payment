package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.model.Settlement;
import com.aigreentick.walletpayment.service.SettlementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    @Autowired
    private SettlementService settlementService;

    /**
     * Create settlement for a merchant
     */
    @PostMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponse<Settlement>> createSettlement(
            @PathVariable String merchantId,
            @RequestParam String settlementDate) {
        LocalDate date = LocalDate.parse(settlementDate);
        Settlement settlement = settlementService.createSettlement(merchantId, date);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Settlement created successfully", settlement));
    }

    /**
     * Process settlement
     */
    @PutMapping("/{settlementId}/process")
    public ResponseEntity<ApiResponse<Settlement>> processSettlement(@PathVariable String settlementId) {
        Settlement settlement = settlementService.processSettlement(settlementId);
        return ResponseEntity.ok(ApiResponse.success("Settlement processed successfully", settlement));
    }

    /**
     * Mark settlement as failed
     */
    @PutMapping("/{settlementId}/fail")
    public ResponseEntity<ApiResponse<Settlement>> failSettlement(
            @PathVariable String settlementId,
            @RequestParam(required = false) String reason) {
        Settlement settlement = settlementService.failSettlement(settlementId, reason);
        return ResponseEntity.ok(ApiResponse.success("Settlement marked as failed", settlement));
    }

    /**
     * Get settlement by ID
     */
    @GetMapping("/{settlementId}")
    public ResponseEntity<ApiResponse<Settlement>> getSettlementById(@PathVariable String settlementId) {
        Settlement settlement = settlementService.getSettlementById(settlementId);
        return ResponseEntity.ok(ApiResponse.success("Settlement retrieved successfully", settlement));
    }

    /**
     * Get all settlements for a merchant
     */
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponse<List<Settlement>>> getSettlementsByMerchantId(
            @PathVariable String merchantId) {
        List<Settlement> settlements = settlementService.getSettlementsByMerchantId(merchantId);
        return ResponseEntity.ok(ApiResponse.success("Settlements retrieved successfully", settlements));
    }

    /**
     * Get settlements by merchant and status
     */
    @GetMapping("/merchant/{merchantId}/status/{status}")
    public ResponseEntity<ApiResponse<List<Settlement>>> getSettlementsByMerchantIdAndStatus(
            @PathVariable String merchantId,
            @PathVariable String status) {
        List<Settlement> settlements = settlementService.getSettlementsByMerchantIdAndStatus(merchantId, status);
        return ResponseEntity.ok(ApiResponse.success("Settlements retrieved successfully", settlements));
    }

    /**
     * Get pending settlements for a merchant
     */
    @GetMapping("/merchant/{merchantId}/pending")
    public ResponseEntity<ApiResponse<List<Settlement>>> getPendingSettlements(
            @PathVariable String merchantId) {
        List<Settlement> settlements = settlementService.getPendingSettlements(merchantId);
        return ResponseEntity.ok(ApiResponse.success("Pending settlements retrieved successfully", settlements));
    }
}

