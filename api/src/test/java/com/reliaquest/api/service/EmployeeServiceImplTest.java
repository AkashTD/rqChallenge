package com.reliaquest.api.service;

import com.reliaquest.api.connector.EmployeeApiConnector;
import com.reliaquest.api.connector.dto.ExternalCreateEmployeeRequest;
import com.reliaquest.api.connector.dto.ExternalDeleteEmployeeRequest;
import com.reliaquest.api.connector.dto.ExternalEmployee;
import com.reliaquest.api.dto.EmployeeDto;
import com.reliaquest.api.dto.request.CreateEmployeeRequest;
import com.reliaquest.api.exception.EmployeeApiException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

public class EmployeeServiceImplTest {

    @Mock
    private EmployeeApiConnector connector;

    @InjectMocks
    private EmployeeServiceImpl employeeService;

    private ExternalEmployee employee1;
    private ExternalEmployee employee2;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);

        employee1 = ExternalEmployee.builder()
                .id(UUID.randomUUID().toString())
                .employeeName("Alice")
                .employeeSalary(1000)
                .employeeAge(25)
                .employeeTitle("Developer")
                .employeeEmail("alice@example.com")
                .build();

        employee2 = ExternalEmployee.builder()
                .id(UUID.randomUUID().toString())
                .employeeName("Bob")
                .employeeSalary(2000)
                .employeeAge(30)
                .employeeTitle("Manager")
                .employeeEmail("bob@example.com")
                .build();
    }

    @Test
    void testGetAllEmployees_Success() {
        when(connector.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        List<EmployeeDto> result = employeeService.getAllEmployees();

        assertEquals(2, result.size());
        assertEquals("Alice", result.get(0).getName());
        assertEquals("Bob", result.get(1).getName());
    }

    @Test
    void testGetAllEmployees_Empty_ThrowsException() {
        when(connector.getAllEmployees()).thenReturn(List.of());

        EmployeeApiException ex = assertThrows(EmployeeApiException.class, () -> employeeService.getAllEmployees());
        assertEquals("No employees found", ex.getMessage());
    }

    @Test
    void testGetEmployeesByNameSearch_Found() {
        when(connector.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        List<EmployeeDto> result = employeeService.getEmployeesByNameSearch("ali");

        assertEquals(1, result.size());
        assertEquals("Alice", result.get(0).getName());
    }

    @Test
    void testGetEmployeesByNameSearch_NotFound_ThrowsException() {
        when(connector.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        EmployeeApiException ex = assertThrows(EmployeeApiException.class,
                () -> employeeService.getEmployeesByNameSearch("xyz"));
        assertTrue(ex.getMessage().contains("No employees found matching"));
    }

    @Test
    void testGetEmployeeById_Found() {
        when(connector.getEmployeeById(employee1.getId())).thenReturn(employee1);

        EmployeeDto result = employeeService.getEmployeeById(employee1.getId());

        assertEquals("Alice", result.getName());
    }

    @Test
    void testGetEmployeeById_NotFound_ThrowsException() {
        when(connector.getEmployeeById("123")).thenReturn(null);

        EmployeeApiException ex = assertThrows(EmployeeApiException.class,
                () -> employeeService.getEmployeeById("123"));
        assertTrue(ex.getMessage().contains("Employee not found"));
    }

    @Test
    void testGetHighestSalaryOfEmployees() {
        when(connector.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        Integer maxSalary = employeeService.getHighestSalaryOfEmployees();

        assertEquals(2000, maxSalary);
    }

    @Test
    void testGetTopTenHighestEarningEmployeeNames() {
        when(connector.getAllEmployees()).thenReturn(List.of(employee1, employee2));

        List<String> topNames = employeeService.getTopTenHighestEarningEmployeeNames();

        assertEquals(2, topNames.size());
        assertEquals("Bob", topNames.get(0)); // highest salary first
    }

    @Test
    void testCreateEmployee_Success() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name("Charlie")
                .salary(1500)
                .age(28)
                .title("Tester")
                .build();

        ExternalEmployee createdExternal = ExternalEmployee.builder()
                .id(UUID.randomUUID().toString())
                .employeeName("Charlie")
                .employeeSalary(1500)
                .employeeAge(28)
                .employeeTitle("Tester")
                .employeeEmail("charlie@example.com")
                .build();

        when(connector.createEmployee(any(ExternalCreateEmployeeRequest.class))).thenReturn(createdExternal);

        EmployeeDto result = employeeService.createEmployee(request);

        assertEquals("Charlie", result.getName());
        assertEquals(1500, result.getSalary());
    }

    @Test
    void testCreateEmployee_InvalidName_ThrowsException() {
        CreateEmployeeRequest request = CreateEmployeeRequest.builder()
                .name(" ")
                .salary(1500)
                .age(28)
                .title("Tester")
                .build();

        EmployeeApiException ex = assertThrows(EmployeeApiException.class,
                () -> employeeService.createEmployee(request));
        assertTrue(ex.getMessage().contains("Employee name cannot be blank"));
    }

    @Test
    void testDeleteEmployeeById_Success() {
        when(connector.getEmployeeById(employee1.getId())).thenReturn(employee1);
        when(connector.deleteEmployee(any(ExternalDeleteEmployeeRequest.class))).thenReturn(true);

        String deletedId = employeeService.deleteEmployeeById(employee1.getId());

        assertEquals(employee1.getId(), deletedId);
    }

    @Test
    void testDeleteEmployeeById_Failure_ThrowsException() {
        when(connector.getEmployeeById(employee1.getId())).thenReturn(employee1);
        when(connector.deleteEmployee(any(ExternalDeleteEmployeeRequest.class))).thenReturn(false);

        EmployeeApiException ex = assertThrows(EmployeeApiException.class,
                () -> employeeService.deleteEmployeeById(employee1.getId()));
        assertTrue(ex.getMessage().contains("Employee not found or could not be deleted"));
    }


}
