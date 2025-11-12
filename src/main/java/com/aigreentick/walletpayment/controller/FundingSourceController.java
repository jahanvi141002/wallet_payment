package com.aigreentick.walletpayment.controller;

import com.aigreentick.walletpayment.dto.ApiResponse;
import com.aigreentick.walletpayment.dto.FundingSourceRequest;
import com.aigreentick.walletpayment.model.FundingSource;
import com.aigreentick.walletpayment.service.FundingSourceService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/funding-sources")
public class FundingSourceController {

    @Autowired
    private FundingSourceService fundingSourceService;

    /**
     * Add a funding source for a user
     */
    @PostMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<FundingSource>> addFundingSource(
            @PathVariable String userId,
            @Valid @RequestBody FundingSourceRequest request) {
        FundingSource fundingSource = new FundingSource();
        fundingSource.setSourceType(request.getSourceType());
        fundingSource.setProviderName(request.getProviderName());
        fundingSource.setMaskedAccount(request.getMaskedAccount());
        fundingSource.setStatus(request.getStatus());

        FundingSource savedFundingSource = fundingSourceService.addFundingSource(userId, fundingSource);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Funding source added successfully", savedFundingSource));
    }

    /**
     * Get funding source by ID
     */
    @GetMapping("/{sourceId}")
    public ResponseEntity<ApiResponse<FundingSource>> getFundingSourceById(@PathVariable String sourceId) {
        FundingSource fundingSource = fundingSourceService.getFundingSourceById(sourceId);
        return ResponseEntity.ok(ApiResponse.success("Funding source retrieved successfully", fundingSource));
    }

    /**
     * Get all funding sources for a user
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<ApiResponse<List<FundingSource>>> getFundingSourcesByUserId(
            @PathVariable String userId) {
        List<FundingSource> fundingSources = fundingSourceService.getFundingSourcesByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Funding sources retrieved successfully", fundingSources));
    }

    /**
     * Get active funding sources for a user
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<ApiResponse<List<FundingSource>>> getActiveFundingSourcesByUserId(
            @PathVariable String userId) {
        List<FundingSource> fundingSources = fundingSourceService.getActiveFundingSourcesByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success("Active funding sources retrieved successfully", fundingSources));
    }

    /**
     * Update funding source status
     */
    @PutMapping("/{sourceId}/status")
    public ResponseEntity<ApiResponse<FundingSource>> updateFundingSourceStatus(
            @PathVariable String sourceId,
            @RequestParam String status) {
        FundingSource fundingSource = fundingSourceService.updateFundingSourceStatus(sourceId, status);
        return ResponseEntity.ok(ApiResponse.success("Funding source status updated successfully", fundingSource));
    }

    /**
     * Update funding source information
     */
    @PutMapping("/{sourceId}")
    public ResponseEntity<ApiResponse<FundingSource>> updateFundingSource(
            @PathVariable String sourceId,
            @Valid @RequestBody FundingSourceRequest request) {
        FundingSource updatedFundingSource = new FundingSource();
        updatedFundingSource.setSourceType(request.getSourceType());
        updatedFundingSource.setProviderName(request.getProviderName());
        updatedFundingSource.setMaskedAccount(request.getMaskedAccount());
        updatedFundingSource.setStatus(request.getStatus());

        FundingSource fundingSource = fundingSourceService.updateFundingSource(sourceId, updatedFundingSource);
        return ResponseEntity.ok(ApiResponse.success("Funding source updated successfully", fundingSource));
    }

    /**
     * Delete funding source
     */
    @DeleteMapping("/{sourceId}")
    public ResponseEntity<ApiResponse<Void>> deleteFundingSource(@PathVariable String sourceId) {
        fundingSourceService.deleteFundingSource(sourceId);
        return ResponseEntity.ok(ApiResponse.success("Funding source deleted successfully", null));
    }
}

