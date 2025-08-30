package com.reliaquest.api.connector;

import com.reliaquest.api.connector.dto.*;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeApiConnectorTest {

    private static MockWebServer mockWebServer;
    private EmployeeApiConnector connector;

    @BeforeAll
    static void beforeAll() throws IOException {
        mockWebServer = new MockWebServer();
        mockWebServer.start();
    }

    @AfterAll
    static void afterAll() throws IOException {
        mockWebServer.shutdown();
    }

    @BeforeEach
    void setUp() {
        String baseUrl = mockWebServer.url("/").toString();

        WebClient webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .build();

        connector = new EmployeeApiConnector(webClient);
    }

    @Test
    void testGetAllEmployees() {
        String mockResponseBody = """
            {
                "data":[
                    {
                        "id":"1",
                        "employee_name":"John Doe",
                        "employee_salary":50000,
                        "employee_age":30,
                        "employee_title":"Developer",
                        "employee_email":"john@example.com"
                    }
                ],
                "status":"Successfully processed request."
            }
            """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader("Content-Type", "application/json"));

        List<ExternalEmployee> employees = connector.getAllEmployees();

        assertNotNull(employees);
        assertEquals(1, employees.size());
        assertEquals("John Doe", employees.get(0).getEmployeeName());
    }

    @Test
    void testGetEmployeeById() {
        String mockResponseBody = """
            {
                "data":{
                    "id":"1",
                    "employee_name":"John Doe",
                    "employee_salary":50000,
                    "employee_age":30,
                    "employee_title":"Developer",
                    "employee_email":"john@example.com"
                },
                "status":"Successfully processed request."
            }
            """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader("Content-Type", "application/json"));

        ExternalEmployee employee = connector.getEmployeeById("1");

        assertNotNull(employee);
        assertEquals("John Doe", employee.getEmployeeName());
        assertEquals("1", employee.getId());
    }

    @Test
    void testCreateEmployee() {
        String mockResponseBody = """
            {
                "data":{
                    "id":"2",
                    "employee_name":"Jane Doe",
                    "employee_salary":60000,
                    "employee_age":28,
                    "employee_title":"Tester",
                    "employee_email":"jane@example.com"
                },
                "status":"Successfully processed request."
            }
            """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader("Content-Type", "application/json"));

        ExternalCreateEmployeeRequest request = new ExternalCreateEmployeeRequest();
        request.setName("Jane Doe");
        request.setSalary(60000);
        request.setAge(28);
        request.setTitle("Tester");

        ExternalEmployee created = connector.createEmployee(request);

        assertNotNull(created);
        assertEquals("Jane Doe", created.getEmployeeName());
        assertEquals(60000, created.getEmployeeSalary());
    }

    @Test
    void testDeleteEmployee() {
        String mockResponseBody = """
            {
                "data": true,
                "status":"Successfully processed request."
            }
            """;

        mockWebServer.enqueue(new MockResponse()
                .setBody(mockResponseBody)
                .addHeader("Content-Type", "application/json"));

        ExternalDeleteEmployeeRequest deleteRequest = new ExternalDeleteEmployeeRequest();
        deleteRequest.setName("Jane Doe");

        Boolean deleted = connector.deleteEmployee(deleteRequest);

        assertTrue(deleted, "Employee should be deleted successfully");
    }

}
