package com.mosson.product.service;

import com.mosson.core.result.OpResult;
import com.mosson.product.model.EntryCount;
import com.mosson.product.model.Product;
import com.mosson.product.repository.ProductCountRepository;
import com.mosson.product.repository.ProductRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;

@ApplicationScoped()
public class ProductService {
    private final ProductRepository repo;

    private final ProductCountRepository countRepo;

    public ProductService(ProductRepository repo,
                          ProductCountRepository countRepo) {
        this.repo = repo;
        this.countRepo = countRepo;
    }

    public OpResult<Product> create(Product product) {
        return repo.create(product);
    }

    public OpResult<List<Product>> create(List<Product> products) {
        return repo.create(products);
    }

    public OpResult<List<Product>> get(String lastStockKeepingUnit, String lastSellerEan, int pageSize) {
        return repo.get(lastStockKeepingUnit, lastSellerEan, pageSize);
    }

    public OpResult<List<Product>> getForSeller(String sellerEan, String lastStockKeepingUnit, int pageSize) {
        return repo.getForSeller(sellerEan, lastStockKeepingUnit, pageSize);
    }

    public OpResult<List<Product>> getForReseller(String resellerEan, String lastStockKeepingUnit, String lastSellerEan, int pageSize) {
        return repo.getForReseller(resellerEan, lastStockKeepingUnit, lastSellerEan, pageSize);
    }

    public OpResult<List<Product>> delete(List<Product> products) {
        return repo.delete(products);
    }

    public OpResult<List<Product>> restoreDeleted(List<Product> products) {
        return repo.restoreDeleted(products);
    }

    public OpResult<List<Product>> removeDeleted() {
        return repo.removeDeleted();
    }

    public OpResult<EntryCount> getTotal() {
        return countRepo.getTotal();
    }

    public OpResult<EntryCount> getCount(String key) {
        return countRepo.getCount(key);
    }
}
