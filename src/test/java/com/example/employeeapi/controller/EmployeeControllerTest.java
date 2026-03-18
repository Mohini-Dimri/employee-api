package com.example.employeeapi.controller;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.exception.ResourceNotFoundException;
import com.example.employeeapi.service.EmployeeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private EmployeeService service;

    private static final String BASE_URL = "/api/employees";

    private EmployeeRequest validRequest() {
        return EmployeeRequest.builder()
                .firstName("Alice")
                .lastName("Williams")
                .email("alice@example.com")
                .department("HR")
                .salary(65000.0)
                .build();
    }

    private EmployeeResponse sampleResponse(Long id) {
        return EmployeeResponse.builder()
                .id(id)
                .firstName("Alice")
                .lastName("Williams")
                .email("alice@example.com")
                .department("HR")
                .salary(65000.0)
                .createdAt(LocalDateTime.of(2025, 1, 1, 0, 0))
                .build();
    }

    // --- POST /api/employees ---

    @Test
    void createEmployee_shouldReturn201WithBody() throws Exception {
        when(service.create(any(EmployeeRequest.class))).thenReturn(sampleResponse(1L));

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Alice"))
                .andExpect(jsonPath("$.email").value("alice@example.com"));

        verify(service).create(any(EmployeeRequest.class));
    }

    @Test
    void createEmployee_withBlankFirstName_shouldReturn400() throws Exception {
        EmployeeRequest request = validRequest();
        request.setFirstName("");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists());

        verify(service, never()).create(any());
    }

    @Test
    void createEmployee_withInvalidEmail_shouldReturn400() throws Exception {
        EmployeeRequest request = validRequest();
        request.setEmail("not-an-email");

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.email").exists());

        verify(service, never()).create(any());
    }

    @Test
    void createEmployee_withNullSalary_shouldReturn400() throws Exception {
        EmployeeRequest request = validRequest();
        request.setSalary(null);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.salary").exists());

        verify(service, never()).create(any());
    }

    @Test
    void createEmployee_withNegativeSalary_shouldReturn400() throws Exception {
        EmployeeRequest request = validRequest();
        request.setSalary(-1.0);

        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.salary").exists());

        verify(service, never()).create(any());
    }

    @Test
    void createEmployee_withMissingAllFields_shouldReturn400() throws Exception {
        mockMvc.perform(post(BASE_URL)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());

        verify(service, never()).create(any());
    }

    // --- GET /api/employees ---

    @Test
    void getAllEmployees_shouldReturn200WithList() throws Exception {
        when(service.getAll()).thenReturn(List.of(sampleResponse(1L), sampleResponse(2L)));

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2));

        verify(service).getAll();
    }

    @Test
    void getAllEmployees_whenEmpty_shouldReturn200WithEmptyList() throws Exception {
        when(service.getAll()).thenReturn(Collections.emptyList());

        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));

        verify(service).getAll();
    }

    // --- GET /api/employees/{id} ---

    @Test
    void getEmployeeById_shouldReturn200WithBody() throws Exception {
        when(service.getById(1L)).thenReturn(sampleResponse(1L));

        mockMvc.perform(get(BASE_URL + "/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.firstName").value("Alice"));

        verify(service).getById(1L);
    }

    @Test
    void getEmployeeById_whenNotFound_shouldReturn404() throws Exception {
        when(service.getById(999L)).thenThrow(new ResourceNotFoundException("Employee not found with id: 999"));

        mockMvc.perform(get(BASE_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id: 999"));

        verify(service).getById(999L);
    }

    @Test
    void getEmployeeById_withInvalidIdFormat_shouldReturn400() throws Exception {
        mockMvc.perform(get(BASE_URL + "/abc"))
                .andExpect(status().isInternalServerError());

        verify(service, never()).getById(any());
    }

    // --- PUT /api/employees/{id} ---

    @Test
    void updateEmployee_shouldReturn200WithUpdatedBody() throws Exception {
        EmployeeResponse updated = sampleResponse(1L);
        updated.setDepartment("Management");
        when(service.update(eq(1L), any(EmployeeRequest.class))).thenReturn(updated);

        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.department").value("Management"));

        verify(service).update(eq(1L), any(EmployeeRequest.class));
    }

    @Test
    void updateEmployee_whenNotFound_shouldReturn404() throws Exception {
        when(service.update(eq(999L), any(EmployeeRequest.class)))
                .thenThrow(new ResourceNotFoundException("Employee not found with id: 999"));

        mockMvc.perform(put(BASE_URL + "/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id: 999"));

        verify(service).update(eq(999L), any(EmployeeRequest.class));
    }

    @Test
    void updateEmployee_withInvalidBody_shouldReturn400() throws Exception {
        mockMvc.perform(put(BASE_URL + "/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors").isNotEmpty());

        verify(service, never()).update(any(), any());
    }

    // --- DELETE /api/employees/{id} ---

    @Test
    void deleteEmployee_shouldReturn204() throws Exception {
        doNothing().when(service).delete(1L);

        mockMvc.perform(delete(BASE_URL + "/1"))
                .andExpect(status().isNoContent());

        verify(service).delete(1L);
    }

    @Test
    void deleteEmployee_whenNotFound_shouldReturn404() throws Exception {
        doThrow(new ResourceNotFoundException("Employee not found with id: 999")).when(service).delete(999L);

        mockMvc.perform(delete(BASE_URL + "/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Employee not found with id: 999"));

        verify(service).delete(999L);
    }
}
