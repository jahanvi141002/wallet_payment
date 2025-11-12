package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.DuplicateResourceException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.Merchant;
import com.aigreentick.walletpayment.repository.MerchantRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class MerchantService {

    @Autowired
    private MerchantRepository merchantRepository;

    /**
     * Register a new merchant
     */
    @Transactional
    public Merchant registerMerchant(Merchant merchant) {
        // Check if UPI ID already exists
        if (merchant.getUpiId() != null && !merchant.getUpiId().isEmpty()) {
            if (merchantRepository.existsByUpiId(merchant.getUpiId())) {
                throw new DuplicateResourceException("Merchant with UPI ID " + merchant.getUpiId() + " already exists");
            }
        }

        // Set default KYC status if not provided
        if (merchant.getKycStatus() == null || merchant.getKycStatus().isEmpty()) {
            merchant.setKycStatus("PENDING");
        }

        return merchantRepository.save(merchant);
    }

    /**
     * Get merchant by ID
     */
    public Merchant getMerchantById(String merchantId) {
        return merchantRepository.findById(merchantId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with id: " + merchantId));
    }

    /**
     * Get merchant by UPI ID
     */
    public Merchant getMerchantByUpiId(String upiId) {
        return merchantRepository.findByUpiId(upiId)
                .orElseThrow(() -> new ResourceNotFoundException("Merchant not found with UPI ID: " + upiId));
    }

    /**
     * Update merchant KYC status
     */
    @Transactional
    public Merchant updateKycStatus(String merchantId, String kycStatus) {
        Merchant merchant = getMerchantById(merchantId);
        merchant.setKycStatus(kycStatus);
        return merchantRepository.save(merchant);
    }

    /**
     * Update merchant information
     */
    @Transactional
    public Merchant updateMerchant(String merchantId, Merchant updatedMerchant) {
        Merchant merchant = getMerchantById(merchantId);

        if (updatedMerchant.getMerchantName() != null) {
            merchant.setMerchantName(updatedMerchant.getMerchantName());
        }
        if (updatedMerchant.getUpiId() != null && !updatedMerchant.getUpiId().equals(merchant.getUpiId())) {
            if (merchantRepository.existsByUpiId(updatedMerchant.getUpiId())) {
                throw new DuplicateResourceException("UPI ID already exists");
            }
            merchant.setUpiId(updatedMerchant.getUpiId());
        }
        if (updatedMerchant.getBankAccountNo() != null) {
            merchant.setBankAccountNo(updatedMerchant.getBankAccountNo());
        }
        if (updatedMerchant.getIfscCode() != null) {
            merchant.setIfscCode(updatedMerchant.getIfscCode());
        }
        if (updatedMerchant.getKycStatus() != null) {
            merchant.setKycStatus(updatedMerchant.getKycStatus());
        }

        return merchantRepository.save(merchant);
    }

    /**
     * Get all merchants
     */
    public List<Merchant> getAllMerchants() {
        return merchantRepository.findAll();
    }

    /**
     * Check if merchant exists
     */
    public boolean merchantExists(String merchantId) {
        return merchantRepository.existsById(merchantId);
    }
}

