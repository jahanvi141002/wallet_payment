package com.aigreentick.walletpayment.service;

import com.aigreentick.walletpayment.exception.DuplicateResourceException;
import com.aigreentick.walletpayment.exception.ResourceNotFoundException;
import com.aigreentick.walletpayment.model.User;
import com.aigreentick.walletpayment.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WalletService walletService;

    /**
     * Register a new user
     */
    @Transactional
    public User registerUser(User user) {
        // Check if email already exists
        if (userRepository.existsByEmail(user.getEmail())) {
            throw new DuplicateResourceException("User with email " + user.getEmail() + " already exists");
        }

        // Check if mobile number already exists
        if (userRepository.existsByMobileNumber(user.getMobileNumber())) {
            throw new DuplicateResourceException("User with mobile number " + user.getMobileNumber() + " already exists");
        }

        // Set default KYC status if not provided
        if (user.getKycStatus() == null || user.getKycStatus().isEmpty()) {
            user.setKycStatus("PENDING");
        }

        // Save user
        User savedUser = userRepository.save(user);

        // Create wallet for the user
        walletService.createWallet(savedUser);

        // Refresh user to get the updated walletId
        return userRepository.findById(savedUser.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + savedUser.getUserId()));
    }

    /**
     * Get user by ID
     */
    public User getUserById(String userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
    }

    /**
     * Get user by email
     */
    public User getUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + email));
    }

    /**
     * Get user by mobile number
     */
    public User getUserByMobileNumber(String mobileNumber) {
        return userRepository.findByMobileNumber(mobileNumber)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with mobile number: " + mobileNumber));
    }

    /**
     * Update user KYC status
     */
    @Transactional
    public User updateKycStatus(String userId, String kycStatus) {
        User user = getUserById(userId);
        user.setKycStatus(kycStatus);
        return userRepository.save(user);
    }

    /**
     * Update user information
     */
    @Transactional
    public User updateUser(String userId, User updatedUser) {
        User user = getUserById(userId);

        // Update fields if provided
        if (updatedUser.getFullName() != null) {
            user.setFullName(updatedUser.getFullName());
        }
        if (updatedUser.getEmail() != null && !updatedUser.getEmail().equals(user.getEmail())) {
            if (userRepository.existsByEmail(updatedUser.getEmail())) {
                throw new DuplicateResourceException("Email already exists");
            }
            user.setEmail(updatedUser.getEmail());
        }
        if (updatedUser.getMobileNumber() != null && !updatedUser.getMobileNumber().equals(user.getMobileNumber())) {
            if (userRepository.existsByMobileNumber(updatedUser.getMobileNumber())) {
                throw new DuplicateResourceException("Mobile number already exists");
            }
            user.setMobileNumber(updatedUser.getMobileNumber());
        }
        if (updatedUser.getKycStatus() != null) {
            user.setKycStatus(updatedUser.getKycStatus());
        }

        return userRepository.save(user);
    }

    /**
     * Get all users
     */
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Check if user exists
     */
    public boolean userExists(String userId) {
        return userRepository.existsById(userId);
    }
}

