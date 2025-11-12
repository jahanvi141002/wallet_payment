package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.dto.MerchantRequest;
import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.service.MerchantService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    @Autowired
    private MerchantService merchantService;

    /**
     * Register a new merchant
     */
    @PostMapping
    public ResponseEntity<ApiResponse<Merchant>> registerMerchant(@Valid @RequestBody MerchantRequest merchantRequest) {
        Merchant merchant = new Merchant();
        merchant.setMerchantName(merchantRequest.getMerchantName());
        merchant.setUpiId(merchantRequest.getUpiId());
        merchant.setBankAccountNo(merchantRequest.getBankAccountNo());
        merchant.setIfscCode(merchantRequest.getIfscCode());
        merchant.setKycStatus(merchantRequest.getKycStatus());

        Merchant savedMerchant = merchantService.registerMerchant(merchant);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Merchant registered successfully", savedMerchant));
    }

    /**
     * Get merchant by ID
     */
    @GetMapping("/{merchantId}")
    public ResponseEntity<ApiResponse<Merchant>> getMerchantById(@PathVariable String merchantId) {
        Merchant merchant = merchantService.getMerchantById(merchantId);
        return ResponseEntity.ok(ApiResponse.success("Merchant retrieved successfully", merchant));
    }

    /**
     * Get merchant by UPI ID
     */
    @GetMapping("/upi/{upiId}")
    public ResponseEntity<ApiResponse<Merchant>> getMerchantByUpiId(@PathVariable String upiId) {
        Merchant merchant = merchantService.getMerchantByUpiId(upiId);
        return ResponseEntity.ok(ApiResponse.success("Merchant retrieved successfully", merchant));
    }

    /**
     * Update merchant KYC status
     */
    @PutMapping("/{merchantId}/kyc-status")
    public ResponseEntity<ApiResponse<Merchant>> updateKycStatus(
            @PathVariable String merchantId,
            @RequestParam String kycStatus) {
        Merchant merchant = merchantService.updateKycStatus(merchantId, kycStatus);
        return ResponseEntity.ok(ApiResponse.success("KYC status updated successfully", merchant));
    }

    /**
     * Update merchant information
     */
    @PutMapping("/{merchantId}")
    public ResponseEntity<ApiResponse<Merchant>> updateMerchant(
            @PathVariable String merchantId,
            @Valid @RequestBody MerchantRequest merchantRequest) {
        Merchant updatedMerchant = new Merchant();
        updatedMerchant.setMerchantName(merchantRequest.getMerchantName());
        updatedMerchant.setUpiId(merchantRequest.getUpiId());
        updatedMerchant.setBankAccountNo(merchantRequest.getBankAccountNo());
        updatedMerchant.setIfscCode(merchantRequest.getIfscCode());
        updatedMerchant.setKycStatus(merchantRequest.getKycStatus());

        Merchant merchant = merchantService.updateMerchant(merchantId, updatedMerchant);
        return ResponseEntity.ok(ApiResponse.success("Merchant updated successfully", merchant));
    }

    /**
     * Get all merchants
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<Merchant>>> getAllMerchants() {
        List<Merchant> merchants = merchantService.getAllMerchants();
        return ResponseEntity.ok(ApiResponse.success("Merchants retrieved successfully", merchants));
    }
}

