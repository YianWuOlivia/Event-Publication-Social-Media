package com.olivia.demotest2.Service;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Category;
import com.olivia.demotest2.repository.ActivityRepository;
import com.olivia.demotest2.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
@Service
public class CategoryService {
    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private ActivityRepository activityRepository;

    // Method to find all activities under a smallest category
    public List<Activity> findActivitiesUnderSmallCategory(String smallestCategoryName) {
        return activityRepository.findByCategory(smallestCategoryName);
    }

    // Method to find all activities under a medium category (including all smallest categories under it)
    public List<Activity> findActivitiesUnderMediumCategory(String mediumCategoryName) {
        List<Category> smallestCategories = findAllSmallCategoriesUnder(mediumCategoryName);
        List<Activity> activities = new ArrayList<>();
        for (Category category : smallestCategories) {
            activities.addAll(activityRepository.findByCategory(category.getName()));
        }
        return activities;
    }

    // Method to find all activities under a biggest category (including all smallest categories under it)
    public List<Activity> findActivitiesUnderBiggestCategory(String biggestCategoryName) {
        List<Category> mediumCategories = findAllMediumCategoriesUnder(biggestCategoryName);
        List<Activity> activities = new ArrayList<>();
        for (Category category : mediumCategories) {
            activities.addAll(findActivitiesUnderMediumCategory(category.getName()));
        }
        return activities;
    }

    private List<Category> findAllSmallCategoriesUnder(String mediumCategoryName) {
        // Find all small categories that are direct children of the given medium category
        return categoryRepository.findByParentCategoryName(mediumCategoryName);
    }

    // Recursive method to find all medium categories under a given biggest category
    private List<Category> findAllMediumCategoriesUnder(String categoryName) {
        List<Category> mediumCategories = categoryRepository.findByParentCategoryName(categoryName);
        return mediumCategories;
    }




    //CRUD operations for categories
    // CREATE: Add a new category
    public Category createCategory(Category category) {
        // You can add custom logic here, such as validating the category
        category.setCreatedAt(LocalDateTime.now());
        category.setUpdatedAt(LocalDateTime.now());
        return categoryRepository.save(category);
    }

    // READ: Get all categories
    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    // READ: Get a category by its ID
    public Category getCategoryById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
    }

    // READ: Get all categories under a parent category (useful for medium and small categories)
    public List<Category> findByParentCategoryName(String parentCategoryName) {
        return categoryRepository.findByParentCategoryName(parentCategoryName);
    }

    // UPDATE: Update a category
    public Category updateCategory(Long id, Category updatedCategory) {
        Category existingCategory = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        // Set the new values
        existingCategory.setName(updatedCategory.getName());
        existingCategory.setDescription(updatedCategory.getDescription());
        existingCategory.setCategoryType(updatedCategory.getCategoryType());
        existingCategory.setParentCategoryName(updatedCategory.getParentCategoryName());
        existingCategory.setUpdatedAt(LocalDateTime.now());

        // Save the updated category
        return categoryRepository.save(existingCategory);
    }

    // DELETE: Delete a category by ID
    public void deleteCategory(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));

        categoryRepository.delete(category);
    }
}
