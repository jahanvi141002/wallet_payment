package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.FundingSource;
import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.repository.FundingSourceRepository;
import com.aigreentick.walletpayment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class FundingSourceService {

    @Autowired
    private FundingSourceRepository fundingSourceRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * Add a funding source for a user
     */
    @Transactional
    public FundingSource addFundingSource(String userId, FundingSource fundingSource) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        fundingSource.setUser(user);
        
        // Set default status if not provided
        if (fundingSource.getStatus() == null || fundingSource.getStatus().isEmpty()) {
            fundingSource.setStatus("ACTIVE");
        }

        return fundingSourceRepository.save(fundingSource);
    }

    /**
     * Get funding source by ID
     */
    public FundingSource getFundingSourceById(String sourceId) {
        return fundingSourceRepository.findById(sourceId)
                .orElseThrow(() -> new ResourceNotFoundException("Funding source not found with id: " + sourceId));
    }

    /**
     * Get all funding sources for a user
     */
    public List<FundingSource> getFundingSourcesByUserId(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return fundingSourceRepository.findByUser(user);
    }

    /**
     * Get active funding sources for a user
     */
    public List<FundingSource> getActiveFundingSourcesByUserId(String userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        return fundingSourceRepository.findByUserAndStatus(user, "ACTIVE");
    }

    /**
     * Update funding source status
     */
    @Transactional
    public FundingSource updateFundingSourceStatus(String sourceId, String status) {
        FundingSource fundingSource = getFundingSourceById(sourceId);
        fundingSource.setStatus(status);
        return fundingSourceRepository.save(fundingSource);
    }

    /**
     * Update funding source information
     */
    @Transactional
    public FundingSource updateFundingSource(String sourceId, FundingSource updatedFundingSource) {
        FundingSource fundingSource = getFundingSourceById(sourceId);

        if (updatedFundingSource.getSourceType() != null) {
            fundingSource.setSourceType(updatedFundingSource.getSourceType());
        }
        if (updatedFundingSource.getProviderName() != null) {
            fundingSource.setProviderName(updatedFundingSource.getProviderName());
        }
        if (updatedFundingSource.getMaskedAccount() != null) {
            fundingSource.setMaskedAccount(updatedFundingSource.getMaskedAccount());
        }
        if (updatedFundingSource.getStatus() != null) {
            fundingSource.setStatus(updatedFundingSource.getStatus());
        }

        return fundingSourceRepository.save(fundingSource);
    }

    /**
     * Delete funding source
     */
    @Transactional
    public void deleteFundingSource(String sourceId) {
        FundingSource fundingSource = getFundingSourceById(sourceId);
        fundingSourceRepository.delete(fundingSource);
    }
}

