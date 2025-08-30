package com.reliaquest.api.controller;

import com.reliaquest.api.dto.EmployeeDto;
import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.Mockito.when;

class IEmployeeControllerImplTest {

    @Mock
    private EmployeeService employeeService;

    @InjectMocks
    private IEmployeeControllerImpl controller;

    private EmployeeDto sampleEmployee;

    @BeforeEach
    void setup() {
        MockitoAnnotations.openMocks(this);
        sampleEmployee = new EmployeeDto();
        sampleEmployee.setId("1");
        sampleEmployee.setName("John Doe");
        sampleEmployee.setSalary(1000);
        sampleEmployee.setAge(30);
        sampleEmployee.setTitle("Developer");
        sampleEmployee.setEmail("john@example.com");
    }

    @Test
    void testGetAllEmployees_withData() {
        when(employeeService.getAllEmployees()).thenReturn(Collections.singletonList(sampleEmployee));
        ResponseEntity<List<EmployeeDto>> response = controller.getAllEmployees();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, Objects.requireNonNull(response.getBody()).size());
    }

    @Test
    void testGetAllEmployees_noData() {
        when(employeeService.getAllEmployees()).thenReturn(Collections.emptyList());
        ResponseEntity<List<EmployeeDto>> response = controller.getAllEmployees();
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void testGetEmployeesByNameSearch_withData() {
        when(employeeService.getEmployeesByNameSearch("John")).thenReturn(Arrays.asList(sampleEmployee));
        ResponseEntity<List<EmployeeDto>> response = controller.getEmployeesByNameSearch("John");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
    }

    @Test
    void testGetEmployeesByNameSearch_noData() {
        when(employeeService.getEmployeesByNameSearch("Unknown")).thenReturn(Collections.emptyList());
        ResponseEntity<List<EmployeeDto>> response = controller.getEmployeesByNameSearch("Unknown");
        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void testGetEmployeeById_found() {
        when(employeeService.getEmployeeById("1")).thenReturn(sampleEmployee);
        ResponseEntity<EmployeeDto> response = controller.getEmployeeById("1");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("John Doe", Objects.requireNonNull(response.getBody()).getName());
    }

    @Test
    void testGetEmployeeById_notFound() {
        when(employeeService.getEmployeeById("2")).thenReturn(null);
        ResponseEntity<EmployeeDto> response = controller.getEmployeeById("2");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        when(employeeService.getHighestSalaryOfEmployees()).thenReturn(5000);
        ResponseEntity<Integer> response = controller.getHighestSalaryOfEmployees();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5000, response.getBody());
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        List<String> names = Arrays.asList("John", "Jane");
        when(employeeService.getTopTenHighestEarningEmployeeNames()).thenReturn(names);
        ResponseEntity<List<String>> response = controller.getTopTenHighestEarningEmployeeNames();
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2, Objects.requireNonNull(response.getBody()).size());
    }

    @Test
    void testCreateEmployee() {
        CreateEmployeeRequest request = new CreateEmployeeRequest();
        request.setName("Alice");
        request.setSalary(3000);
        request.setAge(28);
        request.setTitle("QA");

        EmployeeDto created = new EmployeeDto();
        created.setId("3");
        created.setName("Alice");
        created.setSalary(3000);
        created.setAge(28);
        created.setTitle("QA");

        when(employeeService.createEmployee(request)).thenReturn(created);

        ResponseEntity<EmployeeDto> response = controller.createEmployee(request);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("Alice", response.getBody().getName());
    }

    @Test
    void testDeleteEmployeeById_found() {
        when(employeeService.deleteEmployeeById("1")).thenReturn("1");
        ResponseEntity<String> response = controller.deleteEmployeeById("1");
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("1", response.getBody());
    }

    @Test
    void testDeleteEmployeeById_notFound() {
        when(employeeService.deleteEmployeeById("2")).thenReturn(null);
        ResponseEntity<String> response = controller.deleteEmployeeById("2");
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNull(response.getBody());
    }

}
