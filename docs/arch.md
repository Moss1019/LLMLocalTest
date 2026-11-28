# Architecture: Groundwork - Receipt CRUD Interface

## Component Design

### Service Layer
- **ReceiptService**: Main business logic for receipt management
  - Methods: `createReceipt`, `getReceipt`, `getAllReceipts`, `deleteReceipt`
  - Transaction management with `@Transactional` for create/delete operations
  - Validation logic
  - Coordinates with repository

- **ReceiptLineService**: Business logic for receipt line management
  - Methods: `addReceiptLine`, `getReceiptLines`, `deleteReceiptLine`
  - Transaction management with `@Transactional` for add/delete operations
  - Validates receipt exists before adding line
  - Coordinates with repository

### Repository Layer
- **ReceiptRepository**: Extends base `Repository` class
  - Methods: `insertReceipt`, `findReceiptById`, `findAllReceipts`, `deleteReceiptById`
  - Uses jOOQ for database operations
  - Transactional context provided by service layer

- **ReceiptLineRepository**: Extends base `Repository` class
  - Methods: `findReceiptLinesByReceiptId`, `insertReceiptLine`, `deleteReceiptLineById`
  - Uses jOOQ for database operations
  - Transactional context provided by service layer

### Resource Layer

#### ReceiptResource
- POST `/receipts` - Create empty receipt
- GET `/receipts/{id}` - Read receipt (header only)
- GET `/receipts` - Read all receipts (header only)
- DELETE `/receipts/{id}` - Delete receipt

#### ReceiptLineResource
- POST `/receipt-lines` - Add receipt line (body includes receiptId)
- GET `/receipts/{id}/lines` - Read receipt lines
- DELETE `/receipt-lines/{id}` - Delete receipt line

- All resources map OpResult to RestResult for HTTP responses

### Model Layer
- **Receipt**: Record with id, date, amount (no lines)
- **ReceiptLine**: Record with id, receiptId, title, amount

## Data Model

### Database Tables (Existing)
- **Receipts**: `Id` (VARCHAR(36), PK), `Date` (TIMESTAMPTZ), `Amount` (NUMERIC)
- **ReceiptLines**: `Id` (VARCHAR(36), PK), `ReceiptId` (VARCHAR(36), FK), `Title` (CLOB), `Amount` (NUMERIC)

### Java Models
```java
// Receipt model (immutable)
record Receipt(String id, OffsetDateTime date, BigDecimal amount) {}

// ReceiptLine model (immutable)
record ReceiptLine(String id, String receiptId, String title, BigDecimal amount) {}
```

## API Contracts

### Create Empty Receipt
- Request: POST `/receipts` (no body)
- Response: `RestResult<Receipt>` with full receipt object including generated ID

### Add Receipt Line
- Request: POST `/receipt-lines` with body `{ receiptId, title, amount }`
- Response: `RestResult<ReceiptLine>` with full line object including generated ID

### Read Receipt
- Request: GET `/receipts/{id}`
- Response: `RestResult<Receipt>` with data on success

### Read All Receipts
- Request: GET `/receipts`
- Response: `RestResult<List<Receipt>>` with all receipts

### Read Receipt Lines
- Request: GET `/receipts/{id}/lines`
- Response: `RestResult<List<ReceiptLine>>` with all lines for receipt

### Delete Receipt
- Request: DELETE `/receipts/{id}`
- Response: `RestResult<Void>` on success

### Delete Receipt Line
- Request: DELETE `/receipt-lines/{id}`
- Response: `RestResult<Void>` on success

## Key Decisions

### 1. Separate Receipt and ReceiptLine Models
**Decision**: No nesting, separate records with String UUID fields.
**Rationale**: User story specifies "objects should be separated, no nesting" and "lines shouldn't be retrieved along with the receipt".

### 2. Two-Step Creation Process
**Decision**: Create empty receipt first, then add lines.
**Rationale**: Matches user story "An empty receipt is created with the current date and total of 0. The user can then add receipt lines one by one."

### 3. Separate Line Retrieval
**Decision**: Lines fetched separately by receiptId, not included with receipt.
**Rationale**: User story specifies "Only when a receipt is selected, are the lines retrieved."

### 4. REST Returns Full Objects
**Decision**: All POST methods return full object (not just ID).
**Rationale**: REST convention to return created/updated resource, avoids extra GET call.

### 5. Separate Resources
**Decision**: ReceiptResource and ReceiptLineResource for separate endpoints.
**Rationale**: Clear separation of concerns, matches REST principles.

### 6. OpResult to RestResult Conversion
**Decision**: Service returns `OpResult<T>`, resource converts to `RestResult<T>`.
**Rationale**: Separates business concerns (OpResult) from HTTP concerns (RestResult).

### 7. Transaction Management
**Decision**: Service layer manages transactions via Quarkus `@Transactional`.
**Rationale**: Ensures consistency for multi-table operations (receipt + lines).

### 8. Foreign Key Cascading
**Decision**: Use database CASCADE for delete, not application logic.
**Rationale**: More reliable, handles edge cases, defined in existing schema.

### Alternatives Rejected
- **Nested models**: Rejected - user wants separated objects
- **Lines retrieved with receipt**: Rejected - user wants separate retrieval
- **Direct resource-to-repository**: Rejected - service layer needed for validation/transactions
- **UUID type in models**: Rejected - String is simpler for JSON serialization