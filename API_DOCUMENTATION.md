# API Documentation and Integration Guide

## Overview

The Cezi Exchange Banking API provides secure, RESTful endpoints for banking operations, account management, and financial transactions. Built with enterprise-grade security and compliance standards, our API supports both individual and institutional banking clients.

**Base URL**: `https://api.cezibank.com/v1`  
**Authentication**: OAuth 2.0 with JWT tokens  
**Rate Limiting**: 1000 requests per minute per client  
**Data Format**: JSON with UTF-8 encoding  

## Authentication and Security

### OAuth 2.0 Flow

#### Authorization Code Flow (Recommended)
```
GET https://auth.cezibank.com/oauth/authorize?
    response_type=code&
    client_id={CLIENT_ID}&
    redirect_uri={REDIRECT_URI}&
    scope=accounts:read transactions:read&
    state={RANDOM_STATE}
```

#### Token Exchange
```
POST https://auth.cezibank.com/oauth/token
Content-Type: application/x-www-form-urlencoded

grant_type=authorization_code&
code={AUTHORIZATION_CODE}&
client_id={CLIENT_ID}&
client_secret={CLIENT_SECRET}&
redirect_uri={REDIRECT_URI}
```

#### Response
```json
{
  "access_token": "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...",
  "token_type": "Bearer",
  "expires_in": 3600,
  "refresh_token": "def50200...",
  "scope": "accounts:read transactions:read"
}
```

### API Key Authentication (For Server-to-Server)
```
Authorization: Bearer {ACCESS_TOKEN}
X-API-Key: {API_KEY}
X-Request-ID: {UNIQUE_REQUEST_ID}
Content-Type: application/json
```

### Security Headers
- **X-Request-ID**: Unique identifier for request tracing
- **X-API-Version**: API version (current: v1.0)
- **X-Client-Version**: Client application version
- **User-Agent**: Client application identifier

## Core API Endpoints

### Account Management

#### Get Account Information
```
GET /accounts/{accountId}
Authorization: Bearer {ACCESS_TOKEN}
```

**Response:**
```json
{
  "accountId": "acc_1234567890",
  "accountNumber": "****5678",
  "accountType": "CHECKING",
  "status": "ACTIVE",
  "balance": {
    "available": 25000.00,
    "current": 25250.00,
    "currency": "USD"
  },
  "accountHolder": {
    "name": "John Smith",
    "customerId": "cust_0987654321"
  },
  "openDate": "2024-01-15T00:00:00Z",
  "lastModified": "2024-10-08T14:30:00Z"
}
```

#### List Customer Accounts
```
GET /customers/{customerId}/accounts
Authorization: Bearer {ACCESS_TOKEN}
```

**Query Parameters:**
- `status`: Filter by account status (ACTIVE, INACTIVE, CLOSED)
- `type`: Filter by account type (CHECKING, SAVINGS, INVESTMENT)
- `limit`: Number of results (default: 20, max: 100)
- `offset`: Pagination offset (default: 0)

### Transaction Processing

#### Create Transaction
```
POST /transactions
Authorization: Bearer {ACCESS_TOKEN}
Content-Type: application/json
```

**Request Body:**
```json
{
  "fromAccountId": "acc_1234567890",
  "toAccountId": "acc_0987654321",
  "amount": {
    "value": 1000.00,
    "currency": "USD"
  },
  "transactionType": "TRANSFER",
  "description": "Invoice payment",
  "reference": "INV-2024-001",
  "idempotencyKey": "txn_20241008_001"
}
```

**Response:**
```json
{
  "transactionId": "txn_abcd1234efgh5678",
  "status": "PENDING",
  "fromAccountId": "acc_1234567890",
  "toAccountId": "acc_0987654321",
  "amount": {
    "value": 1000.00,
    "currency": "USD"
  },
  "transactionType": "TRANSFER",
  "description": "Invoice payment",
  "reference": "INV-2024-001",
  "createdAt": "2024-10-08T14:30:00Z",
  "estimatedCompletion": "2024-10-08T14:35:00Z"
}
```

#### Get Transaction Status
```
GET /transactions/{transactionId}
Authorization: Bearer {ACCESS_TOKEN}
```

#### List Account Transactions
```
GET /accounts/{accountId}/transactions
Authorization: Bearer {ACCESS_TOKEN}
```

**Query Parameters:**
- `startDate`: Start date (ISO 8601 format)
- `endDate`: End date (ISO 8601 format)
- `status`: Filter by status (PENDING, COMPLETED, FAILED, CANCELLED)
- `type`: Filter by transaction type
- `limit`: Number of results (default: 50, max: 200)
- `offset`: Pagination offset

### Payment Processing

#### Initiate Payment
```
POST /payments
Authorization: Bearer {ACCESS_TOKEN}
Content-Type: application/json
```

