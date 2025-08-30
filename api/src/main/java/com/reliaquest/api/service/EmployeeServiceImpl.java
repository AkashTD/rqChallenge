package com.reliaquest.api.service;

import com.reliaquest.api.connector.EmployeeApiConnector;
import com.reliaquest.api.connector.dto.ExternalCreateEmployeeRequest;
import com.reliaquest.api.connector.dto.ExternalDeleteEmployeeRequest;
import com.reliaquest.api.connector.dto.ExternalEmployee;
import com.reliaquest.api.dto.EmployeeDto;
import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeApiException;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeApiConnector connector;

    @Override
    public List<EmployeeDto> getAllEmployees() {
        List<ExternalEmployee> employees = connector.getAllEmployees();
        if (employees.isEmpty()) {
            log.warn("No employees found");
            throw new EmployeeApiException("No employees found");
        }
        return employees.stream().map(this::externalEmployeeToEmployeeDto).collect(Collectors.toList());
    }

    @Override
    public List<EmployeeDto> getEmployeesByNameSearch(String searchString) {
        List<EmployeeDto> filtered = connector.getAllEmployees().stream()
                .filter(e -> e.getEmployeeName().toLowerCase().contains(searchString.toLowerCase()))
                .map(this::externalEmployeeToEmployeeDto)
                .collect(Collectors.toList());

        if (filtered.isEmpty()) {
            log.warn("No employees found for search string: {}", searchString);
            throw new EmployeeApiException("No employees found matching: " + searchString);
        }
        return filtered;
    }

    @Override
    public EmployeeDto getEmployeeById(String id) {
        ExternalEmployee externalEmployee = connector.getEmployeeById(id);
        if (externalEmployee == null) {
            log.warn("Employee not found with id: {}", id);
            throw new EmployeeApiException("Employee not found with id: " + id);
        }
        return externalEmployeeToEmployeeDto(externalEmployee);
    }

    @Override
    public Integer getHighestSalaryOfEmployees() {
        List<ExternalEmployee> employees = connector.getAllEmployees();
        if (employees.isEmpty()) {
            log.warn("No employees found for salary calculation");
            throw new EmployeeApiException("No employees found");
        }
        return employees.stream()
                .map(ExternalEmployee::getEmployeeSalary)
                .max(Integer::compare)
                .orElse(0);
    }

    @Override
    public List<String> getTopTenHighestEarningEmployeeNames() {
        List<ExternalEmployee> employees = connector.getAllEmployees();
        if (employees.isEmpty()) {
            log.warn("No employees found for top earners");
            throw new EmployeeApiException("No employees found");
        }
        return employees.stream()
                .sorted(Comparator.comparing(ExternalEmployee::getEmployeeSalary)
                        .reversed())
                .limit(10)
                .map(ExternalEmployee::getEmployeeName)
                .collect(Collectors.toList());
    }

    @Override
    public EmployeeDto createEmployee(CreateEmployeeRequest createEmployeeRequest) {
        if (createEmployeeRequest.getName() == null
                || createEmployeeRequest.getName().isBlank()) {
            throw new EmployeeApiException("Employee name cannot be blank");
        }
        ExternalEmployee created = connector.createEmployee(toCreateRequest(createEmployeeRequest));
        return externalEmployeeToEmployeeDto(created);
    }

    @Override
    public String deleteEmployeeById(String id) {
        EmployeeDto employeeDto = getEmployeeById(id);
        String employeeName = employeeDto.getName();
        ExternalDeleteEmployeeRequest externalDeleteEmployeeRequest = new ExternalDeleteEmployeeRequest(employeeName);
        boolean deleted = connector.deleteEmployee(externalDeleteEmployeeRequest);
        if (!deleted) {
            log.warn("Employee not found or could not be deleted: {}", id);
            throw new EmployeeApiException("Employee not found or could not be deleted: " + id);
        }
        return id;
    }

    private EmployeeDto externalEmployeeToEmployeeDto(ExternalEmployee externalEmployee) {
        return EmployeeDto.builder()
                .id(externalEmployee.getId())
                .name(externalEmployee.getEmployeeName())
                .salary(externalEmployee.getEmployeeSalary())
                .age(externalEmployee.getEmployeeAge())
                .title(externalEmployee.getEmployeeTitle())
                .email(externalEmployee.getEmployeeEmail())
                .build();
    }

    private ExternalCreateEmployeeRequest toCreateRequest(CreateEmployeeRequest createEmployeeRequest) {
        return ExternalCreateEmployeeRequest.builder()
                .name(createEmployeeRequest.getName())
                .salary(createEmployeeRequest.getSalary())
                .age(createEmployeeRequest.getAge())
                .title(createEmployeeRequest.getTitle())
                .build();
    }
}
