import com.openai.client.OpenAIClient;
import com.openai.client.okhttp.OpenAIOkHttpClient;
import com.openai.models.chat.completions.ChatCompletionCreateParams;
import io.opentelemetry.instrumentation.openai.v1_1.OpenAITelemetry;
import io.opentelemetry.api.trace.StatusCode;

import java.time.LocalDate;
import java.util.ArrayList;

import unisync.agent.*;
import unisync.model.*;

final class UniSyncSession {

    static final LocalDate START =
            LocalDate.of(2026, 12, 14);

    private final Conversation conversation =
            new Conversation();

    private final PlanningAgent agent =
            new PlanningAgent(initialData(), conversation);

    // Synthetic student records for reproducible evaluation.
    static StudentData initialData() {

        StudentData data = new StudentData();

        data.addCourse(new Course(
                "EECS3311",
                "Software Design"));

        data.addTask(new AcademicTask(
                "Design review",
                "Assignment",
                "EECS3311",
                START.plusDays(2),
                3));

        data.addCommitment(new Commitment(
                "Practice",
                "Sport",
                START.atTime(9, 0),
                START.atTime(10, 0)));

        return data;
    }

    String answer(String input, EvalTrace trace)
            throws Exception {

        var span = trace.tracer()
                .spanBuilder("invoke_agent UniSync")
                .startSpan();

        span.setAttribute(
                "gen_ai.operation.name",
                "invoke_agent");

        try (var scope = span.makeCurrent()) {

            conversation.client =
                    OpenAITelemetry.builder(trace.telemetry())
                    .setCaptureMessageContent(true)
                    .build()
                    .wrap(conversation.raw);

            String result =
                    agent.askPlanningAssistant(input, START);

            span.setStatus(StatusCode.OK);

            return result;

        } catch (Exception failure) {

            span.setStatus(StatusCode.ERROR);
            throw failure;

        } finally {
            span.end();
        }
    }

    // Retains successful conversation turns within one Case.
    private static final class Conversation
            extends OpenAIService {

        private final OpenAIClient raw =
                OpenAIOkHttpClient.fromEnv();

        private OpenAIClient client;

        private record Turn(String prompt, String reply) {}

        private final ArrayList<Turn> history =
                new ArrayList<>();

        @Override
        public String askAI(String prompt) {

            var request =
                    ChatCompletionCreateParams.builder()
                    .model("gpt-4.1-mini")
                    .addSystemMessage(
                        "The planning week begins 2026-12-14. "
                        + "Use only supplied records. "
                        + "Never claim to save changes.");

            for (Turn turn : history) {

                request.addUserMessage(turn.prompt());
                request.addAssistantMessage(turn.reply());
            }

            var response =
                    client.chat().completions().create(
                        request.addUserMessage(prompt).build());

            String answer = response.choices()
                    .get(0)
                    .message()
                    .content()
                    .filter(s -> !s.isBlank())
                    .orElseThrow();

            history.add(new Turn(prompt, answer));

            return answer;
        }
    }
}
