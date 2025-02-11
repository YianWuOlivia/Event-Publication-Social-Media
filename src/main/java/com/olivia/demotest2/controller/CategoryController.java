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
    /**
     * 获得小类下的所有活动
     * @param smallCategoryName
     * @return
     */
    @GetMapping("/activities/small/{smallCategoryName}")
    public List<Activity> getActivitiesUnderSmallCategory(@PathVariable String smallCategoryName) {
        return categoryService.findActivitiesUnderSmallCategory(smallCategoryName);
    }

    // Get all activities under a medium category
    /**
     * 获得中类下的所有活动
     * @param mediumCategoryName
     * @return
     */
    @GetMapping("/activities/medium/{mediumCategoryName}")
    public List<Activity> getActivitiesUnderMediumCategory(@PathVariable String mediumCategoryName) {
        return categoryService.findActivitiesUnderMediumCategory(mediumCategoryName);
    }

    // Get all activities under a biggest category
    /**
     * 获得大类下的所有活动
     * @param biggestCategoryName
     * @return
     */
    @GetMapping("/activities/biggest/{biggestCategoryName}")
    public List<Activity> getActivitiesUnderBiggestCategory(@PathVariable String biggestCategoryName) {
        return categoryService.findActivitiesUnderBiggestCategory(biggestCategoryName);
    }

    //CRUD operations for categories
    // CREATE: Add a new category
    /**
     * 创建一个新的分类
     * @param category
     * @return
     */
    @PostMapping
    public ResponseEntity<Category> createCategory(@RequestBody Category category) {
        Category createdCategory = categoryService.createCategory(category);
        return new ResponseEntity<>(createdCategory, HttpStatus.CREATED);
    }

    // READ: Get all categories
    /**
     * 获得所有分类
     * @return
     */
    @GetMapping
    public ResponseEntity<List<Category>> getAllCategories() {
        List<Category> categories = categoryService.getAllCategories();
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    // READ: Get a category by ID
    /**
     * 获得一个分类
     * @param id
     * @return
     */
    @GetMapping("/{id}")
    public ResponseEntity<Category> getCategoryById(@PathVariable Long id) {
        Category category = categoryService.getCategoryById(id);
        return new ResponseEntity<>(category, HttpStatus.OK);
    }

    // READ: Get categories under a specific parent category
    /**
     * 获得父分类下的所有子分类
     * @param parentCategoryName
     * @return
     */
    @GetMapping("/parent/{parentCategoryName}")
    public ResponseEntity<List<Category>> getCategoriesByParent(@PathVariable String parentCategoryName) {
        List<Category> categories = categoryService.findByParentCategoryName(parentCategoryName);
        return new ResponseEntity<>(categories, HttpStatus.OK);
    }

    // UPDATE: Update a category by ID
    /**
     * 更新分类
     * @param id
     * @param category
     * @return
     */
    @PutMapping("/{id}")
    public ResponseEntity<Category> updateCategory(@PathVariable Long id, @RequestBody Category category) {
        Category updatedCategory = categoryService.updateCategory(id, category);
        return new ResponseEntity<>(updatedCategory, HttpStatus.OK);
    }

    // DELETE: Delete a category by ID
    /**
     * 删除一个分类
     * @param id
     * @return
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable Long id) {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

