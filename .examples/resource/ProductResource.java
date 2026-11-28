package com.mosson.product.resource;

import com.mosson.product.client.ProductClient;
import com.mosson.product.model.EntryCount;
import com.mosson.product.model.Product;
import com.mosson.product.provider.LoggingInterceptable;
import com.mosson.product.service.ProductService;
import com.mosson.rest.result.RestResult;
import com.mosson.rest.resource.Resource;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;

import java.util.List;

@LoggingInterceptable()
@Path("api/products")
@Produces(MediaType.APPLICATION_JSON)
public class ProductResource extends Resource implements ProductClient {
    private final ProductService service;

    public ProductResource(ProductService service) {
        this.service = service;
    }

    @POST()
    @Path("")
    public RestResult<List<Product>> create(@RequestBody() List<Product> products) {
        return extract(service.create(products));
    }

    @GET()
    @Path("")
    public RestResult<List<Product>> get(@QueryParam("last-stock-keeping-unit") @DefaultValue("") String lastStockKeepingUnit,
                                         @QueryParam("last-seller-ean") @DefaultValue("") String lastSellerEan,
                                         @QueryParam("page-size") @DefaultValue("10") int pageSize) {
        return extract(service.get(lastStockKeepingUnit, lastSellerEan, pageSize));
    }

    @GET()
    @Path("for-seller/{seller-ean}")
    public RestResult<List<Product>> getForSeller(@PathParam("seller-ean") String sellerEan,
                                                  @QueryParam("last-stock-keeping-unit") @DefaultValue("") String lastStockKeepingUnit,
                                                  @QueryParam("page-size") @DefaultValue("10") int pageSize) {
        return extract(service.getForSeller(sellerEan, lastStockKeepingUnit, pageSize));
    }

    @GET()
    @Path("for-reseller/{reseller-ean}")
    public RestResult<List<Product>> getForReseller(@QueryParam("last-seller-ean") @DefaultValue("") String lastSellerEan,
                                                    @QueryParam("last-stock-keeping-unit") @DefaultValue("") String lastStockKeepingUnit,
                                                    @QueryParam("reseller-ean") String resellerEan,
                                                    @QueryParam("page-size") @DefaultValue("10") int pageSize) {
        return extract(service.getForReseller(resellerEan, lastStockKeepingUnit, lastSellerEan, pageSize));
    }

    @DELETE()
    @Path("")
    public RestResult<List<Product>> delete(@RequestBody() List<Product> products) {
        return extract(service.delete(products));
    }

    @PUT()
    @Path("restored")
    public RestResult<List<Product>> restoreDeleted(@RequestBody() List<Product> products) {
        return extract(service.restoreDeleted(products));
    }

    @PUT()
    @Path("cleaned")
    public RestResult<List<Product>> removeDeleted() {
        return extract(service.removeDeleted());
    }

    @GET()
    @Path("counts")
    public RestResult<EntryCount> getTotal() {
        return extract(service.getTotal());
    }

    @GET()
    @Path("counts/{key}")
    public RestResult<EntryCount> getCount(@PathParam("key") String key) {
        return extract(service.getCount(key));
    }
}
