package com.stock_api.stok_api.product;
import com.stock_api.stok_api.category.Category;
import com.stock_api.stok_api.category.CategoryRepository;
import com.stock_api.stok_api.common.NotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ProductService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public ProductService(CategoryRepository _CategoryRepository, ProductRepository _productRepository) {
        this.categoryRepository = _CategoryRepository;
        this.productRepository = _productRepository;
    }

    public ProductResponse CreateProduct (ProductRequest request){

        Category category = categoryRepository
                .findById(request.categoryId())
                .orElseThrow(()-> new NotFoundException("la categoria no existe."));

        Product newProduct = new Product(
                request.sku(),
                request.name(),
                request.description(),
                request.price(),
                request.stock(),
                request.min_stock(),
                category
        );

        Product savedProduct = productRepository.save(newProduct);

        return ProductResponse.from(savedProduct);
    }

    public List<ProductResponse> ListProducts(){

        return productRepository.findAll()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

}
