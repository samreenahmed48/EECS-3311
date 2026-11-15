
package unisync.agent;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

public class OpenAIService {

    private static final String API_URL =
            "https://api.openai.com/v1/responses";

    private final HttpClient client = HttpClient.newHttpClient();

    public String askAI(String prompt)
            throws IOException, InterruptedException {

        String apiKey = System.getenv("OPENAI_API_KEY");

        if (apiKey == null || apiKey.isBlank()) {
            throw new IllegalStateException(
                    "OPENAI_API_KEY is not configured.");
        }

        String requestBody = """
                {
                  "model": "gpt-4.1-mini",
                  "input": %s
                }
                """.formatted(toJsonString(prompt));

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .header("Authorization", "Bearer " + apiKey)
                .POST(HttpRequest.BodyPublishers.ofString(requestBody))
                .build();

        HttpResponse<String> response = client.send(
                request,
                HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException(
                    "OpenAI API error (HTTP "
                    + response.statusCode() + "): "
                    + response.body());
        }


		JsonObject json = JsonParser.parseString(
		        response.body()).getAsJsonObject();
		
		StringBuilder answer = new StringBuilder();
		
		JsonArray output = json.getAsJsonArray("output");
		
		for (JsonElement item : output) {
		    JsonObject message = item.getAsJsonObject();
		
		    if (!message.has("content")) {
		        continue;
		    }
		
		    JsonArray content = message.getAsJsonArray("content");
		
		    for (JsonElement part : content) {
		        JsonObject textPart = part.getAsJsonObject();
		
		        if ("output_text".equals(
		                textPart.get("type").getAsString())) {
		
		            answer.append(
		                    textPart.get("text").getAsString());
		        }
		    }
		}
		
		if (answer.length() == 0) {
		    throw new IOException(
		            "The AI response did not contain any text.");
		}
		
		return answer.toString();

    }

    private String toJsonString(String text) {
        return "\"" + text
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r")
                .replace("\t", "\\t")
                + "\"";
    }
}
