package com.mosson.model;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record Receipt(String id, OffsetDateTime date, BigDecimal amount) {
}
