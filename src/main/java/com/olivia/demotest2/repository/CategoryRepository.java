package com.olivia.demotest2.repository;

import com.olivia.demotest2.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CategoryRepository extends JpaRepository<Category, Long> {

    List<Category> findByParentCategoryName(String parentCategoryName);

    List<Category> findByCategoryType(String categoryType);  // For filtering by category type (BIGGEST, MEDIUM, SMALL)

    Category findByName(String name);
}
