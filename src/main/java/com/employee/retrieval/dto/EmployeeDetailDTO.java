package com.employee.retrieval.dto;

import java.time.LocalDate;
import java.util.List;

public class EmployeeDetailDTO {
	public static class ReviewDTO {
		public String id;
		public LocalDate reviewDate;
		public Integer score;
		public String reviewComments;
	}

	public static class ProjectDTO {
		public String id;
		public String name;
		public LocalDate assignedDate;
		public String role;
	}

	private String id;
	private String name;
	private String email;
	private LocalDate dateOfJoining;
	private Double salary;
	private String managerId;
	private String departmentId;
	private String departmentName;
	private List<ProjectDTO> projects;
	private List<ReviewDTO> last3Reviews;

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

	public String getDepartmentId() {
		return departmentId;
	}

	public void setDepartmentId(String departmentId) {
		this.departmentId = departmentId;
	}

	public String getDepartmentName() {
		return departmentName;
	}

	public void setDepartmentName(String departmentName) {
		this.departmentName = departmentName;
	}

	public List<ProjectDTO> getProjects() {
		return projects;
	}

	public void setProjects(List<ProjectDTO> projects) {
		this.projects = projects;
	}

	public List<ReviewDTO> getLast3Reviews() {
		return last3Reviews;
	}

	public void setLast3Reviews(List<ReviewDTO> last3Reviews) {
		this.last3Reviews = last3Reviews;
	}
}
