package com.stockflow.api.mapper;

import com.stockflow.api.dto.request.CategoryRequest;
import com.stockflow.api.dto.response.CategoryResponse;
import com.stockflow.api.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

/**
 * MapStruct mapper for Category entity ↔ DTO conversions.
 * Generated at compile time — no reflection overhead at runtime.
 */
@Mapper(componentModel = "spring")
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    Category toEntity(CategoryRequest request);

    void updateEntityFromRequest(CategoryRequest request, @MappingTarget Category category);
}
