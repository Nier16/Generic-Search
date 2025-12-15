package com.example.resource.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ResourceUpdateDto {
    private String name;

    private String type;

    private Boolean available;

    private Integer volatility;
}
