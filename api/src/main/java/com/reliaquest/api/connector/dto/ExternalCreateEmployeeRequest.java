package com.reliaquest.api.connector.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Builder
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExternalCreateEmployeeRequest {
    private String name;
    private Integer salary;
    private Integer age;
    private String title;
}
