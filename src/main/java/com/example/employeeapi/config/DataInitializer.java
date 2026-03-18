package com.example.employeeapi.config;

import com.example.employeeapi.entity.Employee;
import com.example.employeeapi.repository.EmployeeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final EmployeeRepository repository;

    @Override
    public void run(String... args) {
        if (repository.count() == 0) {
            repository.saveAll(List.of(
                    Employee.builder().firstName("John").lastName("Doe")
                            .email("john.doe@example.com").department("Engineering").salary(75000.0).build(),
                    Employee.builder().firstName("Jane").lastName("Smith")
                            .email("jane.smith@example.com").department("Marketing").salary(68000.0).build(),
                    Employee.builder().firstName("Bob").lastName("Johnson")
                            .email("bob.johnson@example.com").department("Finance").salary(72000.0).build()
            ));
            log.info("Sample employee data initialized");
        }
    }
}
