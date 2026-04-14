package com.ims.service;

import com.ims.model.Category;
import com.ims.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service class for category-related business operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class CategoryService {

    private final CategoryRepository categoryRepository;

    /**
     * Get all categories.
     */
    @Transactional(readOnly = true)
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    /**
     * Get a category by ID.
     */
    @Transactional(readOnly = true)
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new com.ims.exception.ResourceNotFoundException("Category", "id", id));
    }

    /**
     * Create a new category.
     */
    public Category createCategory(String categoryName, String description) {
        if (categoryRepository.existsByCategoryName(categoryName)) {
            throw new com.ims.exception.DuplicateResourceException("Category", "name", categoryName);
        }
        Category category = Category.builder()
                .categoryName(categoryName)
                .description(description)
                .build();
        return categoryRepository.save(category);
    }

    /**
     * Update an existing category.
     */
    public Category updateCategory(Long id, String categoryName, String description) {
        Category category = getCategoryById(id);
        if (!category.getCategoryName().equals(categoryName) 
                && categoryRepository.existsByCategoryName(categoryName)) {
            throw new com.ims.exception.DuplicateResourceException("Category", "name", categoryName);
        }
        category.setCategoryName(categoryName);
        category.setDescription(description);
        return categoryRepository.save(category);
    }

    /**
     * Delete a category by ID.
     */
    public void deleteCategory(Long id) {
        Category category = getCategoryById(id);
        categoryRepository.delete(category);
    }
}
