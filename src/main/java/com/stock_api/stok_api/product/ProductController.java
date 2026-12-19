package com.stock_api.stok_api.product;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ProductResponse create(@Valid @RequestBody ProductRequest request) {
        return productService.createProduct(request);
    }

    @PutMapping("{sku}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    public ProductResponse updateProduct(@PathVariable String sku,
                                         @Valid @RequestBody ProductUpdateRequest productUpdateRequest ){
        return productService.update(sku, productUpdateRequest);
    }

    @DeleteMapping("{sku}")
    @PreAuthorize("hasAnyRole('ADMIN','MANAGER')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable String sku){
        productService.delete(sku);
    }

    @GetMapping
    public List<ProductResponse> getAll() {
        return productService.listProducts();
    }

    @GetMapping("/by-category")
    public List<ProductResponse> getByCategory(@RequestParam Long categoryId) {
        return productService.listProducts(categoryId);
    }

    @GetMapping("/sku/{sku}")
    public ProductResponse findBySku(@PathVariable String sku) {
        return productService.findBySku(sku);
    }

    @GetMapping("/search")
    public List<ProductResponse> search(
            @RequestParam(required = false) String sku,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {

        return productService.search(sku, name, categoryId, minPrice, maxPrice);
    }

    @GetMapping("/price-bigger")
    public List<ProductResponse> productsPriceBiggerThan(@RequestParam BigDecimal comparativePrice) {
        return productService.productsPriceBiggerThan(comparativePrice);
    }

    @GetMapping("/low-stock")
    public List<ProductResponse> lowStock() {
        return productService.lowStock();
    }
}
