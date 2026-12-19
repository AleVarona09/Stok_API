package com.stock_api.stok_api.product;

import com.stock_api.stok_api.category.Category;
import com.stock_api.stok_api.category.CategoryRepository;
import com.stock_api.stok_api.common.BadRequestException;
import com.stock_api.stok_api.common.ConflictException;
import com.stock_api.stok_api.common.NotFoundException;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ProductService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    private static String normalizeSku(String sku) {
        return sku.trim().toUpperCase(Locale.ROOT);
    }

    @Transactional
    public ProductResponse createProduct(ProductRequest request) {
        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(() -> new NotFoundException("La categoria " + request.categoryId() + " no existe."));

        if (productRepository.existsBySku(request.sku().trim().toUpperCase(Locale.ROOT))) {
            throw new ConflictException("Ya existe un producto con ese sku.");
        }

        Product newProduct = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.minStock(),
                category
        );

        Product savedProduct = productRepository.save(newProduct);

        return ProductResponse.from(savedProduct);
    }

    @Transactional
    public ProductResponse update(String sku, ProductUpdateRequest productUpdateRequest) {
        Product product = productRepository.findBySku(normalizeSku(sku))
                .orElseThrow(() -> new NotFoundException("El producto no existe."));

        if (!product.getVersion().equals(productUpdateRequest.version())) {
            throw new ConflictException(
                    "El producto fue modificado por otro usuario. Recárgalo e intenta de nuevo.");
        }

        Category category = categoryRepository.findById(productUpdateRequest.categoryId())
                .orElseThrow(() -> new NotFoundException("la categoria " + productUpdateRequest.categoryId() + " no existe."));

        product.setName(productUpdateRequest.name());
        product.setDescription(productUpdateRequest.description());
        product.setPrice(productUpdateRequest.price());
        product.setStock(productUpdateRequest.stock());
        product.setMinStock(productUpdateRequest.minStock());
        product.setCategory(category);

        return ProductResponse.from(product);
    }

    @Transactional
    public void delete(String sku) {
        Product product = productRepository.findBySku(normalizeSku(sku))
                .orElseThrow(() -> new NotFoundException("El producto no existe."));
        productRepository.delete(product);
    }

    public List<ProductResponse> listProducts() {
        return productRepository
                .findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public List<ProductResponse> listProducts(Long categoryId) {

        return productRepository.findByCategoryId(categoryId)
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    public ProductResponse findBySku(String sku) {

        String normalizedSku = sku.trim().toUpperCase(Locale.ROOT);

        return productRepository.findBySku(normalizedSku)
                .map(ProductResponse::from)
                .orElseThrow(() -> new NotFoundException("El producto no existe."));
    }

    public List<ProductResponse> productsPriceBiggerThan(BigDecimal comparativePrice) {
        return productRepository.findAll()
                .stream()
                .filter(p -> p.getPrice().compareTo(comparativePrice) > 0)
                .map(ProductResponse::from)
                .toList();
    }

    public List<ProductResponse> lowStock() {
        return productRepository.findAll()
                .stream()
                .filter(Product::isLowStock)
                .map(ProductResponse::from)
                .toList();
    }

    public List<ProductResponse> search(
            String sku,
            String name,
            Long categoryId,
            BigDecimal minPrice,
            BigDecimal maxPrice) {

        if (minPrice != null && maxPrice != null && minPrice.compareTo(maxPrice) > 0) {
            throw new BadRequestException("El precio mínimo no puede superar al precio máximo.");
        }

        String normalizedSku = (sku == null || sku.isBlank()) ? null : sku.trim().toUpperCase(Locale.ROOT);
        String normalizedName = (name == null || name.isBlank()) ? null : name.trim().toLowerCase(Locale.ROOT);

        return productRepository.findAll()
                .stream()
                .filter(p -> normalizedSku == null || p.getSku().equals(normalizedSku))
                .filter(p -> normalizedName == null || p.getName().toLowerCase(Locale.ROOT).contains(normalizedName))
                .filter(p -> categoryId == null || p.getCategory().getId().equals(categoryId))
                .filter(p -> minPrice == null || p.getPrice().compareTo(minPrice) >= 0)
                .filter(p -> maxPrice == null || p.getPrice().compareTo(maxPrice) <= 0)
                .map(ProductResponse::from)
                .toList();
    }
}
