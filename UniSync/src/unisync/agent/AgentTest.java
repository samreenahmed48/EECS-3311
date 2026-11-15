
package unisync.agent;

import java.time.LocalDate;

import unisync.model.AcademicTask;
import unisync.model.Course;
import unisync.model.StudentData;

public class AgentTest {

    public static void main(String[] args) {

        StudentData data = new StudentData();

        data.addCourse(new Course(
                "EECS3311", "Software Design"));

        data.addTask(new AcademicTask(
                "Finish Stage 2 Project",
                "Project",
                "EECS3311",
                LocalDate.now().plusDays(3),
                6
        ));

        PlanningAgent agent = new PlanningAgent(data);

        try {
            String response = agent.askPlanningAssistant(
                    "How should I organize my study time?",
                    LocalDate.now()
            );

            System.out.println(response);

        } catch (Exception e) {
            System.out.println(
                    "AI request failed: " + e.getMessage());
        }
    }
}
