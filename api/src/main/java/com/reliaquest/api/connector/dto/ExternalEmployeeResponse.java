package com.reliaquest.api.connector.dto;

import lombok.Data;

@Data
public class ExternalEmployeeResponse {
    private ExternalEmployee data;
    private String status;
}
