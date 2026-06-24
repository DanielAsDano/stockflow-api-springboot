package com.stockflow.api.service.impl;

import com.stockflow.api.dto.request.ProductRequest;
import com.stockflow.api.dto.response.ProductResponse;
import com.stockflow.api.entity.Category;
import com.stockflow.api.entity.Product;
import com.stockflow.api.exception.DuplicateResourceException;
import com.stockflow.api.exception.ResourceNotFoundException;
import com.stockflow.api.mapper.ProductMapper;
import com.stockflow.api.repository.CategoryRepository;
import com.stockflow.api.repository.ProductRepository;
import com.stockflow.api.service.ProductService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductMapper productMapper;

    @Override
    @Transactional
    public ProductResponse create(ProductRequest request) {
        if (productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "sku", request.getSku());
        }

        // Resolve the category by ID — the mapper intentionally ignores the category field
        // because mapping a Long to a JPA entity requires a DB lookup that belongs in the service layer.
        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        Product product = productMapper.toEntity(request);
        product.setCategory(category);
        product.setActive(true);

        Product saved = productRepository.save(product);

        log.info("Product created: id={}, sku='{}', name='{}'", saved.getId(), saved.getSku(), saved.getName());
        return productMapper.toResponse(saved);
    }

    @Override
    public Page<ProductResponse> findAll(Pageable pageable) {
        // Only return active products — soft-deleted products are invisible to the catalog.
        return productRepository.findByActiveTrue(pageable)
                .map(productMapper::toResponse);
    }

    @Override
    public ProductResponse findById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));
        return productMapper.toResponse(product);
    }

    @Override
    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        // Only check for duplicate SKU if the SKU actually changed
        if (!product.getSku().equals(request.getSku())
                && productRepository.existsBySku(request.getSku())) {
            throw new DuplicateResourceException("Product", "sku", request.getSku());
        }

        Category category = categoryRepository.findById(request.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", request.getCategoryId()));

        productMapper.updateEntityFromRequest(request, product);
        product.setCategory(category);

        Product updated = productRepository.save(product);

        log.info("Product updated: id={}, sku='{}'", updated.getId(), updated.getSku());
        return productMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product", id));

        // Soft delete: mark as inactive instead of physically removing.
        // Products may be referenced by historical orders (Phase 3), so physical deletion
        // would break referential integrity or require cascade rules we don't want.
        product.setActive(false);
        productRepository.save(product);

        log.info("Product soft-deleted: id={}, sku='{}'", id, product.getSku());
    }
}
