package com.example.employeemanagement;

import com.example.employeemanagement.entity.UserAccount;
import com.example.employeemanagement.repository.EmployeeRepository;
import com.example.employeemanagement.repository.UserAccountRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.UUID;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class EmployeeApiIntegrationTest {

    private static final String VALID_EMPLOYEE = """
            {
              "name": "Jane Doe",
              "email": "jane.doe@example.com",
              "mobileNumber": "1234567890",
              "department": "Engineering",
              "designation": "Developer",
              "salary": 75000.00,
              "joiningDate": "2020-01-15",
              "status": "ACTIVE"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private UserAccountRepository userAccountRepository;

    @Autowired
    private ObjectMapper objectMapper;

    private String adminToken;

    @BeforeEach
    void clearEmployees() throws Exception {
        employeeRepository.deleteAll();
        adminToken = login("test-admin", "test-admin-password-12345");
    }

    @Test
    void exposesAuthenticationEndpointsInOpenApiDocumentation() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.info.title").value("Employee Management API"))
                .andExpect(jsonPath("$.paths['/api/auth/register'].post.summary").value("Register a user account"))
                .andExpect(jsonPath("$.paths['/api/auth/login'].post.summary").value("Log in and obtain a JWT"));
    }

    @Test
    void supportsEmployeeCrudSearchAndFiltering() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.email").value("jane.doe@example.com"));

        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.totalElements").value(1));
        mockMvc.perform(get("/api/employees/search").header("Authorization", "Bearer " + adminToken)
                        .param("name", "jane"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/employees/department/Engineering")
                        .header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer " + adminToken)
                        .param("status", "ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)));
        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer " + adminToken)
                        .param("status", "UNKNOWN"))
                .andExpect(status().isBadRequest());

        Long id = employeeRepository.findAll().get(0).getId();
        mockMvc.perform(get("/api/employees/{id}", id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Jane Doe"));

        String updatedEmployee = VALID_EMPLOYEE.replace("Engineering", "Product")
                .replace("Developer", "Product Engineer");
        mockMvc.perform(put("/api/employees/{id}", id)
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(updatedEmployee))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.department").value("Product"));

        mockMvc.perform(delete("/api/employees/{id}", id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNoContent());
        mockMvc.perform(get("/api/employees/{id}", id).header("Authorization", "Bearer " + adminToken))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee with ID " + id + " was not found"));
    }

    @Test
    void acceptsFormattedMobileNumbersAndStoresCanonicalValue() throws Exception {
        String formattedEmployee = VALID_EMPLOYEE.replace("1234567890", "+91 (98765) 43210");

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(formattedEmployee))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.mobileNumber").value("+919876543210"));
    }

    @Test
    void rejectsDuplicateEmailsAndInvalidEmployeeFields() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE.replace("jane.doe@example.com", "JANE.DOE@example.com")))
                .andExpect(status().isConflict());

        String invalidEmployee = VALID_EMPLOYEE
                .replace("1234567890", "123")
                .replace("75000.00", "0");
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidEmployee))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.mobileNumber").exists())
                .andExpect(jsonPath("$.fieldErrors.salary").exists());
    }

    @Test
    void requiresAuthenticationAndEnforcesUserRole() throws Exception {
        mockMvc.perform(get("/api/employees"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Authentication is required"));
        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isUnauthorized());

        String username = "reader-" + UUID.randomUUID();
        String registration = """
                {"username":"%s","password":"reader-password-123"}
                """.formatted(username);
        MvcResult result = mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registration))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.role").value("USER"))
                .andReturn();
        String userToken = objectMapper.readTree(result.getResponse().getContentAsString())
                .get("accessToken").asText();

        UserAccount account = userAccountRepository.findByUsernameIgnoreCase(username).orElseThrow();
        org.junit.jupiter.api.Assertions.assertNotEquals("reader-password-123", account.getPassword());

        mockMvc.perform(get("/api/employees").header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk());
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + userToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.message").value("You do not have permission to perform this action"));

        String validLogin = """
                {"username":"%s","password":"reader-password-123"}
                """.formatted(username);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validLogin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("USER"));
        String invalidLogin = """
                {"username":"%s","password":"incorrect-password"}
                """.formatted(username);
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidLogin))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void paginatesAndSortsEmployeeResults() throws Exception {
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_EMPLOYEE.replace("jane.doe@example.com", "alex.doe@example.com")
                                .replace("Jane Doe", "Alex Doe")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "name,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].name").value("Jane Doe"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(2))
                .andExpect(jsonPath("$.last").value(false));

        mockMvc.perform(get("/api/employees")
                        .header("Authorization", "Bearer " + adminToken)
                        .param("size", "101"))
                .andExpect(status().isBadRequest());
    }

    private String login(String username, String password) throws Exception {
        String loginRequest = """
                {"username":"%s","password":"%s"}
                """.formatted(username, password);
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(loginRequest))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("accessToken").asText();
    }
}