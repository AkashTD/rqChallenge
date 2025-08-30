package com.reliaquest.api.connector.dto;

import java.util.List;
import lombok.Data;

@Data
public class ExternalEmployeeListResponse {
    private List<ExternalEmployee> data;
    private String status;
}
