package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.dto.TransactionRequest;
import com.aigreentick.walletpayment.model.Transaction;
import com.aigreentick.walletpayment.service.TransactionService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    @Autowired
    private TransactionService transactionService;

    /**
     * Credit transaction (add money to wallet)
     */
    @PostMapping("/credit")
    public ResponseEntity<ApiResponse<Transaction>> creditTransaction(
            @Valid @RequestBody TransactionRequest request) {
        Transaction transaction = transactionService.creditTransaction(
                request.getWalletId(),
                request.getAmount(),
                request.getPaymentType(),
                request.getReferenceId(),
                request.getNarration(),
                request.getSourceId()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Amount credited successfully", transaction));
    }

    /**
     * Debit transaction (payment to merchant)
     */
    @PostMapping("/debit")
    public ResponseEntity<ApiResponse<Transaction>> debitTransaction(
            @Valid @RequestBody TransactionRequest request) {
        if (request.getMerchantId() == null || request.getMerchantId().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Merchant ID is required for debit transaction"));
        }

        Transaction transaction = transactionService.debitTransaction(
                request.getWalletId(),
                request.getMerchantId(),
                request.getAmount(),
                request.getPaymentType(),
                request.getReferenceId(),
                request.getNarration()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Payment processed successfully", transaction));
    }

    /**
     * Refund transaction
     */
    @PostMapping("/refund/{transactionId}")
    public ResponseEntity<ApiResponse<Transaction>> refundTransaction(
            @PathVariable String transactionId,
            @RequestParam(required = false) String narration) {
        Transaction transaction = transactionService.refundTransaction(transactionId, narration);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Refund processed successfully", transaction));
    }

    /**
     * Transfer transaction (peer-to-peer)
     */
    @PostMapping("/transfer")
    public ResponseEntity<ApiResponse<Transaction>> transferTransaction(
            @Valid @RequestBody TransactionRequest request) {
        if (request.getToWalletId() == null || request.getToWalletId().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("Destination wallet ID is required for transfer"));
        }

        Transaction transaction = transactionService.transferTransaction(
                request.getWalletId(),
                request.getToWalletId(),
                request.getAmount(),
                request.getPaymentType(),
                request.getNarration()
        );
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Transfer completed successfully", transaction));
    }

    /**
     * Get transaction by ID
     */
    @GetMapping("/{transactionId}")
    public ResponseEntity<ApiResponse<Transaction>> getTransactionById(@PathVariable String transactionId) {
        Transaction transaction = transactionService.getTransactionById(transactionId);
        return ResponseEntity.ok(ApiResponse.success("Transaction retrieved successfully", transaction));
    }

    /**
     * Get all transactions for a wallet
     */
    @GetMapping("/wallet/{walletId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByWalletId(
            @PathVariable String walletId) {
        List<Transaction> transactions = transactionService.getTransactionsByWalletId(walletId);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    /**
     * Get all transactions for a merchant
     */
    @GetMapping("/merchant/{merchantId}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByMerchantId(
            @PathVariable String merchantId) {
        List<Transaction> transactions = transactionService.getTransactionsByMerchantId(merchantId);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    /**
     * Get transactions by wallet and status
     */
    @GetMapping("/wallet/{walletId}/status/{status}")
    public ResponseEntity<ApiResponse<List<Transaction>>> getTransactionsByWalletIdAndStatus(
            @PathVariable String walletId,
            @PathVariable String status) {
        List<Transaction> transactions = transactionService.getTransactionsByWalletIdAndStatus(walletId, status);
        return ResponseEntity.ok(ApiResponse.success("Transactions retrieved successfully", transactions));
    }

    /**
     * Update transaction status
     */
    @PutMapping("/{transactionId}/status")
    public ResponseEntity<ApiResponse<Transaction>> updateTransactionStatus(
            @PathVariable String transactionId,
            @RequestParam String status) {
        Transaction transaction = transactionService.updateTransactionStatus(transactionId, status);
        return ResponseEntity.ok(ApiResponse.success("Transaction status updated successfully", transaction));
    }
}

