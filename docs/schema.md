# Database Schema

This document describes the SQL schema for the BudgetHelperPro application.

## Tables

### Receipts
Stores receipt header information.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | VARCHAR(36) | PRIMARY KEY | UUID as text string |
| date | TIMESTAMPTZ | NOT NULL | Receipt date with time zone |
| amount | NUMERIC(10,2) | NOT NULL, DEFAULT 0.00 | Total amount |

**Indexes:**
- `idx_receipts_date`: INDEX ON `date` - For filtering receipts by date range (future feature)

### ReceiptLines
Stores individual line items for receipts.

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| id | VARCHAR(36) | PRIMARY KEY | UUID as text string |
| receiptId | VARCHAR(36) | NOT NULL, FOREIGN KEY REFERENCES Receipts(id) ON DELETE CASCADE | Reference to receipt |
| title | TEXT | NOT NULL | Line item description |
| amount | NUMERIC(10,2) | NOT NULL | Line item amount |

**Indexes:**
- `idx_receipt_lines_receipt_id`: INDEX ON `receiptId` - For fast retrieval of lines by receipt ID
- `idx_receipt_lines_amount`: INDEX ON `amount` - For filtering/sorting by line amount (future feature)

## SQL Code

```sql
-- Create Receipts table
CREATE TABLE IF NOT EXISTS Receipts (
    id VARCHAR(36) PRIMARY KEY,
    date TIMESTAMPTZ NOT NULL,
    amount NUMERIC(10,2) NOT NULL DEFAULT 0.00
);

-- Create index for date filtering (future feature)
CREATE INDEX IF NOT EXISTS idx_receipts_date ON Receipts(date);

-- Create ReceiptLines table
CREATE TABLE IF NOT EXISTS ReceiptLines (
    id VARCHAR(36) PRIMARY KEY,
    receiptId VARCHAR(36) NOT NULL,
    title TEXT NOT NULL,
    amount NUMERIC(10,2) NOT NULL,
    FOREIGN KEY (receiptId) REFERENCES Receipts(id) ON DELETE CASCADE
);

-- Create index for fast receipt line lookup by receipt ID
CREATE INDEX IF NOT EXISTS idx_receipt_lines_receipt_id ON ReceiptLines(receiptId);

-- Create index for line amount filtering (future feature)
CREATE INDEX IF NOT EXISTS idx_receipt_lines_amount ON ReceiptLines(amount);
```
