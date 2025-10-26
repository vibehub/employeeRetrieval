package com.employee.retrieval.util;

import java.util.List;
import java.util.regex.Pattern;
import org.bson.Document;

public final class RegexUtils {
	private RegexUtils() {
	}

	public static Document orCaseInsensitiveContains(String fieldPath, List<String> terms) {
		Document or = new Document();
		if (terms == null || terms.isEmpty())
			return null;
		var orList = terms.stream().filter(s -> s != null && !s.isBlank())
				.map(s -> new Document(fieldPath, Pattern.compile(Pattern.quote(s), Pattern.CASE_INSENSITIVE)))
				.toList();
		if (orList.isEmpty())
			return null;
		or.put("$or", orList);
		return or;
	}
}