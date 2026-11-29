package com.mosson.product.repository;

import com.mosson.core.result.OpResult;
import com.mosson.db.repository.Repository;
import com.mosson.logging.logger.Logger;
import com.mosson.product.database.Tables;
import com.mosson.product.database.tables.TBLPrice;
import com.mosson.product.database.tables.TBLProduct;
import com.mosson.product.database.tables.records.TBLProductRecord;
import com.mosson.product.extension.ProductExtensions;
import com.mosson.product.model.Product;
import com.mosson.product.model.ProductDataStatus;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.config.ConfigProvider;
import org.jooq.InsertOnDuplicateSetMoreStep;
import org.jooq.InsertValuesStep11;
import org.jooq.impl.DSL;

import java.util.List;
import java.util.Optional;

@ApplicationScoped()
public class ProductRepository extends Repository {
    private static final Logger LOGGER = new Logger(ConfigProvider.getConfig().getValue("mosson.artemis.url", String.class),
            Optional.of(ConfigProvider.getConfig().getValue("mosson.app.name", String.class)).orElse("UNKNOWN APP"),
            ProductRepository.class);

    private static final TBLPrice PRICE = Tables.PRICE;

    private static final TBLProduct PRODUCT = Tables.PRODUCT;

    public OpResult<Product> create(Product product) {
        if (connect()) {
            var create = ctx.insertInto(PRODUCT)
                    .columns(PRODUCT.SELLER_EAN,
                            PRODUCT.STOCK_KEEPING_UNIT,
                            PRODUCT.MANUFACTURER_PART_NUMBER,
                            PRODUCT.EAN,
                            PRODUCT.TITLE,
                            PRODUCT.BRAND,
                            PRODUCT.CLASSIFICATION,
                            PRODUCT.DESCRIPTION,
                            PRODUCT.NET_PRICE,
                            PRODUCT.STOCK,
                            PRODUCT.STATUS)
                    .values(product.sellerEan,
                            product.stockKeepingUnit,
                            product.manufacturerPartNumber,
                            product.ean,
                            product.title,
                            product.brand,
                            product.classification,
                            product.description,
                            product.netPrice,
                            product.stock,
                            product.status.value);
            try {
                addConflictResolution(create)
                        .execute();
                return OpResult.successful(product);
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> create(List<Product> products) {
        if (connect()) {
            var create = ctx.insertInto(PRODUCT)
                    .columns(PRODUCT.SELLER_EAN,
                            PRODUCT.STOCK_KEEPING_UNIT,
                            PRODUCT.MANUFACTURER_PART_NUMBER,
                            PRODUCT.EAN,
                            PRODUCT.TITLE,
                            PRODUCT.BRAND,
                            PRODUCT.CLASSIFICATION,
                            PRODUCT.DESCRIPTION,
                            PRODUCT.NET_PRICE,
                            PRODUCT.STOCK,
                            PRODUCT.STATUS);
            for (var product : products) {
                create = create.values(product.sellerEan,
                        product.stockKeepingUnit,
                        product.manufacturerPartNumber,
                        product.ean,
                        product.title,
                        product.brand,
                        product.classification,
                        product.description,
                        product.netPrice,
                        product.stock,
                        ProductDataStatus.CREATED.value);
            }
            try {
                var onConflict = addConflictResolution(create);
                onConflict.execute();
                return OpResult.successful(products);
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> get(String lastStockKeepingUnit, String lastSellerEan, int pageSize) {
        if (connect()) {
            var doSeek = lastStockKeepingUnit != null && lastSellerEan != null &&
                    !lastStockKeepingUnit.isEmpty() && !lastSellerEan.isEmpty();
            var select = doSeek ?
                    ctx
                            .select()
                            .from(PRODUCT)
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .seek(lastStockKeepingUnit, lastSellerEan)
                            .limit(pageSize) :
                    ctx
                            .select()
                            .from(PRODUCT)
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .limit(pageSize);
            try {
                var rs = select.fetch();
                return OpResult.successful(ProductExtensions.fromSellerResult(rs));
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> getForSeller(String sellerEan, String lastStockKeepingUnit, int pageSize) {
        if (connect()) {
            var doSeek = lastStockKeepingUnit != null &&
                    !lastStockKeepingUnit.isEmpty();
            var select = doSeek ?
                    ctx
                            .select()
                            .from(PRODUCT)
                            .where(PRODUCT.SELLER_EAN.eq(sellerEan))
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .seek(lastStockKeepingUnit, sellerEan)
                            .limit(pageSize) :
                    ctx
                            .select()
                            .from(PRODUCT)
                            .where(PRODUCT.SELLER_EAN.eq(sellerEan))
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .limit(pageSize);
            try {
                var rs = select.fetch();
                LOGGER.debug("Found {} products for seller: {}", rs.size());
                return OpResult.successful(ProductExtensions.fromSellerResult(rs));
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> getForReseller(String resellerEan, String lastStockKeepingUnit, String lastSellerEan, int pageSize) {
        if (connect()) {
            var doSeek = lastStockKeepingUnit != null &&
                    !lastStockKeepingUnit.isEmpty();
            var select = doSeek ?
                    ctx
                            .select()
                            .from(PRODUCT)
                            .join(PRICE)
                            .on(PRODUCT.STOCK_KEEPING_UNIT.eq(PRICE.STOCK_KEEPING_UNIT))
                            .and(PRODUCT.SELLER_EAN.eq(PRICE.SELLER_EAN))
                            .where(PRICE.RESELLER_EAN.eq(resellerEan))
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .seek(lastStockKeepingUnit, lastSellerEan)
                            .limit(pageSize) :
                    ctx
                            .select()
                            .from(PRODUCT)
                            .join(PRICE)
                            .on(PRODUCT.STOCK_KEEPING_UNIT.eq(PRICE.STOCK_KEEPING_UNIT))
                            .and(PRODUCT.SELLER_EAN.eq(PRICE.SELLER_EAN))
                            .where(PRICE.RESELLER_EAN.eq(resellerEan))
                            .orderBy(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                            .limit(pageSize);
            try {
                var rs = select.fetch();
                LOGGER.debug("Found {} products for reseller: {}", rs.size());
                return OpResult.successful(ProductExtensions.fromResellerResult(rs));
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> delete(List<Product> products) {
        if (connect()) {
            var update = ctx
                    .update(PRODUCT)
                    .set(PRODUCT.STATUS, ProductDataStatus.DELETED.value)
                    .where(PRODUCT.SELLER_EAN.in(products.stream().map(p -> p.sellerEan).toList())
                            .and(PRODUCT.STOCK_KEEPING_UNIT.in(products.stream().map(p -> p.stockKeepingUnit).toList())));
            try {
                var res = update.execute();
                LOGGER.info("Updated {} products for deletion", res);
                return OpResult.successful(products.stream().peek(p -> p.status = ProductDataStatus.DELETED).toList());
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> restoreDeleted(List<Product> products) {
        if (connect()) {
            var update = ctx
                    .update(PRODUCT)
                    .set(PRODUCT.STATUS, ProductDataStatus.UNCHANGED.value)
                    .where(PRODUCT.SELLER_EAN.in(products.stream().map(p -> p.sellerEan).toList())
                            .and(PRODUCT.STOCK_KEEPING_UNIT.in(products.stream().map(p -> p.stockKeepingUnit).toList())));
            try {
                var res = update.execute();
                LOGGER.info("Restored {} products", res);
                return OpResult.successful(products.stream().peek(p -> p.status = ProductDataStatus.UNCHANGED).toList());
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    public OpResult<List<Product>> removeDeleted() {
        if (connect()) {
            try {
                var select = ctx
                        .select()
                        .from(PRODUCT)
                        .where(PRODUCT.STATUS.eq(ProductDataStatus.DELETED.value));
                var rs = select.fetch();
                var delete = ctx
                        .deleteFrom(PRODUCT)
                        .where(PRODUCT.STATUS.eq(ProductDataStatus.DELETED.value));
                var res = delete.execute();
                LOGGER.info("Deleted {} products", res);
                return OpResult.successful(ProductExtensions.fromSellerResult(rs));
            } catch (Exception ex) {
                return OpResult.failed(ex);
            }
        }
        return OpResult.failed(getError());
    }

    private InsertOnDuplicateSetMoreStep<TBLProductRecord> addConflictResolution(InsertValuesStep11<TBLProductRecord, String, String, String, String, String, String, String, String, Double, Integer, Integer> create) {
        return create
                .onConflict(PRODUCT.STOCK_KEEPING_UNIT, PRODUCT.SELLER_EAN)
                .doUpdate()
                .set(PRODUCT.TITLE, DSL.excluded(PRODUCT.TITLE))
                .set(PRODUCT.BRAND, DSL.excluded(PRODUCT.BRAND))
                .set(PRODUCT.DESCRIPTION, DSL.excluded(PRODUCT.DESCRIPTION))
                .set(PRODUCT.STOCK, DSL.excluded(PRODUCT.STOCK))
                .set(PRODUCT.NET_PRICE, DSL.excluded(PRODUCT.NET_PRICE))
                .set(PRODUCT.STATUS, DSL.case_()
                        .when(PRODUCT.BRAND.notEqual(DSL.excluded(PRODUCT.BRAND))
                                        .or(PRODUCT.CLASSIFICATION.notEqual(DSL.excluded(PRODUCT.CLASSIFICATION)))
                                        .or(PRODUCT.STOCK.notEqual(DSL.excluded(PRODUCT.STOCK)))
                                        .or(PRODUCT.NET_PRICE.notEqual(DSL.excluded(PRODUCT.NET_PRICE))),
                                ProductDataStatus.UPDATED.value)
                        .else_(DSL.excluded(PRODUCT.STATUS))
                );
    }
}
