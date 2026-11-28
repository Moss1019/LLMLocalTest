package com.mosson.repository;

import com.mosson.budgethelper.database.tables.records.TBLReceiptsRecord;
import com.mosson.model.Receipt;

import java.util.ArrayList;
import java.util.List;

import static com.mosson.budgethelper.database.tables.TBLReceipts.RECEIPTS;

public class ReceiptRepository extends Repository {

    public Receipt findReceiptById(String id) {
        if (!connect()) {
            return null;
        }
        TBLReceiptsRecord record = ctx.selectFrom(RECEIPTS)
                .where(RECEIPTS.ID.eq(id))
                .fetchOne();
        if (record == null) {
            return null;
        }
        return mapRecordToReceipt(record);
    }

    public List<Receipt> findAllReceipts() {
        if (!connect()) {
            return new ArrayList<>();
        }
        List<TBLReceiptsRecord> records = ctx.selectFrom(RECEIPTS).fetch();
        List<Receipt> receipts = new ArrayList<>();
        for (TBLReceiptsRecord record : records) {
            receipts.add(mapRecordToReceipt(record));
        }
        return receipts;
    }

    private Receipt mapRecordToReceipt(TBLReceiptsRecord record) {
        return new Receipt(
                record.getId(),
                record.getDate(),
                record.getAmount()
        );
    }
}
