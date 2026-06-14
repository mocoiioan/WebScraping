package com.autobrand.app.dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ItemDto {
    private String productCode;
    private String productName;
    private String unitPrice;
    private String currency;
    private String quantity;
}
