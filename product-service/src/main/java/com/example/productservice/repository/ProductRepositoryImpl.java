package com.example.productservice.repository;

import com.example.productservice.dto.ProductResponseDto;
import com.example.productservice.dto.ProductSearchDto;
import com.example.productservice.dto.QProductResponseDto;
import com.example.productservice.entity.Product;
import com.example.productservice.entity.QProduct;
import com.querydsl.core.QueryResults;
import com.querydsl.core.types.dsl.BooleanExpression;
import com.querydsl.jpa.impl.JPAQuery;
import com.querydsl.jpa.impl.JPAQueryFactory;
import jakarta.persistence.EntityManager;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.support.PageableExecutionUtils;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;

@Repository
public class ProductRepositoryImpl implements ProductRepositoryCustom {

    private final JPAQueryFactory queryFactory;

    public ProductRepositoryImpl(EntityManager em) {
        this.queryFactory = new JPAQueryFactory(em);
    }

    @Override
    public Page<ProductResponseDto> searchProducts(ProductSearchDto searchDto, Pageable pageable) {
        QProduct product = QProduct.product;

        QueryResults<ProductResponseDto> results = queryFactory.select(
                        new QProductResponseDto(
                                product.id, product.name,
                                product.price, product.quantity
                        )
                )
                .from(product)
                .where(containsName(searchDto.getName()),
                        minPriceCondition(searchDto.getMinPrice()),
                        maxPriceCondition(searchDto.getMaxPrice()),
                        minQuantityCondition(searchDto.getMinQuantity()),
                        maxQuantityCondition(searchDto.getMaxQuantity()))
                .offset(pageable.getOffset())
                .limit(pageable.getPageSize())
                .fetchResults();

        List<ProductResponseDto> content = results.getResults();
        long total = results.getTotal();

        return new PageImpl<>(content, pageable, total);
    }

    private BooleanExpression containsName(String name) {
        QProduct product = QProduct.product;
        if (StringUtils.isEmpty(name)) {
            return null;
        }

        return product.name.contains(name);
    }

    private BooleanExpression minPriceCondition(Integer minPrice) {
        if (minPrice != null && minPrice > 0) {
            return QProduct.product.price.goe(minPrice);
        }
        return null;
    }

    private BooleanExpression maxPriceCondition(Integer maxPrice) {
        if (maxPrice != null && maxPrice > 0) {
            return QProduct.product.price.loe(maxPrice);
        }
        return null;
    }

    private BooleanExpression minQuantityCondition(Integer minQuantity) {
        if (minQuantity != null && minQuantity > 0) {
            return QProduct.product.quantity.goe(minQuantity);
        }
        return null;
    }

    private BooleanExpression maxQuantityCondition(Integer maxQuantity) {
        if (maxQuantity != null && maxQuantity > 0) {
            return QProduct.product.quantity.loe(maxQuantity);
        }
        return null;
    }

}
