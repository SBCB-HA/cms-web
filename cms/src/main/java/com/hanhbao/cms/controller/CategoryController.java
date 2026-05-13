package com.hanhbao.cms.controller;

import com.hanhbao.cms.dto.ApiResponse;
import com.hanhbao.cms.dto.AppException;
import com.hanhbao.cms.dto.CategoryRequest;
import com.hanhbao.cms.entity.Category;
import com.hanhbao.cms.repository.CategoryRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryRepository categoryRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<?>> getRoots() {
        return ResponseEntity.ok(ApiResponse.ok(
                categoryRepository.findByParentIsNullAndIsActiveTrue()));
    }

    @GetMapping("/{id}/children")
    public ResponseEntity<ApiResponse<?>> getChildren(@PathVariable Integer id) {
        return ResponseEntity.ok(ApiResponse.ok(
                categoryRepository.findByParentCategoryIdAndIsActiveTrue(id)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> create(@Valid @RequestBody CategoryRequest req) {
        if (categoryRepository.existsByCategorySlug(req.getCategorySlug()))
            throw AppException.conflict("Slug already exists");

        Category category = Category.builder()
                .categoryName(req.getCategoryName())
                .categorySlug(req.getCategorySlug())
                .sortOrder(req.getSortOrder())
                .build();

        if (req.getParentId() != null)
            category.setParent(categoryRepository.findById(req.getParentId())
                    .orElseThrow(() -> AppException.notFound("Parent category not found")));

        return ResponseEntity.status(201)
                .body(ApiResponse.created(categoryRepository.save(category)));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<?>> delete(@PathVariable Integer id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> AppException.notFound("Category not found"));
        categoryRepository.delete(cat);
        return ResponseEntity.ok(ApiResponse.ok("Deleted", null));
    }
}