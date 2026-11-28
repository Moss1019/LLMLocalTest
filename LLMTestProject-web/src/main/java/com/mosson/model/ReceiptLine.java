package com.mosson.model;

import java.math.BigDecimal;

public record ReceiptLine(String id, String receiptId, String title, BigDecimal amount) {
}
