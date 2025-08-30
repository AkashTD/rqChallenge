package com.reliaquest.api.controller;

import com.reliaquest.api.dto.EmployeeDto;
import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.service.EmployeeService;
import java.util.List;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequiredArgsConstructor
public class IEmployeeControllerImpl implements IEmployeeController<EmployeeDto, CreateEmployeeRequest> {

    private final EmployeeService employeeService;

    @Override
    public ResponseEntity<List<EmployeeDto>> getAllEmployees() {
        List<EmployeeDto> employees = employeeService.getAllEmployees();
        if (employees.isEmpty()) {
            log.info("No employees found");
            return ResponseEntity.noContent().build(); // 204 No Content
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<List<EmployeeDto>> getEmployeesByNameSearch(String searchString) {
        List<EmployeeDto> employees = employeeService.getEmployeesByNameSearch(searchString);
        if (employees.isEmpty()) {
            log.info("No employees found matching search: {}", searchString);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<EmployeeDto> getEmployeeById(String id) {
        EmployeeDto employee = employeeService.getEmployeeById(id);
        if (employee == null) {
            log.info("Employee not found with id: {}", id);
            return ResponseEntity.notFound().build(); // 404 Not Found
        }
        return ResponseEntity.ok(employee);
    }

    @Override
    public ResponseEntity<Integer> getHighestSalaryOfEmployees() {
        Integer employees = employeeService.getHighestSalaryOfEmployees();

        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<List<String>> getTopTenHighestEarningEmployeeNames() {
        List<String> employees = employeeService.getTopTenHighestEarningEmployeeNames();
        return ResponseEntity.ok(employees);
    }

    @Override
    public ResponseEntity<EmployeeDto> createEmployee(@Valid CreateEmployeeRequest createEmployeeRequest) {
        EmployeeDto created = employeeService.createEmployee(createEmployeeRequest);
        return ResponseEntity.status(HttpStatus.CREATED).body(created); // 201 Created
    }

    @Override
    public ResponseEntity<String> deleteEmployeeById(String id) {
        String deletedId = employeeService.deleteEmployeeById(id);
        if (deletedId == null) {
            log.info("Employee not found for deletion: {}", id);
            return ResponseEntity.notFound().build(); // 404 Not Found
        }
        return ResponseEntity.ok(deletedId);
    }
}
