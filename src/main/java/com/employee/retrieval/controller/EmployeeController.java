package com.employee.retrieval.controller;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.employee.retrieval.dto.EmployeeDetailDTO;
import com.employee.retrieval.dto.EmployeeSummaryDTO;
import com.employee.retrieval.service.EmployeeDetailService;
import com.employee.retrieval.service.EmployeeQueryService;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

@RestController
@RequestMapping("/api/employees")
@Validated
public class EmployeeController {
	private final EmployeeQueryService queryService;
	private final EmployeeDetailService detailService;

	public EmployeeController(EmployeeQueryService queryService, EmployeeDetailService detailService) {
		this.queryService = queryService;
		this.detailService = detailService;
	}

// 1) List employees with filters
	@GetMapping
	public Page<EmployeeSummaryDTO> list(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reviewDate,
			@RequestParam(required = false) @Min(0) @Max(100) Integer minScore,
			@RequestParam(required = false, name = "departments") String departmentsCsv,
			@RequestParam(required = false, name = "projects") String projectsCsv,
			@RequestParam(defaultValue = "0") @Min(0) int page,
			@RequestParam(defaultValue = "20") @Min(1) @Max(200) int size) {

		List<String> departmentNames = csvToList(departmentsCsv);
		List<String> projectNames = csvToList(projectsCsv);

		return queryService.search(reviewDate, minScore, departmentNames, projectNames, PageRequest.of(page, size));
	}

// 2) Detailed employee by id
	@GetMapping("/{id}")
	public EmployeeDetailDTO detail(@PathVariable String id) throws NotFoundException {
		return detailService.getById(id);
	}

	private static List<String> csvToList(String csv) {
		if (csv == null || csv.isBlank())
			return List.of();
		return Arrays.stream(csv.split(",")).map(String::trim).filter(s -> !s.isBlank()).collect(Collectors.toList());
	}
}