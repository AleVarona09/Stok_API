package com.stock_api.stok_api.category;
import com.stock_api.stok_api.common.ConflictException;
import com.stock_api.stok_api.common.NotFoundException;
import com.stock_api.stok_api.product.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public CategoryResponse createCategory(CategoryRequest request) {

        String name = request.name().trim();

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ConflictException("Ya existe esa categoria.");
        }

        Category newCategory = new Category(
                name,
                request.description()
        );

        Category savedCategory = categoryRepository.save(newCategory);

        return CategoryResponse.from(savedCategory);
    }

    public List<CategoryResponse> listCategories() {

        return categoryRepository.findAll()
                .stream()
                .map(CategoryResponse::from)
                .toList();
    }

    @Transactional
    public CategoryResponse updateCategory(Long id, CategoryRequest categoryRequest) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("La categoria " + id + " no existe"));

        String name = categoryRequest.name().trim();
        categoryRepository.findByNameIgnoreCase(name)
                .filter(c -> !c.getId().equals(id))
                .ifPresent(c -> { throw new ConflictException("Ya existe esa categoria."); });

        category.setName(categoryRequest.name());
        category.setDescription(categoryRequest.description());

        return CategoryResponse.from(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        if (!categoryRepository.existsById(id)) {
            throw new NotFoundException("La categoria " + id + " no existe");
        }
        if (productRepository.existsByCategoryId(id)) {
            throw new ConflictException("La categoria tiene productos, no se puede eliminar.");
        }
        categoryRepository.deleteById(id);
    }

}