**Request Body:**
```json
{
  "paymentMethod": "ACH",
  "fromAccountId": "acc_1234567890",
  "payee": {
    "name": "Utility Company",
    "accountNumber": "9876543210",
    "routingNumber": "021000021",
    "address": {
      "street": "123 Main St",
      "city": "New York",
      "state": "NY",
      "zipCode": "10001"
    }
  },
  "amount": {
    "value": 150.00,
    "currency": "USD"
  },
  "scheduledDate": "2024-10-15",
  "description": "Monthly utility payment",
  "idempotencyKey": "pay_20241008_001"
}
```

#### Get Payment Status
```
GET /payments/{paymentId}
Authorization: Bearer {ACCESS_TOKEN}
```

### Customer Management

#### Get Customer Profile
```
GET /customers/{customerId}
Authorization: Bearer {ACCESS_TOKEN}
```

**Response:**
```json
{
  "customerId": "cust_0987654321",
  "personalInfo": {
    "firstName": "John",
    "lastName": "Smith",
    "dateOfBirth": "1985-06-15",
    "ssn": "***-**-4567",
    "phone": "+1-555-123-4567",
    "email": "john.smith@email.com"
  },
  "address": {
    "street": "456 Oak Ave",
    "city": "Chicago",
    "state": "IL",
    "zipCode": "60601",
    "country": "US"
  },
  "status": "ACTIVE",
  "kycStatus": "VERIFIED",
  "createdAt": "2024-01-10T00:00:00Z",
  "lastModified": "2024-09-15T10:30:00Z"
}
```

#### Update Customer Information
```
PATCH /customers/{customerId}
Authorization: Bearer {ACCESS_TOKEN}
Content-Type: application/json
```

## Webhooks

### Webhook Configuration
```
POST /webhooks
Authorization: Bearer {ACCESS_TOKEN}
Content-Type: application/json
```

**Request Body:**
```json
{
  "url": "https://your-app.com/webhooks/cezibank",
  "events": ["transaction.completed", "payment.failed", "account.updated"],
  "secret": "whsec_1234567890abcdef",
  "active": true
}
```

### Webhook Events

#### Transaction Completed
```json
{
  "id": "evt_1234567890",
  "type": "transaction.completed",
  "created": "2024-10-08T14:35:00Z",
  "data": {
    "transactionId": "txn_abcd1234efgh5678",
    "status": "COMPLETED",
    "completedAt": "2024-10-08T14:35:00Z",
    "fromAccountId": "acc_1234567890",
    "toAccountId": "acc_0987654321",
    "amount": {
      "value": 1000.00,
      "currency": "USD"
    }
  }
}
```

#### Payment Failed
```json
{
  "id": "evt_0987654321",
  "type": "payment.failed",
  "created": "2024-10-08T14:40:00Z",
  "data": {
    "paymentId": "pay_xyz789abc123",
    "status": "FAILED",
    "failureReason": "INSUFFICIENT_FUNDS",
    "fromAccountId": "acc_1234567890",
    "amount": {
      "value": 500.00,
      "currency": "USD"
    }
  }
}
```

### Webhook Verification
```javascript
const crypto = require('crypto');

function verifyWebhook(payload, signature, secret) {
  const hmac = crypto.createHmac('sha256', secret);
  hmac.update(payload);
  const computedSignature = 'sha256=' + hmac.digest('hex');
  
  return crypto.timingSafeEqual(
    Buffer.from(signature),
    Buffer.from(computedSignature)
  );
}
```

## Error Handling

### HTTP Status Codes
- **200 OK**: Successful request
- **201 Created**: Resource created successfully
- **400 Bad Request**: Invalid request parameters
- **401 Unauthorized**: Authentication required
- **403 Forbidden**: Insufficient permissions
- **404 Not Found**: Resource not found
- **429 Too Many Requests**: Rate limit exceeded
- **500 Internal Server Error**: Server error

### Error Response Format
```json
{
  "error": {
    "code": "INVALID_ACCOUNT",
    "message": "The specified account ID is invalid or not accessible",
    "details": "Account acc_invalid123 does not exist or you do not have permission to access it",
    "requestId": "req_1234567890abcdef",
    "timestamp": "2024-10-08T14:30:00Z"
  }
}
```

### Common Error Codes
- **AUTHENTICATION_FAILED**: Invalid or expired access token
- **INSUFFICIENT_PERMISSIONS**: User lacks required permissions
- **INVALID_ACCOUNT**: Account ID is invalid or inaccessible
- **INSUFFICIENT_FUNDS**: Account balance insufficient for transaction
- **RATE_LIMIT_EXCEEDED**: API rate limit exceeded
- **VALIDATION_ERROR**: Request validation failed
- **DUPLICATE_TRANSACTION**: Duplicate idempotency key detected

