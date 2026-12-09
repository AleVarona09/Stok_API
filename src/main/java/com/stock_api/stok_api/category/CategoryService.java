package com.stock_api.stok_api.category;
import com.stock_api.stok_api.common.ConflictException;
import com.stock_api.stok_api.product.ProductResponse;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public CategoryResponse CreateCategory(CategoryRequest request){

        String name  = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)){
            throw new ConflictException("Ya existe esa categoria.");
        }

        Category newCategory = new Category(
                name,
                request.description()
        );

        Category savedCategory = categoryRepository.save(newCategory);

        return CategoryResponse.from(savedCategory);
    }

    public List<CategoryResponse> ListarCategorias(){

        return categoryRepository.findAll()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }


}
