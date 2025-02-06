package com.olivia.demotest2.controller;

import com.olivia.demotest2.entity.Activity;
import com.olivia.demotest2.entity.Category;
import com.olivia.demotest2.Service.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    // Get all activities under a smallest category
    @GetMapping("/activities/small/{smallCategoryName}")
    public List<Activity> getActivitiesUnderSmallCategory(@PathVariable String smallCategoryName) {
        return categoryService.findActivitiesUnderSmallCategory(smallCategoryName);
    }

    // Get all activities under a medium category
    @GetMapping("/activities/medium/{mediumCategoryName}")
    public List<Activity> getActivitiesUnderMediumCategory(@PathVariable String mediumCategoryName) {
        return categoryService.findActivitiesUnderMediumCategory(mediumCategoryName);
    }

    // Get all activities under a biggest category
    @GetMapping("/activities/biggest/{biggestCategoryName}")
    public List<Activity> getActivitiesUnderBiggestCategory(@PathVariable String biggestCategoryName) {
        return categoryService.findActivitiesUnderBiggestCategory(biggestCategoryName);
    }

    //CRUD operations for categories
    // CREATE: Add a new category
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        Category createdCategory = categoryService.createCategory(category);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    // READ: Get all categories
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    // READ: Get a category by ID
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return new ResponseEntity<>(category, HttpStatus.OK);
    }

    // READ: Get categories under a specific parent category
    @GetMapping("/parent/{parentCategoryName}")
    public ResponseEntity<List<Category>> getCategoriesByParent(@PathVariable String parentCategoryName) {
        List<Category> categories = categoryService.findByParentCategoryName(parentCategoryName);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    // UPDATE: Update a category by ID
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Category updatedCategory = categoryService.updateCategory(id, category);
        return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
    }

    // DELETE: Delete a category by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

