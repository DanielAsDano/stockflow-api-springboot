package com.stockflow.api.mapper;

import com.stockflow.api.dto.request.ProductRequest;
import com.stockflow.api.dto.response.ProductResponse;
import com.stockflow.api.entity.Product;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper for Product entity ↔ DTO conversions.
 *
 * <p>Key decisions:</p>
 * <ul>
 *   <li>{@code category} is ignored in toEntity/update because the service resolves it by ID separately</li>
 *   <li>{@code categoryName} in the response is mapped from {@code category.name} — flattening the relationship</li>
 *   <li>Audit fields (createdAt, updatedAt) and active flag are managed by JPA/service, not the mapper</li>
 * </ul>
 */
@Mapper(componentModel = "spring")
public interface ProductMapper {

    @Mapping(source = "category.name", target = "categoryName")
    ProductResponse toResponse(Product product);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Product toEntity(ProductRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(ProductRequest request, @MappingTarget Product product);
}
