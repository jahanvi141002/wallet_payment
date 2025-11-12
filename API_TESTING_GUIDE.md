# Wallet Payment API - Testing Guide

## Complete Flow Testing

### Prerequisites
1. MongoDB should be running on `localhost:27017`
2. Database name: `walletdb`
3. Application runs on port `8080`

### API Base URL
```
http://localhost:8080/api
```

---

## 1. User Registration & Wallet Creation Flow

### Step 1: Register a User
```bash
POST /api/users
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john.doe@example.com",
  "mobileNumber": "9876543210",
  "kycStatus": "PENDING"
}
```

**Response:** User object with auto-created wallet

### Step 2: Get User Wallet
```bash
GET /api/wallets/user/{userId}
```

### Step 3: Check Wallet Balance
```bash
GET /api/wallets/user/{userId}/balance
```

---

## 2. Add Money to Wallet (Credit Transaction)

### Step 1: Add Funding Source (Optional)
```bash
POST /api/funding-sources/user/{userId}
Content-Type: application/json

{
  "sourceType": "UPI",
  "providerName": "Google Pay",
  "maskedAccount": "john@paytm",
  "status": "ACTIVE"
}
```

### Step 2: Credit Money to Wallet
```bash
POST /api/transactions/credit
Content-Type: application/json

{
  "walletId": "{walletId}",
  "amount": 1000.00,
  "paymentType": "UPI",
  "referenceId": "REF123456",
  "narration": "Adding money to wallet",
  "sourceId": "{fundingSourceId}" // Optional
}
```

**Note:** Tax/GST (18%) is automatically calculated and stored in the transaction.

---

## 3. Payment to Merchant (Debit Transaction)

### Step 1: Register a Merchant
```bash
POST /api/merchants
Content-Type: application/json

{
  "merchantName": "ABC Store",
  "upiId": "abcstore@paytm",
  "bankAccountNo": "1234567890",
  "ifscCode": "BANK0001234",
  "kycStatus": "VERIFIED"
}
```

### Step 2: Make Payment to Merchant
```bash
POST /api/transactions/debit
Content-Type: application/json

{
  "walletId": "{walletId}",
  "merchantId": "{merchantId}",
  "amount": 500.00,
  "paymentType": "DEBIT",
  "referenceId": "PAY789012",
  "narration": "Payment for groceries"
}
```

**Note:** 
- Balance is checked before processing
- Tax/GST is calculated automatically
- Wallet balance is debited

---

## 4. Peer-to-Peer Transfer

```bash
POST /api/transactions/transfer
Content-Type: application/json

{
  "walletId": "{fromWalletId}",
  "toWalletId": "{toWalletId}",
  "amount": 200.00,
  "paymentType": "UPI",
  "narration": "Transfer to friend"
}
```

**Note:** Creates two transactions (debit for sender, credit for receiver)

---

## 5. Refund Transaction

```bash
POST /api/transactions/refund/{transactionId}?narration=Refund for cancelled order
```

**Note:** Refunds the original transaction amount back to wallet

---

## 6. Merchant Settlement

### Step 1: Create Settlement
```bash
POST /api/settlements/merchant/{merchantId}?settlementDate=2025-01-15
```

**Response:** Settlement with:
- Total amount
- Transaction count
- Tax/GST calculations
- Net settlement amount

### Step 2: Process Settlement
```bash
PUT /api/settlements/{settlementId}/process
```

### Step 3: Get Settlements
```bash
GET /api/settlements/merchant/{merchantId}
GET /api/settlements/merchant/{merchantId}/pending
```

---

## 7. Security Logging

### Log Login
```bash
POST /api/security-logs/login?userId={userId}&deviceId=DEV123&ipAddress=192.168.1.1&success=true
```

### Log PIN Verification
```bash
POST /api/security-logs/pin-verify?userId={userId}&deviceId=DEV123&ipAddress=192.168.1.1&success=true
```

