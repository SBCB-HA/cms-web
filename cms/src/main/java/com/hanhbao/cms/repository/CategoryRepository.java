package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CategoryRepository extends JpaRepository<Category, Integer> {
    Optional<Category> findByCategorySlug(String slug);
    List<Category> findByParentIsNullAndIsActiveTrue();
    List<Category> findByParentCategoryIdAndIsActiveTrue(Integer parentId);
    boolean existsByCategorySlug(String slug);
}