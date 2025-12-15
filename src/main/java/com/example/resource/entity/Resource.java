package com.example.resource.entity;

import com.example.resource.genericsearcher.conf.SearchField;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Resource {
    @Id
    private String id;

    @SearchField
    private String name;

    @SearchField
    private String type;

    @SearchField
    private Boolean available;

    @SearchField(allowCompare = true)
    private Integer volatility;
}
