package com.ims.repository;

import com.ims.model.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repository interface for Category entity operations.
 */
@Repository
public interface CategoryRepository extends JpaRepository<Category, Long> {

    /**
     * Find a category by its name.
     */
    Optional<Category> findByCategoryName(String name);

    /**
     * Check if a category exists by name.
     */
    boolean existsByCategoryName(String name);
}
