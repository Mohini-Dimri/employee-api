package com.example.employeeapi.service;

import com.example.employeeapi.dto.EmployeeRequest;
import com.example.employeeapi.dto.EmployeeResponse;
import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.exception.DuplicateResourceException;
import com.example.employeeapi.exception.ResourceNotFoundException;
import com.example.employeeapi.repository.EmployeeRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository repository;

    @InjectMocks
    private EmployeeService service;

    private static final LocalDateTime NOW = LocalDateTime.of(2025, 1, 1, 0, 0);

    private EmployeeRequest validRequest() {
        return EmployeeRequest.builder()
                .firstName("Alice")
                .lastName("Williams")
                .email("alice@example.com")
                .department("HR")
                .salary(65000.0)
                .build();
    }

    private Employee savedEmployee(Long id) {
        return Employee.builder()
                .id(id)
                .firstName("Alice")
                .lastName("Williams")
                .email("alice@example.com")
                .department("HR")
                .salary(65000.0)
                .createdAt(NOW)
                .build();
    }

    // --- create ---

    @Test
    void create_shouldReturnResponse_whenEmailIsUnique() {
        when(repository.existsByEmail("alice@example.com")).thenReturn(false);
        when(repository.save(any(Employee.class))).thenReturn(savedEmployee(1L));

        EmployeeResponse response = service.create(validRequest());

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Alice");
        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        assertThat(response.getDepartment()).isEqualTo("HR");
        assertThat(response.getSalary()).isEqualTo(65000.0);
        assertThat(response.getCreatedAt()).isEqualTo(NOW);
        verify(repository).save(any(Employee.class));
    }

    @Test
    void create_shouldThrowDuplicateResourceException_whenEmailExists() {
        when(repository.existsByEmail("alice@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.create(validRequest()))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists: alice@example.com");

        verify(repository, never()).save(any());
    }

    // --- getAll ---

    @Test
    void getAll_shouldReturnListOfResponses() {
        when(repository.findAll()).thenReturn(List.of(savedEmployee(1L), savedEmployee(2L)));

        List<EmployeeResponse> result = service.getAll();

        assertThat(result).hasSize(2);
        assertThat(result.get(0).getId()).isEqualTo(1L);
        assertThat(result.get(1).getId()).isEqualTo(2L);
    }

    @Test
    void getAll_shouldReturnEmptyList_whenNoEmployees() {
        when(repository.findAll()).thenReturn(Collections.emptyList());

        List<EmployeeResponse> result = service.getAll();

        assertThat(result).isEmpty();
    }

    // --- getById ---

    @Test
    void getById_shouldReturnResponse_whenEmployeeExists() {
        when(repository.findById(1L)).thenReturn(Optional.of(savedEmployee(1L)));

        EmployeeResponse response = service.getById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getFirstName()).isEqualTo("Alice");
    }

    @Test
    void getById_shouldThrowResourceNotFoundException_whenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id: 999");
    }

    // --- update ---

    @Test
    void update_shouldReturnUpdatedResponse_whenEmployeeExists() {
        Employee existing = savedEmployee(1L);
        EmployeeRequest updateReq = EmployeeRequest.builder()
                .firstName("Bob")
                .lastName("Smith")
                .email("alice@example.com")
                .department("Engineering")
                .salary(80000.0)
                .build();
        Employee updated = Employee.builder()
                .id(1L)
                .firstName("Bob")
                .lastName("Smith")
                .email("alice@example.com")
                .department("Engineering")
                .salary(80000.0)
                .createdAt(NOW)
                .build();

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Employee.class))).thenReturn(updated);

        EmployeeResponse response = service.update(1L, updateReq);

        assertThat(response.getFirstName()).isEqualTo("Bob");
        assertThat(response.getDepartment()).isEqualTo("Engineering");
        assertThat(response.getSalary()).isEqualTo(80000.0);
        verify(repository).save(any(Employee.class));
    }

    @Test
    void update_shouldThrowResourceNotFoundException_whenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(999L, validRequest()))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id: 999");

        verify(repository, never()).save(any());
    }

    @Test
    void update_shouldThrowDuplicateResourceException_whenNewEmailAlreadyExists() {
        Employee existing = savedEmployee(1L);
        EmployeeRequest updateReq = validRequest();
        updateReq.setEmail("taken@example.com");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsByEmail("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> service.update(1L, updateReq))
                .isInstanceOf(DuplicateResourceException.class)
                .hasMessage("Email already exists: taken@example.com");

        verify(repository, never()).save(any());
    }

    @Test
    void update_shouldAllowSameEmail_whenEmailUnchanged() {
        Employee existing = savedEmployee(1L);
        EmployeeRequest updateReq = validRequest(); // same email as existing

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.save(any(Employee.class))).thenReturn(existing);

        EmployeeResponse response = service.update(1L, updateReq);

        assertThat(response.getEmail()).isEqualTo("alice@example.com");
        verify(repository, never()).existsByEmail(anyString());
        verify(repository).save(any(Employee.class));
    }

    // --- delete ---

    @Test
    void delete_shouldSucceed_whenEmployeeExists() {
        when(repository.existsById(1L)).thenReturn(true);

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void delete_shouldThrowResourceNotFoundException_whenNotFound() {
        when(repository.existsById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Employee not found with id: 999");

        verify(repository, never()).deleteById(any());
    }
}
