package com.employee.retrieval.repository;

import java.time.LocalDate;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "performance_reviews")
public class PerformanceReview {
	@Id
	private String id;

	@Indexed
	private String employeeId; // FK Employee.id

	private LocalDate reviewDate;
	private Integer score; // assume 0-100
	private String reviewComments;

	public PerformanceReview() {
	}

	public PerformanceReview(String id, String employeeId, LocalDate reviewDate, Integer score, String reviewComments) {
		this.id = id;
		this.employeeId = employeeId;
		this.reviewDate = reviewDate;
		this.score = score;
		this.reviewComments = reviewComments;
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

	public LocalDate getReviewDate() {
		return reviewDate;
	}

	public void setReviewDate(LocalDate reviewDate) {
		this.reviewDate = reviewDate;
	}

	public Integer getScore() {
		return score;
	}

	public void setScore(Integer score) {
		this.score = score;
	}

	public String getReviewComments() {
		return reviewComments;
	}

	public void setReviewComments(String reviewComments) {
		this.reviewComments = reviewComments;
	}
}