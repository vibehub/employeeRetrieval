package com.employee.retrieval.service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bson.Document;
import org.springframework.data.crossstore.ChangeSetPersister.NotFoundException;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.aggregation.Aggregation;
import org.springframework.data.mongodb.core.aggregation.AggregationOperation;
import org.springframework.data.mongodb.core.aggregation.ArrayOperators;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.stereotype.Service;

import com.employee.retrieval.dto.EmployeeDetailDTO;

@Service
public class EmployeeDetailService {

	private final MongoTemplate mongoTemplate;

	public EmployeeDetailService(MongoTemplate mongoTemplate) {
		this.mongoTemplate = mongoTemplate;
	}

	public EmployeeDetailDTO getById(String id) throws NotFoundException {
		List<AggregationOperation> ops = new ArrayList<>();
		ops.add(Aggregation.match(Criteria.where("_id").is(id)));

		// Department
		ops.add(Aggregation.lookup("departments", "departmentId", "_id", "department"));

		// EmployeeProject + Projects
		ops.add(Aggregation.lookup("employee_projects", "_id", "employeeId", "eps"));
		ops.add(Aggregation.lookup("projects", "eps.projectId", "_id", "projects"));

		// Reviews: last 3 by date desc
		Document reviewLookup = new Document(
				"$lookup", new Document().append("from", "performance_reviews")
						.append("let",
								new Document("empId", "$_id"))
						.append("pipeline",
								List.of(new Document("$match",
										new Document("$expr", new Document("$eq", List.of("$employeeId", "$$empId")))),
										new Document("$sort", new Document("reviewDate", -1)),
										new Document("$limit", 3)))
						.append("as", "last3Reviews"));
		ops.add(ctx -> reviewLookup);

		// Merge project details with assigned date and role (null-safe, no List.of nulls)
		Document addProjectsMerged = new Document("$set", new Document("projectsDetailed",
		    new Document("$map", new Document("input", "$projects")
		        .append("as", "p")
		        .append("in", new Document()
		            .append("id", "$$p._id")
		            .append("name", "$$p.name")
		            // match eps where projectId == current project _id
		            .append("assignedDate", new Document("$let", new Document()
		                .append("vars", new Document("match",
		                    new Document("$filter", new Document()
		                        .append("input", "$eps")
		                        .append("as", "e")
		                        .append("cond", new Document("$eq", Arrays.asList("$$e.projectId", "$$p._id")))
		                    )
		                ))
		                .append("in", new Document("$first", "$$match.assignedDate"))
		            ))
		            .append("role", new Document("$let", new Document()
		                .append("vars", new Document("match",
		                    new Document("$filter", new Document()
		                        .append("input", "$eps")
		                        .append("as", "e")
		                        .append("cond", new Document("$eq", Arrays.asList("$$e.projectId", "$$p._id")))
		                    )
		                ))
		                .append("in", new Document("$first", "$$match.role"))
		            ))
		        )
		    )
		));

		ops.add(ctx -> addProjectsMerged);

		// Final projection
		ops.add(Aggregation.project("name", "email", "dateOfJoining", "salary", "managerId", "departmentId").and("_id")
				.as("id").and(ArrayOperators.ArrayElemAt.arrayOf("$department.name").elementAt(0)).as("departmentName")
				.and("$projectsDetailed").as("projects").and("$last3Reviews").as("last3Reviews"));

		Aggregation agg = Aggregation.newAggregation(ops);
		Document doc = mongoTemplate.aggregate(agg, "employees", Document.class).getUniqueMappedResult();
		if (doc == null)
			throw new NotFoundException();

		// Map to DTO
		EmployeeDetailDTO dto = new EmployeeDetailDTO();
		dto.setId(doc.getString("id"));
		dto.setName(doc.getString("name"));
		dto.setEmail(doc.getString("email"));
		Object dojObj = doc.get("dateOfJoining");
		if (dojObj instanceof java.util.Date date) {
		    dto.setDateOfJoining(date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate());
		} else if (dojObj instanceof LocalDate ld) {
		    dto.setDateOfJoining(ld);
		}
		dto.setSalary(doc.getDouble("salary"));
		dto.setManagerId(doc.getString("managerId"));
		dto.setDepartmentId(doc.getString("departmentId"));
		dto.setDepartmentName(doc.getString("departmentName"));

		List<EmployeeDetailDTO.ProjectDTO> projects = new ArrayList<>();
		List<Document> pdocs = (List<Document>) doc.getOrDefault("projects", List.of());
		for (Document pd : pdocs) {
			EmployeeDetailDTO.ProjectDTO p = new EmployeeDetailDTO.ProjectDTO();
			p.id = pd.getString("id");
			p.name = pd.getString("name");
			
			Object adObj = pd.get("assignedDate");
			if (adObj instanceof java.util.Date date) {
			    p.assignedDate = date.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalDate();
			} else if (adObj instanceof LocalDate ld) {
			    p.assignedDate = ld;
			}
			p.role = pd.getString("role");
			projects.add(p);
		}
		dto.setProjects(projects);

		List<EmployeeDetailDTO.ReviewDTO> reviews = new ArrayList<>();
		List<Document> rdocs = (List<Document>) doc.getOrDefault("last3Reviews", List.of());
		for (Document rd : rdocs) {
			EmployeeDetailDTO.ReviewDTO r = new EmployeeDetailDTO.ReviewDTO();
			r.id = rd.getString("_id");
			Object rdObj = rd.get("reviewDate");
			if (rdObj instanceof java.util.Date date) {
			    r.reviewDate = date.toInstant()
			            .atZone(java.time.ZoneId.systemDefault())
			            .toLocalDate();
			} else if (rdObj instanceof LocalDate ld) {
			    r.reviewDate = ld;
			}
			r.score = rd.getInteger("score");
			r.reviewComments = rd.getString("reviewComments");
			reviews.add(r);
		}
		dto.setLast3Reviews(reviews);

		return dto;
	}
}
