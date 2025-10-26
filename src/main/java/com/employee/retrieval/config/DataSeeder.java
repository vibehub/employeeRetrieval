package com.employee.retrieval.config;


import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;

import com.employee.retrieval.repository.Department;
import com.employee.retrieval.repository.Employee;
import com.employee.retrieval.repository.EmployeeProject;
import com.employee.retrieval.repository.PerformanceReview;
import com.employee.retrieval.repository.Project;

@Configuration
public class DataSeeder {

    private static final Logger log = LoggerFactory.getLogger(DataSeeder.class);

    @Bean
    CommandLineRunner seedData(MongoTemplate mongoTemplate) {
        return args -> {
            boolean hasDepartments = mongoTemplate.count(new Query(), Department.class) > 0;
            boolean hasProjects = mongoTemplate.count(new Query(), Project.class) > 0;
            boolean hasEmployees = mongoTemplate.count(new Query(), Employee.class) > 0;
            boolean hasEmployeeProjects = mongoTemplate.count(new Query(), EmployeeProject.class) > 0;
            boolean hasReviews = mongoTemplate.count(new Query(), PerformanceReview.class) > 0;

            if (hasDepartments && hasProjects && hasEmployees && hasEmployeeProjects && hasReviews) {
                log.info("Sample data already present. Skipping seeding.");
                return;
            }

            log.info("Seeding sample EPMS data...");

            // Departments
            List<Department> departments = List.of(
                    new Department("D001", "Engineering", 1_500_000d),
                    new Department("D002", "Sales", 800_000d),
                    new Department("D003", "Human Resources", 400_000d)
            );
            if (!hasDepartments) {
                mongoTemplate.insertAll(departments);
                log.info("Inserted departments: {}", departments.size());
            }

            // Projects
            List<Project> projects = List.of(
                    new Project("P001", "Alpha", LocalDate.parse("2024-04-01"), LocalDate.parse("2025-03-31"), "D001"),
                    new Project("P002", "Beta", LocalDate.parse("2024-06-01"), LocalDate.parse("2025-05-31"), "D001"),
                    new Project("P003", "Orion", LocalDate.parse("2024-07-15"), LocalDate.parse("2025-07-15"), "D002")
            );
            if (!hasProjects) {
                mongoTemplate.insertAll(projects);
                log.info("Inserted projects: {}", projects.size());
            }

            // Employees
            List<Employee> employees = List.of(
                    new Employee("E001", "Alice Johnson", "alice.johnson@epms.com", "D001",
                            LocalDate.parse("2021-02-15"), 90_000d, "E003"),
                    new Employee("E002", "Bob Smith", "bob.smith@epms.com", "D001",
                            LocalDate.parse("2022-06-01"), 78_000d, "E003"),
                    new Employee("E003", "Carol White", "carol.white@epms.com", "D001",
                            LocalDate.parse("2019-01-10"), 120_000d, null),
                    new Employee("E004", "David Lee", "david.lee@epms.com", "D002",
                            LocalDate.parse("2020-09-20"), 85_000d, null),
                    new Employee("E005", "Emma Brown", "emma.brown@epms.com", "D003",
                            LocalDate.parse("2023-01-10"), 65_000d, null)
            );
            if (!hasEmployees) {
                mongoTemplate.insertAll(employees);
                log.info("Inserted employees: {}", employees.size());
            }

            // Employee-Projects
            List<EmployeeProject> employeeProjects = List.of(
                    new EmployeeProject("EP001", "E001", "P001", LocalDate.parse("2024-04-02"), "Backend Developer"),
                    new EmployeeProject("EP002", "E002", "P001", LocalDate.parse("2024-04-05"), "Frontend Developer"),
                    new EmployeeProject("EP003", "E002", "P002", LocalDate.parse("2024-06-10"), "API Integrator"),
                    new EmployeeProject("EP004", "E003", "P001", LocalDate.parse("2024-04-01"), "Engineering Manager"),
                    new EmployeeProject("EP005", "E004", "P003", LocalDate.parse("2024-07-20"), "Sales Lead")
            );
            if (!hasEmployeeProjects) {
                mongoTemplate.insertAll(employeeProjects);
                log.info("Inserted employee_projects: {}", employeeProjects.size());
            }

            // Performance Reviews
            List<PerformanceReview> reviews = List.of(
                    new PerformanceReview("R001", "E001", LocalDate.parse("2025-01-15"), 88, "Excellent performance in backend optimization"),
                    new PerformanceReview("R002", "E001", LocalDate.parse("2024-07-15"), 80, "Strong technical contribution"),
                    new PerformanceReview("R003", "E002", LocalDate.parse("2025-01-15"), 75, "Good UI improvements, needs faster delivery"),
                    new PerformanceReview("R004", "E002", LocalDate.parse("2024-07-15"), 82, "Solid work under deadlines"),
                    new PerformanceReview("R005", "E003", LocalDate.parse("2025-01-15"), 91, "Exceptional leadership and mentoring"),
                    new PerformanceReview("R006", "E004", LocalDate.parse("2025-01-15"), 79, "Met targets for Q4"),
                    new PerformanceReview("R007", "E005", LocalDate.parse("2025-01-15"), 83, "Positive attitude, good coordination")
            );
            if (!hasReviews) {
                mongoTemplate.insertAll(reviews);
                log.info("Inserted performance_reviews: {}", reviews.size());
            }

            log.info("Sample EPMS data seeding complete.");
        };
    }
}
