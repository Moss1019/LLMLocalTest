package com.mosson.repository;

import com.mosson.model.Receipt;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.jooq.CloseableDSLContext;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReceiptRepositoryTest {

    @BeforeAll
    static void setUp() {
        Repository.init(() -> DSL.using("jdbc:postgresql://localhost:5432/budget_db", "postgres", "secret123!"));
    }

    @Test
    void shouldFindExistingReceipt() {
        // Given
        String id = UUID.randomUUID().toString();
        OffsetDateTime date = OffsetDateTime.now();
        BigDecimal amount = new BigDecimal("10.50");

        // Setup repository
        ReceiptRepository repo = new ReceiptRepository();

        // Insert test data using connect()
        if (!repo.connect()) {
            fail("Could not connect to database");
        }

        repo.ctx.insertInto(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS)
                .columns(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.ID,
                        com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.DATE,
                        com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.AMOUNT)
                .values(id, date, amount)
                .execute();

        try {
            // When
            Receipt receipt = repo.findReceiptById(id);

            // Then
            assertNotNull(receipt);
            assertEquals(id, receipt.id());
            // Normalize offsetDateTime to match PostgreSQL precision (microseconds)
            assertEquals(date.withNano(date.getNano() / 1000 * 1000), receipt.date());
            assertEquals(amount, receipt.amount());
        } finally {
            // Clean up
            repo.ctx.deleteFrom(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS)
                    .where(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.ID.eq(id))
                    .execute();
        }
    }

    @Test
    void shouldReturnNullForNonExistentReceipt() {
        // Given
        ReceiptRepository repo = new ReceiptRepository();

        if (!repo.connect()) {
            fail("Could not connect to database");
        }

        // When
        Receipt receipt = repo.findReceiptById(UUID.randomUUID().toString());

        // Then
        assertNull(receipt);
    }

    @Test
    void shouldFindAllReceiptsWhenEmpty() {
        // Given
        ReceiptRepository repo = new ReceiptRepository();

        if (!repo.connect()) {
            fail("Could not connect to database");
        }

        // Clean up any existing data first
        repo.ctx.deleteFrom(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS).execute();

        try {
            // When
            List<Receipt> receipts = repo.findAllReceipts();

            // Then
            assertTrue(receipts.isEmpty());
        } finally {
            // Clean up
            repo.ctx.deleteFrom(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS).execute();
        }
    }

    @Test
    void shouldFindAllReceiptsWhenWithData() {
        // Given
        ReceiptRepository repo = new ReceiptRepository();

        if (!repo.connect()) {
            fail("Could not connect to database");
        }

        // Clean up any existing data first
        repo.ctx.deleteFrom(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS).execute();

        try {
            // Insert test data
            String id1 = UUID.randomUUID().toString();
            String id2 = UUID.randomUUID().toString();
            OffsetDateTime date1 = OffsetDateTime.now().minusDays(1);
            OffsetDateTime date2 = OffsetDateTime.now();
            BigDecimal amount1 = new BigDecimal("10.50");
            BigDecimal amount2 = new BigDecimal("20.75");

            repo.ctx.insertInto(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS)
                    .columns(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.ID,
                            com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.DATE,
                            com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS.AMOUNT)
                    .values(id1, date1, amount1)
                    .values(id2, date2, amount2)
                    .execute();

            // When
            List<Receipt> receipts = repo.findAllReceipts();

            // Then
            assertEquals(2, receipts.size());
            assertTrue(receipts.stream().anyMatch(r -> r.id().equals(id1)));
            assertTrue(receipts.stream().anyMatch(r -> r.id().equals(id2)));
        } finally {
            // Clean up
            repo.ctx.deleteFrom(com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS).execute();
        }
    }
}
