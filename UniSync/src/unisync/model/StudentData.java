package unisync.model;

import java.util.ArrayList;
import java.util.List;

import unisync.observer.StudentDataObserver;

public class StudentData {

    private List<Course> courses;
    private List<AcademicTask> tasks;
    private List<Commitment> commitments;

    // OBSERVER PATTERN
    private List<StudentDataObserver> observers;

    public StudentData() {
        courses = new ArrayList<>();
        tasks = new ArrayList<>();
        commitments = new ArrayList<>();
        observers = new ArrayList<>();
    }

    // Register an observer
    public void addObserver(StudentDataObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    // Remove an observer
    public void removeObserver(StudentDataObserver observer) {
        observers.remove(observer);
    }

    // Notify every registered observer
    private void notifyObservers(String message) {
        for (StudentDataObserver observer : observers) {
            observer.onDataChanged(message);
        }
    }

    public void addCourse(Course course) {
        courses.add(course);

        notifyObservers(
                "Course added: " + course.toString());
    }

    public void addTask(AcademicTask task) {
        tasks.add(task);

        notifyObservers(
                "New task added: " + task.getTitle());
    }

    public void addCommitment(Commitment commitment) {
        commitments.add(commitment);

        notifyObservers(
                "Commitment added: " + commitment.getTitle());
    }

    // Complete a task and notify observers
    public void completeTask(AcademicTask task) {
        if (tasks.contains(task) && !task.isCompleted()) {
            task.markCompleted();

            notifyObservers(
                    "Task completed: " + task.getTitle());
        }
    }
    public void undoTaskCompletion(AcademicTask task) {
        if (tasks.contains(task) && task.isCompleted()) {
            task.markIncomplete();

            notifyObservers(
                    "Task completion undone: " + task.getTitle());
        }
    }

    public List<Course> getCourses() {
        return new ArrayList<>(courses);
    }

    public List<AcademicTask> getTasks() {
        return new ArrayList<>(tasks);
    }

    public List<Commitment> getCommitments() {
        return new ArrayList<>(commitments);
    }
}