package com.mosson.product.model;

import com.mosson.core.extension.StringExtensions;
import com.mosson.core.stream.MemoryOutputStream;
import com.mosson.core.stream.MemoryInputStream;

import java.util.Objects;

public class Product {
    public String sellerEan;

    public String stockKeepingUnit;

    public String manufacturerPartNumber;

    public String ean;

    public String title;

    public String brand;

    public String classification;

    public String description;

    public double netPrice;

    public int stock;

    public ProductDataStatus status;

    public Product() {
    }

    public Product(String sellerEan, String stockKeepingUnit, String manufacturerPartNumber, String ean, String title, String brand, String classification, String description, double netPrice, int stock, ProductDataStatus status) {
        this.sellerEan = sellerEan;
        this.stockKeepingUnit = stockKeepingUnit;
        this.manufacturerPartNumber = manufacturerPartNumber;
        this.ean = ean;
        this.title = title;
        this.brand = brand;
        this.classification = classification;
        this.description = description;
        this.netPrice = netPrice;
        this.stock = stock;
        this.status = status;
    }

    public String getId() {
        return !StringExtensions.isNullOrEmpty(stockKeepingUnit) ? stockKeepingUnit :
                !StringExtensions.isNullOrEmpty(manufacturerPartNumber) ? manufacturerPartNumber :
                        !StringExtensions.isNullOrEmpty(ean) ? ean :
                                "UNKNOWN";
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        Product product = (Product) o;
        return Objects.equals(sellerEan, product.sellerEan) && Objects.equals(stockKeepingUnit, product.stockKeepingUnit);
    }

    @Override
    public int hashCode() {
        return Objects.hash(sellerEan, stockKeepingUnit);
    }

    public void writeTo(MemoryOutputStream stream) {
        stream.write(sellerEan);
        stream.write(stockKeepingUnit);
        stream.write(manufacturerPartNumber);
        stream.write(ean);
        stream.write(title);
        stream.write(brand);
        stream.write(classification);
        stream.write(description);
        stream.write(netPrice);
        stream.write(stock);
        stream.write(status.value);
    }

    public static Product readFrom(MemoryInputStream stream) {
        return new Product(
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readString(),
                stream.readDouble(),
                stream.readInt(),
                ProductDataStatus.of(stream.readInt())
        );
    }
}
