package unisync.factory;

import java.time.LocalDate;
import unisync.model.AcademicTask;

public class FactoryTest {

    public static void main(String[] args) {

        LocalDate dueDate = LocalDate.of(2026, 11, 20);

        AcademicTaskFactory assignmentFactory =
                new AssignmentFactory();

        AcademicTaskFactory quizFactory =
                new QuizFactory();

        AcademicTaskFactory examFactory =
                new ExamFactory();

        AcademicTask assignment = assignmentFactory.createTask(
                "Design Patterns Assignment",
                "EECS3311",
                dueDate,
                5);

        AcademicTask quiz = quizFactory.createTask(
                "Java Quiz",
                "EECS3311",
                dueDate,
                2);

        AcademicTask exam = examFactory.createTask(
                "Final Exam",
                "EECS3311",
                dueDate,
                10);

        System.out.println("=== FACTORY METHOD TEST ===");
        System.out.println(assignment);
        System.out.println(quiz);
        System.out.println(exam);
        
        System.out.println(assignment.getClass().getSimpleName());
        System.out.println(quiz.getClass().getSimpleName());
        System.out.println(exam.getClass().getSimpleName());
    }
}