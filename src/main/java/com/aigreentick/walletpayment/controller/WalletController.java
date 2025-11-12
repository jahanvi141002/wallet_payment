package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.model.Wallet;
import com.aigreentick.walletpayment.service.WalletService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

@RestController
@RequestMapping("/api/wallets")
public class WalletController {

    @Autowired
    private WalletService walletService;

    /**
     * Get wallet by user ID
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<Wallet>> getWalletByUserId(@PathVariable String userId) {
        Wallet wallet = walletService.getWalletByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Wallet retrieved successfully", wallet));
    }

    /**
     * Get wallet by wallet ID
     */
    @GetMapping("/{walletId}")
    public ResponseEntity<ApiResponse<Wallet>> getWalletById(@PathVariable String walletId) {
        Wallet wallet = walletService.getWalletById(walletId);
        return ResponseEntity.ok(ApiResponse.success("Wallet retrieved successfully", wallet));
    }

    /**
     * Get wallet balance
     */
    @GetMapping("/{walletId}/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalance(@PathVariable String walletId) {
        Wallet wallet = walletService.getWalletById(walletId);
        return ResponseEntity.ok(ApiResponse.success("Balance retrieved successfully", wallet.getBalance()));
    }

    /**
     * Get wallet balance by user ID
     */
    @GetMapping("/user/{userId}/balance")
    public ResponseEntity<ApiResponse<BigDecimal>> getBalanceByUserId(@PathVariable String userId) {
        BigDecimal balance = walletService.getBalance(userId);
        return ResponseEntity.ok(ApiResponse.success("Balance retrieved successfully", balance));
    }

    /**
     * Update wallet status
     */
    @PutMapping("/{walletId}/status")
    public ResponseEntity<ApiResponse<Wallet>> updateWalletStatus(
            @PathVariable String walletId,
            @RequestParam String status) {
        Wallet wallet = walletService.updateWalletStatus(walletId, status);
        return ResponseEntity.ok(ApiResponse.success("Wallet status updated successfully", wallet));
    }

    /**
     * Update wallet type
     */
    @PutMapping("/{walletId}/type")
    public ResponseEntity<ApiResponse<Wallet>> updateWalletType(
            @PathVariable String walletId,
            @RequestParam String walletType) {
        Wallet wallet = walletService.updateWalletType(walletId, walletType);
        return ResponseEntity.ok(ApiResponse.success("Wallet type updated successfully", wallet));
    }

    /**
     * Check if wallet is active
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<ApiResponse<Boolean>> isWalletActive(@PathVariable String userId) {
        boolean isActive = walletService.isWalletActive(userId);
        return ResponseEntity.ok(ApiResponse.success("Wallet status retrieved successfully", isActive));
    }
}

