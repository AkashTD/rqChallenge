package com.reliaquest.api.service;

import com.reliaquest.api.dto.EmployeeDto;
import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import java.util.List;

public interface EmployeeService {

    List<EmployeeDto> getAllEmployees();

    List<EmployeeDto> getEmployeesByNameSearch(String searchString);

    EmployeeDto getEmployeeById(String id);

    Integer getHighestSalaryOfEmployees();

    List<String> getTopTenHighestEarningEmployeeNames();

    EmployeeDto createEmployee(CreateEmployeeRequest createEmployeeRequest);

    String deleteEmployeeById(String id);
}
