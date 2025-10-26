package com.employee.retrieval.repository;

import java.time.LocalDate;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "employee_projects")
@CompoundIndexes({ @CompoundIndex(name = "emp_proj_unique", def = "{employeeId:1, projectId:1}", unique = true) })
public class EmployeeProject {
	@Id
	private String id;

	@Indexed
	private String employeeId; // FK

	@Indexed
	private String projectId; // FK

	private LocalDate assignedDate;
	private String role;

	public EmployeeProject() {
	}

	public EmployeeProject(String id, String employeeId, String projectId, LocalDate assignedDate, String role) {
		this.id = id;
		this.employeeId = employeeId;
		this.projectId = projectId;
		this.assignedDate = assignedDate;
		this.role = role;
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getEmployeeId() {
		return employeeId;
	}

	public void setEmployeeId(String employeeId) {
		this.employeeId = employeeId;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public LocalDate getAssignedDate() {
		return assignedDate;
	}

	public void setAssignedDate(LocalDate assignedDate) {
		this.assignedDate = assignedDate;
	}

	public String getRole() {
		return role;
	}

	public void setRole(String role) {
		this.role = role;
	}
}