package com.employee.retrieval.repository;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "employees")
public class Employee {
	@Id
	private String id; // Employee id (PK)

	private String name;

	@Indexed(unique = true)
	private String email; // unique

	@Indexed
	private String departmentId; // FK Department.id

	private LocalDate dateOfJoining;
	private Double salary;

	@Indexed
	private String managerId; // FK Employee.id (self reference)

	public Employee() {
	}

	public Employee(String id, String name, String email, String departmentId, LocalDate dateOfJoining, Double salary,
			String managerId) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.departmentId = departmentId;
		this.dateOfJoining = dateOfJoining;
		this.salary = salary;
		this.managerId = managerId;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}

	public LocalDate getDateOfJoining() {
		return dateOfJoining;
	}

	public void setDateOfJoining(LocalDate dateOfJoining) {
		this.dateOfJoining = dateOfJoining;
	}

	public Double getSalary() {
		return salary;
	}

	public void setSalary(Double salary) {
		this.salary = salary;
	}

	public String getManagerId() {
		return managerId;
	}

	public void setManagerId(String managerId) {
		this.managerId = managerId;
	}
}