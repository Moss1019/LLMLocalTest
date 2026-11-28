# Tasks: Groundwork - Receipt CRUD Interface

## Repository Layer

- [x] T1: Create ReceiptRepository with find methods
  - Layer: repository (extends Repository)
  - Behavior: Implement `findReceiptById`, `findAllReceipts` using jOOQ
  - Tests: find existing receipt, find non-existent receipt, find all receipts (empty and with data)

- [ ] T2: Create ReceiptRepository with insert method
  - Layer: repository (extends Repository)
  - Behavior: Implement `insertReceipt` using jOOQ
  - Tests: insert receipt, verify database state

- [ ] T3: Create ReceiptRepository with delete method
  - Layer: repository (extends Repository)
  - Behavior: Implement `deleteReceiptById` using jOOQ
  - Tests: delete existing receipt, verify lines deleted, delete non-existent receipt

- [ ] T4: Create ReceiptLineRepository with find methods
  - Layer: repository (extends Repository)
  - Behavior: Implement `findReceiptLinesByReceiptId` using jOOQ
  - Tests: find lines for existing receipt (empty and with lines), find lines for non-existent receipt

- [ ] T5: Create ReceiptLineRepository with insert method
  - Layer: repository (extends Repository)
  - Behavior: Implement `insertReceiptLine` using jOOQ
  - Tests: insert line with valid receiptId, insert line with invalid receiptId

- [ ] T6: Create ReceiptLineRepository with delete method
  - Layer: repository (extends Repository)
  - Behavior: Implement `deleteReceiptLineById` using jOOQ
  - Tests: delete existing line, delete non-existent line

## Service Layer

- [ ] T7: Create ReceiptService with validation
  - Layer: service
  - Behavior: Implement input validation (non-null, valid UUID, non-negative amount)
  - Tests: validate valid receipt, validate null fields, validate negative amount

- [ ] T8: Create ReceiptService.createReceipt
  - Layer: service (uses ReceiptRepository)
  - Behavior: Creates receipt with current date and 0 amount, returns Receipt
  - Tests: create valid receipt, verify database state

- [ ] T9: Create ReceiptService.getReceipt
  - Layer: service (uses ReceiptRepository)
  - Behavior: Fetches single receipt (header only), returns RestResult
  - Tests: get existing receipt, get non-existent receipt

- [ ] T10: Create ReceiptService.getAllReceipts
  - Layer: service (uses ReceiptRepository)
  - Behavior: Fetches all receipts (header only), returns RestResult
  - Tests: get all receipts (empty and with data)

- [ ] T11: Create ReceiptService.deleteReceipt
  - Layer: service (uses ReceiptRepository)
  - Behavior: Deletes receipt and associated lines
  - Tests: delete existing receipt, delete non-existent receipt

- [ ] T12: Create ReceiptLineService with validation
  - Layer: service
  - Behavior: Implement validation for receiptId existence, title non-empty, amount non-negative
  - Tests: validate valid line, validate non-existent receiptId, validate empty title, validate negative amount

- [ ] T13: Create ReceiptLineService.addReceiptLine
  - Layer: service (uses ReceiptLineRepository)
  - Behavior: Validates receipt exists, then inserts line, returns ReceiptLine
  - Tests: add valid line, add line with invalid receiptId, add line with invalid data

- [ ] T14: Create ReceiptLineService.getReceiptLines
  - Layer: service (uses ReceiptLineRepository)
  - Behavior: Fetches all lines for receipt by ID, returns RestResult
  - Tests: get lines for existing receipt (empty and with lines), get lines for non-existent receipt

- [ ] T15: Create ReceiptLineService.deleteReceiptLine
  - Layer: service (uses ReceiptLineRepository)
  - Behavior: Deletes single line by ID
  - Tests: delete existing line, delete non-existent line

## Resource Layer

- [ ] T16: Create ReceiptResource endpoints
  - Layer: resource (uses ReceiptService)
  - Behavior: Implement POST, GET, DELETE endpoints for receipts
  - Tests: test each endpoint with valid/invalid data

- [ ] T17: Create ReceiptLineResource endpoints
  - Layer: resource (uses ReceiptLineService)
  - Behavior: Implement POST, GET, DELETE endpoints for receipt lines
  - Tests: test each endpoint with valid/invalid data

## Integration Tests

- [ ] T18: Create integration tests for ReceiptResource
  - Layer: test (Quarkus test)
  - Behavior: Test full HTTP flow for receipt endpoints
  - Tests: create receipt, read receipt, read all receipts, delete receipt

- [ ] T19: Create integration tests for ReceiptLineResource
  - Layer: test (Quarkus test)
  - Behavior: Test full HTTP flow for line endpoints
  - Tests: add line, read lines, delete line

- [ ] T20: Create database cleanup test
  - Layer: test (Quarkus test)
  - Behavior: Verify database state before/after operations
  - Tests: verify cascading delete, verify transaction rollback on error

## Documentation

- [ ] T21: Update schema.md with current database state
  - Layer: docs
  - Behavior: Document tables, columns, constraints, indexes
  - Tests: schema matches database configuration