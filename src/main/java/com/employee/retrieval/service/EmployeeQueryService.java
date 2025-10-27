package com.employee.retrieval.service;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;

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

	public Page<EmployeeSummaryDTO> search(LocalDate reviewDate, Integer minScore, List<String> departmentNames,
			List<String> projectNames, Pageable pageable) {

		List<AggregationOperation> ops = new ArrayList<>();

		ops.add(Aggregation.lookup("departments", "departmentId", "_id", "department"));
		ops.add(Aggregation.unwind("department", true));

		ops.add(Aggregation.lookup("employee_projects", "_id", "employeeId", "eps"));
		ops.add(Aggregation.lookup("projects", "eps.projectId", "_id", "projects"));

		if (departmentNames != null && !departmentNames.isEmpty()) {
			List<Criteria> deptOrs = departmentNames.stream().filter(s -> s != null && !s.isBlank()).map(s -> Criteria
					.where("department.name").regex(Pattern.compile(Pattern.quote(s), Pattern.CASE_INSENSITIVE)))
					.toList();
			if (!deptOrs.isEmpty()) {
				ops.add(Aggregation.match(new Criteria().orOperator(deptOrs)));
			}
		}

		if (projectNames != null && !projectNames.isEmpty()) {
			List<Criteria> projOrs = projectNames.stream().filter(s -> s != null && !s.isBlank()).map(s -> Criteria
					.where("projects.name").regex(Pattern.compile(Pattern.quote(s), Pattern.CASE_INSENSITIVE)))
					.toList();
			if (!projOrs.isEmpty()) {
				ops.add(Aggregation.match(new Criteria().orOperator(projOrs)));
			}
		}
		if (reviewDate != null) {
			Date reviewDateAsDate = toDate(reviewDate);

			Document reviewLookup = new Document("$lookup",
					new Document().append("from", "performance_reviews").append("let", new Document("empId", "$_id"))
							.append("pipeline", buildReviewPipeline(reviewDateAsDate, minScore))
							.append("as", "matchedReviews"));
			ops.add(ctx -> reviewLookup);

			Document havingMatched = new Document("$match",
					new Document("$expr", new Document("$gt", List.of(new Document("$size", "$matchedReviews"), 0))));
			ops.add(ctx -> havingMatched);
		}

		ops.add(Aggregation.project("name", "email").and("_id").as("id")
				// ifNull(department.name, null)
				.and(AggregationExpression.from(MongoExpression.create("{ $ifNull: ['$department.name', null] }")))
				.as("departmentName")
				// distinct project names via setUnion with empty array
				.and(AggregationExpression.from(MongoExpression.create("{ $setUnion: ['$projects.name', []] }")))
				.as("projectNames"));

		ops.add(Aggregation.sort(Sort.by(Sort.Direction.ASC, "name")));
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

		@SuppressWarnings("unchecked")
		List<Document> countArr = (List<Document>) raw.getOrDefault("count", List.of());
		long total = !countArr.isEmpty() ? ((Number) countArr.get(0).getOrDefault("total", 0)).longValue() : 0L;

		@SuppressWarnings("unchecked")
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

	private static List<Document> buildReviewPipeline(Date reviewDateAsDate, Integer minScore) {
		List<Document> pipe = new ArrayList<>();
		pipe.add(new Document("$match",
				new Document("$expr",
						new Document("$and", List.of(new Document("$eq", List.of("$employeeId", "$$empId")),
								new Document("$gte", List.of("$reviewDate", reviewDateAsDate)))))));
		if (minScore != null) {
			pipe.add(new Document("$match", new Document("score", new Document("$gte", minScore))));
		}
		return pipe;
	}

	private static Date toDate(LocalDate localDate) {
		return Date.from(localDate.atStartOfDay(ZoneId.systemDefault()).toInstant());
	}

}
