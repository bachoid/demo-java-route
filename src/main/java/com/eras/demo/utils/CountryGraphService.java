package com.eras.demo.utils;

import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import jakarta.annotation.PostConstruct;
import java.io.InputStream;
import java.util.*;

@Service
public class CountryGraphService {

    private final Map<String, List<String>> graph = new HashMap<>();
    private final ObjectMapper mapper = new ObjectMapper();

	@PostConstruct
	public void loadGraph() throws Exception {

		try (InputStream is = getClass().getResourceAsStream("/countries.json");
		     JsonParser parser = mapper.getFactory().createParser(is)) {

		    if (parser.nextToken() != JsonToken.START_ARRAY) {
		        throw new IllegalStateException("Expected JSON array");
		    }

		    while (parser.nextToken() == JsonToken.START_OBJECT) {
		        String cca3 = null;
		        List<String> borders = new ArrayList<>();

		        while (parser.nextToken() != JsonToken.END_OBJECT) {
		            String field = parser.getCurrentName();
		            parser.nextToken();

		            if ("cca3".equals(field)) {
		                cca3 = parser.getValueAsString();
		            } else if ("borders".equals(field)) {
		                if (parser.currentToken() == JsonToken.START_ARRAY) {
		                    while (parser.nextToken() != JsonToken.END_ARRAY) {
		                        borders.add(parser.getValueAsString());
		                    }
		                }
		            } else {
		                parser.skipChildren();
		            }
		        }

		        if (cca3 != null) {
		            graph.put(cca3, borders);
		        }
		    }
		}
	}


    public List<String> findRoute(String origin, String destination) {
        if (!graph.containsKey(origin) || !graph.containsKey(destination)) {
            return null;
        }

        Queue<String> queue = new LinkedList<>();
        Map<String, String> parent = new HashMap<>();
        Set<String> visited = new HashSet<>();

        queue.add(origin);
        visited.add(origin);

        while (!queue.isEmpty()) {
            String current = queue.poll();

            if (current.equals(destination)) {
                return buildPath(parent, origin, destination);
            }

            for (String neighbor : graph.getOrDefault(current, List.of())) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    queue.add(neighbor);
                }
            }
        }

        return null;
    }

    private List<String> buildPath(Map<String, String> parent, String origin, String destination) {
        LinkedList<String> path = new LinkedList<>();
        String step = destination;

        while (step != null) {
            path.addFirst(step);
            step = parent.get(step);
        }

        return path.getFirst().equals(origin) ? path : null;
    }
}
