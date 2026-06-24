package com.stockflow.api.service.impl;

import com.stockflow.api.dto.request.CategoryRequest;
import com.stockflow.api.dto.response.CategoryResponse;
import com.stockflow.api.entity.Category;
import com.stockflow.api.exception.BusinessRuleException;
import com.stockflow.api.exception.DuplicateResourceException;
import com.stockflow.api.exception.ResourceNotFoundException;
import com.stockflow.api.mapper.CategoryMapper;
import com.stockflow.api.repository.CategoryRepository;
import com.stockflow.api.repository.ProductRepository;
import com.stockflow.api.service.CategoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        // Check for duplicate name before hitting the DB unique constraint.
        // This gives us a clean business error (409) instead of a generic DataIntegrityViolationException (500).
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Category", "name", request.getName());
        }

        Category category = categoryMapper.toEntity(request);
        Category saved = categoryRepository.save(category);

        log.info("Category created: id={}, name='{}'", saved.getId(), saved.getName());
        return categoryMapper.toResponse(saved);
    }

    @Override
    public List<CategoryResponse> findAll() {
        return categoryRepository.findAll().stream()
                .map(categoryMapper::toResponse)
                .toList();
    }

    @Override
    public CategoryResponse findById(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        return categoryMapper.toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        // Only check for duplicate name if the name actually changed
        if (!category.getName().equalsIgnoreCase(request.getName())
                && categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw new DuplicateResourceException("Category", "name", request.getName());
        }

        categoryMapper.updateEntityFromRequest(request, category);
        Category updated = categoryRepository.save(category);

        log.info("Category updated: id={}, name='{}'", updated.getId(), updated.getName());
        return categoryMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));

        // Business rule: cannot delete a category that still has products.
        // This protects referential integrity at the application level and gives a clear error message.
        if (productRepository.existsByCategoryId(id)) {
            throw new BusinessRuleException(
                    "Cannot delete category '" + category.getName() + "' because it has associated products"
            );
        }

        categoryRepository.delete(category);
        log.info("Category deleted: id={}, name='{}'", id, category.getName());
    }
}
