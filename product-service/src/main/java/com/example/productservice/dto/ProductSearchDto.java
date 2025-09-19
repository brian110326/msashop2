package com.example.productservice.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProductSearchDto {

    private String name;
    private Integer minPrice;
    private Integer maxPrice;
    private Integer minQuantity;
    private Integer maxQuantity;

}