### Get Security Logs
```bash
GET /api/security-logs/user/{userId}
GET /api/security-logs/user/{userId}/failed
```

---

## Complete End-to-End Test Flow

### Test Scenario: Complete Payment Flow

1. **Register User 1**
   ```bash
   POST /api/users
   { "fullName": "Alice", "email": "alice@example.com", "mobileNumber": "9876543210" }
   ```
   - Save `userId1` and `walletId1`

2. **Register User 2**
   ```bash
   POST /api/users
   { "fullName": "Bob", "email": "bob@example.com", "mobileNumber": "9876543211" }
   ```
   - Save `userId2` and `walletId2`

3. **Register Merchant**
   ```bash
   POST /api/merchants
   { "merchantName": "Shop XYZ", "upiId": "shopxyz@paytm" }
   ```
   - Save `merchantId`

4. **Add Money to User 1 Wallet**
   ```bash
   POST /api/transactions/credit
   { "walletId": "{walletId1}", "amount": 1000, "paymentType": "UPI" }
   ```

5. **Check Balance**
   ```bash
   GET /api/wallets/user/{userId1}/balance
   ```
   - Should return: 1000.00

6. **Make Payment to Merchant**
   ```bash
   POST /api/transactions/debit
   { "walletId": "{walletId1}", "merchantId": "{merchantId}", "amount": 500, "paymentType": "DEBIT" }
   ```

7. **Check Balance Again**
   ```bash
   GET /api/wallets/user/{userId1}/balance
   ```
   - Should return: 500.00

8. **Transfer to User 2**
   ```bash
   POST /api/transactions/transfer
   { "walletId": "{walletId1}", "toWalletId": "{walletId2}", "amount": 200, "paymentType": "UPI" }
   ```

9. **Check Both Balances**
   ```bash
   GET /api/wallets/user/{userId1}/balance  # Should be 300.00
   GET /api/wallets/user/{userId2}/balance  # Should be 200.00
   ```

10. **Get Transaction History**
    ```bash
    GET /api/transactions/wallet/{walletId1}
    ```

11. **Create Settlement for Merchant**
    ```bash
    POST /api/settlements/merchant/{merchantId}?settlementDate=2025-01-15
    ```

---

## Error Handling Examples

### Insufficient Balance
```bash
POST /api/transactions/debit
{ "walletId": "{walletId}", "merchantId": "{merchantId}", "amount": 10000, "paymentType": "DEBIT" }
```
**Response:** 400 Bad Request - "Insufficient balance..."

### Duplicate User
```bash
POST /api/users
{ "email": "existing@example.com", ... }
```
**Response:** 409 Conflict - "User with email already exists"

### Resource Not Found
```bash
GET /api/users/invalid-id
```
**Response:** 404 Not Found - "User not found with id: invalid-id"

---

## Payment Types Supported
- **DEBIT** - Debit card payment
- **CREDIT** - Credit card payment  
- **UPI** - UPI payment

## Transaction Types
- **CREDIT** - Add money to wallet
- **DEBIT** - Payment to merchant
- **REFUND** - Refund transaction
- **TRANSFER** - Peer-to-peer transfer

## Tax/GST Calculation
- Default GST Rate: 18%
- Automatically calculated on all transactions
- Stored in transaction record:
  - `taxableAmount` - Amount before tax
  - `gstAmount` - GST amount
  - `taxAmount` - Total tax
  - `gstRate` - GST rate percentage

---

## Testing Tools

### Using cURL
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{"fullName":"John Doe","email":"john@example.com","mobileNumber":"9876543210"}'
```

### Using Postman
1. Import the endpoints
2. Set base URL: `http://localhost:8080/api`
3. Use JSON body for POST/PUT requests

### Using REST Client (VS Code Extension)
Create `test.http` file:
```http
POST http://localhost:8080/api/users
Content-Type: application/json

{
  "fullName": "John Doe",
  "email": "john@example.com",
  "mobileNumber": "9876543210"
}
```

