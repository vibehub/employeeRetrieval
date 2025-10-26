package com.employee.retrieval.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.bson.Document;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.mongodb.MongoExpression;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationExpression;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.aggregation.FacetOperation;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import com.employee.retrieval.dto.EmployeeSummaryDTO;

@Service
public class EmployeeQueryService {

	private final MongoTemplate mongoTemplate;

	public EmployeeQueryService(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	/**
	 * Search employees with optional filters: - reviewDate (exact) and minScore -
	 * departmentNames (contains; multi) - projectNames (contains; multi)
	 */
	public Page<EmployeeSummaryDTO> search(LocalDate reviewDate, Integer minScore, List<String> departmentNames,
			List<String> projectNames, Pageable pageable) {

		List<AggregationOperation> ops = new ArrayList<>();

		// Join Department for filtering by name
		ops.add(Aggregation.lookup("departments", "departmentId", "_id", "department"));

		// Join EmployeeProject and then Projects for filtering by project names
		ops.add(Aggregation.lookup("employee_projects", "_id", "employeeId", "eps"));
		ops.add(Aggregation.lookup("projects", "eps.projectId", "_id", "projects"));

		// If review date filter provided, lookup reviews via pipeline
		if (reviewDate != null) {
			Document reviewLookup = new Document("$lookup",
					new Document()
							.append("from",
									"performance_reviews")
							.append("let",
									new Document("empId", "$_id"))
							.append("pipeline", List.of(
									new Document("$match", new Document("$expr",
											new Document("$and",
													List.of(new Document("$eq", List.of("$employeeId", "$$empId")),
															new Document("$eq", List.of("$reviewDate", reviewDate)))))),
									(minScore != null
											? new Document("$match",
													new Document("score", new Document("$gte", minScore)))
											: new Document())))
							.append("as", "matchedReviews"));
			ops.add(context -> reviewLookup);

			// Keep only employees with matched reviews
			ops.add(Aggregation.match(Criteria.where("matchedReviews").not().size(0)));
		}

		// Projection for summary view - collect distinct project names
		ops.add(Aggregation.project("name", "email")
		        .and("_id").as("id")
		        .and(ArrayOperators.ArrayElemAt.arrayOf("$department.name").elementAt(0)).as("departmentName")
		        .and(AggregationExpression.from(MongoExpression.create("{ $setUnion: ['$projects.name', []] }"))).as("projectNames"));

		// Sort by name
		ops.add(Aggregation.sort(Sort.by(Sort.Direction.ASC, "name")));

		// Pagination facet
		FacetOperation facet = Aggregation.facet(Aggregation.count().as("total")).as("count")
				.and(Aggregation.skip((long) pageable.getPageNumber() * pageable.getPageSize()),
						Aggregation.limit(pageable.getPageSize()))
				.as("data");

		ops.add(facet);

		Aggregation agg = Aggregation.newAggregation(ops);

		Document raw = mongoTemplate.aggregate(agg, "employees", Document.class).getUniqueMappedResult();
		if (raw == null) {
			return Page.empty(pageable);
		}

		List<Document> countArr = (List<Document>) raw.getOrDefault("count", List.of());
		long total = !countArr.isEmpty() ? ((Number) countArr.get(0).getOrDefault("total", 0)).longValue() : 0L;
		List<Document> data = (List<Document>) raw.getOrDefault("data", List.of());

		List<EmployeeSummaryDTO> mapped = data.stream().map(d -> {
			EmployeeSummaryDTO dto = new EmployeeSummaryDTO();
			dto.setId(d.getString("id"));
			dto.setName(d.getString("name"));
			dto.setEmail(d.getString("email"));
			dto.setDepartmentName((String) d.get("departmentName"));
			List<String> pns = ((List<?>) d.getOrDefault("projectNames", List.of())).stream().map(Object::toString)
					.distinct().toList();
			dto.setProjectNames(pns);
			return dto;
		}).toList();

		return new PageImpl<>(mapped, pageable, total);
	}
}