## Rate Limiting

### Rate Limit Headers
```
X-RateLimit-Limit: 1000
X-RateLimit-Remaining: 999
X-RateLimit-Reset: 1633363200
X-RateLimit-Window: 60
```

### Rate Limiting Strategy
- **Per Client**: 1000 requests per minute
- **Per Endpoint**: Specific limits for sensitive operations
- **Per User**: Additional limits based on user type
- **Burst Allowance**: Short-term burst capacity available

### Rate Limit Response
```json
{
  "error": {
    "code": "RATE_LIMIT_EXCEEDED",
    "message": "API rate limit exceeded",
    "details": "You have exceeded the rate limit of 1000 requests per minute",
    "retryAfter": 60,
    "requestId": "req_1234567890abcdef"
  }
}
```

## SDK and Libraries

### Official SDKs
- **JavaScript/Node.js**: `npm install @cezibank/api-client`
- **Python**: `pip install cezibank-api`
- **Java**: Maven/Gradle dependency available
- **C#/.NET**: NuGet package available
- **PHP**: Composer package available

### JavaScript Example
```javascript
const CeziBank = require('@cezibank/api-client');

const client = new CeziBank({
  clientId: 'your_client_id',
  clientSecret: 'your_client_secret',
  environment: 'production' // or 'sandbox'
});

// Get account information
const account = await client.accounts.get('acc_1234567890');
console.log('Account balance:', account.balance.available);

// Create transaction
const transaction = await client.transactions.create({
  fromAccountId: 'acc_1234567890',
  toAccountId: 'acc_0987654321',
  amount: { value: 100.00, currency: 'USD' },
  description: 'API test transaction'
});
```

### Python Example
```python
import cezibank

client = cezibank.Client(
    client_id='your_client_id',
    client_secret='your_client_secret',
    environment='production'
)

# Get account information
account = client.accounts.get('acc_1234567890')
print(f"Account balance: {account.balance.available}")

# Create transaction
transaction = client.transactions.create(
    from_account_id='acc_1234567890',
    to_account_id='acc_0987654321',
    amount={'value': 100.00, 'currency': 'USD'},
    description='API test transaction'
)
```

## Testing and Sandbox

### Sandbox Environment
- **Base URL**: `https://sandbox-api.cezibank.com/v1`
- **Authentication**: Same OAuth 2.0 flow with sandbox credentials
- **Test Data**: Pre-populated test accounts and customers
- **Rate Limits**: Relaxed limits for development and testing

### Test Account Numbers
- **Valid Account**: `acc_test_valid_001` (Balance: $10,000)
- **Insufficient Funds**: `acc_test_insufficient_002` (Balance: $1.00)
- **Closed Account**: `acc_test_closed_003` (Status: CLOSED)
- **Invalid Account**: `acc_test_invalid_004` (Does not exist)

### Test Card Numbers (for payment testing)
- **Successful Payment**: `4242424242424242`
- **Declined Payment**: `4000000000000002`
- **Insufficient Funds**: `4000000000009995`
- **Invalid Card**: `4000000000000069`

## Integration Checklist

### Before Going Live
- [ ] Complete sandbox testing with all intended use cases
- [ ] Implement proper error handling for all error codes
- [ ] Set up webhook endpoints and verify signature validation
- [ ] Implement proper authentication token management
- [ ] Configure rate limiting and retry logic
- [ ] Test transaction idempotency handling
- [ ] Review and implement security best practices
- [ ] Complete security assessment and penetration testing

### Security Best Practices
- [ ] Use HTTPS for all API communications
- [ ] Store API credentials securely (environment variables, key vaults)
- [ ] Implement proper session management for user tokens
- [ ] Validate all input data before sending to API
- [ ] Log API interactions for audit and debugging
- [ ] Implement proper error handling without exposing sensitive data
- [ ] Use webhook signature verification
- [ ] Implement proper timeout and retry mechanisms

## Support and Resources

### Developer Support
- **Documentation**: https://docs.cezibank.com
- **Developer Portal**: https://developer.cezibank.com
- **API Status**: https://status.cezibank.com
- **Community Forum**: https://community.cezibank.com

### Contact Information
- **Developer Support**: api-support@cezibank.com
- **Technical Issues**: +1-555-API-HELP (1-555-274-4357)
- **Partnership Inquiries**: partnerships@cezibank.com
- **Security Issues**: security@cezibank.com

### SLA and Support Hours
- **API Availability**: 99.9% uptime SLA
- **Support Hours**: 24/7 for critical issues, business hours for general support
- **Response Time**: <1 hour for critical issues, <4 hours for general issues
- **Planned Maintenance**: Announced 48 hours in advance

---

**Document Version**: 1.0  
**Last Updated**: 2025-10-08  
**API Version**: v1.0  
**Next Review**: 2025-11-08