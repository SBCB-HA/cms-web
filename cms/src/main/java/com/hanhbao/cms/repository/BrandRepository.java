package com.hanhbao.cms.repository;

import com.hanhbao.cms.entity.Brand;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BrandRepository extends JpaRepository<Brand, Integer> {
    Optional<Brand> findByBrandSlug(String slug);

    boolean existsByBrandSlug(String slug);

    boolean existsByBrandName(String name);
}