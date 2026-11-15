
package unisync;

import java.awt.*;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import unisync.agent.PlanningAgent;
import unisync.model.*;
import unisync.planner.*;

public class UniSyncGUI extends JFrame {

    private final StudentData data;
    private final JTextArea output = new JTextArea();
    private final JLabel pageTitle = new JLabel("Dashboard");
    private final JLabel pageSubtitle = new JLabel("Your academic life, organized.");

    private final Color navy = new Color(24, 35, 56);
    private final Color purple = new Color(100, 83, 210);
    private final Color background = new Color(247, 248, 252);

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy");
    private final DateTimeFormatter timeFormat =
            DateTimeFormatter.ofPattern("h:mm a");

    // Separate pages for regular content and the AI chat.
    private final CardLayout pageLayout = new CardLayout();
    private final JPanel pageContainer = new JPanel(pageLayout);

    private final JPanel chatMessages = new JPanel();
    private final JTextArea chatInput = new JTextArea(3, 30);
    private final JButton chatSendButton = new JButton("Send");

    private JScrollPane chatScroll;
    private boolean chatInitialized = false;
    private boolean aiBusy = false;

    public UniSyncGUI(StudentData data) {
        this.data = data;

        setTitle("UniSync | Student Planner");
        setSize(1100, 700);
        setMinimumSize(new Dimension(850, 550));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(background);
        setContentPane(root);

        JPanel sidebar = new JPanel();
        sidebar.setBackground(navy);
        sidebar.setPreferredSize(new Dimension(225, 0));
        sidebar.setBorder(new EmptyBorder(28, 16, 20, 16));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));

        JLabel logo = new JLabel("UniSync");
        logo.setFont(new Font("SansSerif", Font.BOLD, 29));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(logo);

        JLabel tagline = new JLabel("STUDENT PLANNER");
        tagline.setFont(new Font("SansSerif", Font.PLAIN, 11));
        tagline.setForeground(new Color(175, 185, 210));
        tagline.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(tagline);

        sidebar.add(Box.createVerticalStrut(35));

        nav(sidebar, "Dashboard", this::dashboard);
        nav(sidebar, "Add Course", this::addCourse);
        nav(sidebar, "View Courses", this::viewCourses);
        nav(sidebar, "Add Task", this::addTask);
        nav(sidebar, "View Tasks", this::viewTasks);
        nav(sidebar, "Complete Task", this::completeTask);
        nav(sidebar, "Add Commitment", this::addCommitment);
        nav(sidebar, "View Commitments", this::viewCommitments);
        nav(sidebar, "Weekly Study Plan", this::generateSchedule);
        nav(sidebar, "Workload Analysis", this::analyzeWorkload);
        nav(sidebar, "Check Conflicts", this::checkConflicts);
        nav(sidebar, "AI Assistant", this::askAI);

        root.add(sidebar, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(background);
        content.setBorder(new EmptyBorder(32, 35, 30, 35));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));
        header.setOpaque(false);

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 27));
        pageTitle.setForeground(navy);

        pageSubtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
        pageSubtitle.setForeground(new Color(110, 119, 137));

        header.add(pageTitle);
        header.add(pageSubtitle);
        content.add(header, BorderLayout.NORTH);

        output.setEditable(false);
        output.setFont(new Font("SansSerif", Font.PLAIN, 15));
        output.setForeground(navy);
        output.setBackground(Color.WHITE);
        output.setMargin(new Insets(25, 28, 25, 28));
        output.setLineWrap(true);
        output.setWrapStyleWord(true);

        JScrollPane regularScroll = new JScrollPane(output);
        regularScroll.setBorder(
                BorderFactory.createLineBorder(new Color(225, 229, 238)));

        pageContainer.add(regularScroll, "regular");
        pageContainer.add(createChatPage(), "chat");

        content.add(pageContainer, BorderLayout.CENTER);
        root.add(content, BorderLayout.CENTER);

        dashboard();
    }

    private void nav(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(Color.WHITE);
        button.setBackground(new Color(43, 56, 80));
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(11, 14, 11, 8));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setMaximumSize(new Dimension(210, 43));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);

        button.addActionListener(e -> {
            try {
                action.run();
            } catch (CancellationException ex) {
                // Closing a dialog is not an error.
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Unable to complete action",
                        JOptionPane.ERROR_MESSAGE);
            }
        });

        panel.add(button);
        panel.add(Box.createVerticalStrut(5));
    }

    private void show(String title, String subtitle, String text) {
        pageTitle.setText(title);
        pageSubtitle.setText(subtitle);

        output.setText(text);
        output.setCaretPosition(0);

        // Switch back to regular pages.
        pageLayout.show(pageContainer, "regular");
    }

    private String ask(String question) {
        String value = JOptionPane.showInputDialog(this, question);

        if (value == null) {
            throw new CancellationException();
        }

        return value.trim();
    }

    private LocalDate askDate(String question) {
        return LocalDate.parse(ask(question + " (YYYY-MM-DD)"));
    }

    private LocalDateTime askDateTime(String question) {
        return LocalDateTime.parse(
                ask(question + " (YYYY-MM-DDTHH:MM)"));
    }

    private void dashboard() {
        show(
                "Dashboard",
                "Welcome to your academic workspace",
                "WELCOME TO UNISYNC\n\n"
                + "Plan your courses, manage deadlines, and organize your study time.\n\n"
                + "YOUR OVERVIEW\n\n"
                + "Courses:       " + data.getCourses().size() + "\n"
                + "Tasks:           " + data.getTasks().size() + "\n"
                + "Commitments: " + data.getCommitments().size() + "\n\n"
                + "GET STARTED\n\n"
                + "Use the navigation menu on the left to:\n\n"
                + "  • Add your courses and assignments\n"
                + "  • Record work and extracurricular activities\n"
                + "  • Generate a weekly study schedule\n"
                + "  • Analyze your academic workload\n"
                + "  • Detect scheduling conflicts\n"
                + "  • Ask the AI Assistant for personalized planning advice"
        );
    }

    private void addCourse() {
        String code = ask("Course code");
        String name = ask("Course name");

        if (code.isBlank() || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Fields cannot be empty.");
        }

        data.addCourse(new Course(code, name));

        show(
                "Course Added",
                "Your course has been saved",
                "SUCCESS\n\n" + code + " — " + name
        );
    }

    private void viewCourses() {
        StringBuilder result = new StringBuilder();

        for (Course course : data.getCourses()) {
            result.append("• ")
                  .append(course)
                  .append("\n\n");
        }

        show(
                "My Courses",
                "All your enrolled courses",
                result.length() == 0
                        ? "No courses yet. Select Add Course to begin."
                        : result.toString()
        );
    }

    private void addTask() {
        String title = ask("Task title");
        String type = ask("Type: Assignment, Quiz, or Exam");
        String code = ask("Course code");
        LocalDate due = askDate("Due date");
        int hours = Integer.parseInt(ask("Estimated study hours"));

        if (title.isBlank() || code.isBlank() || hours <= 0) {
            throw new IllegalArgumentException(
                    "Enter a title, course code, and positive hours.");
        }

        data.addTask(
                new AcademicTask(title, type, code, due, hours));

        show(
                "Task Added",
                "Your deadline has been recorded",
                "SUCCESS\n\n"
                + title
                + "\nCourse: " + code
                + "\nDue: " + due.format(dateFormat)
                + "\nEstimated work: " + hours + " hours"
        );
    }

    private void viewTasks() {
        StringBuilder result = new StringBuilder();
        int number = 1;

        for (AcademicTask task : data.getTasks()) {
            result.append(number++)
                  .append(". ")
                  .append(task.getTitle())
                  .append("\n    Course: ")
                  .append(task.getCourseCode())
                  .append("\n    Due: ")
                  .append(task.getDueDate().format(dateFormat))
                  .append("\n    Estimated: ")
                  .append(task.getEstimatedHours())
                  .append(" hours")
                  .append("\n    Status: ")
                  .append(task.isCompleted() ? "Completed" : "To do")
                  .append("\n\n");
        }

        show(
                "My Tasks",
                "Assignments, quizzes, and exams",
                result.length() == 0
                        ? "No tasks yet. Select Add Task to begin."
                        : result.toString()
        );
    }

    private void completeTask() {
        List<AcademicTask> tasks = data.getTasks();

        if (tasks.isEmpty()) {
            show("Complete Task", "Task management",
                    "No tasks available.");
            return;
        }

        viewTasks();

        int index = Integer.parseInt(
                ask("Task number to complete")) - 1;

        if (index < 0 || index >= tasks.size()) {
            throw new IllegalArgumentException(
                    "Invalid task number.");
        }

        tasks.get(index).markCompleted();

        show(
                "Task Completed",
                "Great progress!",
                tasks.get(index).getTitle()
                + "\n\nStatus: Completed"
        );
    }

    private void addCommitment() {
        String title = ask("Commitment title");
        String category = ask("Category (Work, Club, Personal)");

        LocalDateTime start = askDateTime("Start time");
        LocalDateTime end = askDateTime("End time");

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException(
                    "End time must be after start time.");
        }

        data.addCommitment(
                new Commitment(title, category, start, end));

        show(
                "Commitment Added",
                "Your calendar has been updated",
                title + "\n\n"
                + start.format(dateFormat) + "\n"
                + start.format(timeFormat)
                + " – " + end.format(timeFormat)
        );
    }

    private void viewCommitments() {
        StringBuilder result = new StringBuilder();

        for (Commitment c : data.getCommitments()) {
            result.append(c.getTitle())
                  .append(" (")
                  .append(c.getCategory())
                  .append(")")
                  .append("\n")
                  .append(c.getStartTime().format(dateFormat))
                  .append("\n")
                  .append(c.getStartTime().format(timeFormat))
                  .append(" – ")
                  .append(c.getEndTime().format(timeFormat))
                  .append("\n\n");
        }

        show(
                "My Commitments",
                "Work, clubs, and personal activities",
                result.length() == 0
                        ? "No commitments yet."
                        : result.toString()
        );
    }

    private void generateSchedule() {
        LocalDate week = askDate("Week start date");

        List<StudySession> sessions =
                new WeeklyScheduler().generateSchedule(data, week);

        if (sessions.isEmpty()) {
            show(
                    "Weekly Study Plan",
                    "Your personalized schedule",
                    "No study sessions could be generated."
            );
            return;
        }

        StringBuilder result = new StringBuilder();

        result.append("YOUR STUDY SCHEDULE\n")
              .append(sessions.size())
              .append(" study hours scheduled\n\n");

        LocalDate previousDay = null;

        for (StudySession session : sessions) {
            LocalDate day =
                    session.getStartTime().toLocalDate();

            if (!day.equals(previousDay)) {
                result.append("\n")
                      .append(day.format(dateFormat).toUpperCase())
                      .append("\n--------------------------------\n");

                previousDay = day;
            }

            result.append(
                    session.getStartTime().format(timeFormat))
                  .append(" – ")
                  .append(
                    session.getEndTime().format(timeFormat))
                  .append("\n")
                  .append(session.getTaskTitle())
                  .append("  |  ")
                  .append(session.getCourseCode())
                  .append("\n\n");
        }

        show(
                "Weekly Study Plan",
                "Your study sessions, organized by day",
                result.toString()
        );
    }

    private void analyzeWorkload() {
        LocalDate week = askDate("Week start date");

        WorkloadAnalyzer analyzer = new WorkloadAnalyzer();

        int hours =
                analyzer.calculateWeeklyHours(data, week);

        String level = analyzer.getWorkloadLevel(hours);

        show(
                "Workload Analysis",
                "Understand your upcoming academic workload",
                "WEEKLY WORKLOAD\n\n"
                + hours + " estimated hours\n\n"
                + "Workload level: " + level + "\n\n"
                + "This estimate counts unfinished academic tasks "
                + "due during the selected week."
        );
    }

    private void checkConflicts() {
        List<Commitment> items = data.getCommitments();
        ConflictDetector detector = new ConflictDetector();

        StringBuilder result = new StringBuilder();

        for (int i = 0; i < items.size(); i++) {
            for (int j = i + 1; j < items.size(); j++) {
                if (detector.hasConflict(
                        items.get(i), items.get(j))) {

                    result.append("CONFLICT DETECTED\n\n")
                          .append(items.get(i).getTitle())
                          .append("\nOverlaps with\n")
                          .append(items.get(j).getTitle())
                          .append("\n\n");
                }
            }
        }

        show(
                "Scheduling Conflicts",
                "Identify overlapping commitments",
                result.length() == 0
                        ? "No overlapping commitments detected."
                        : result.toString()
        );
    }

    // AI ASSISTANT CHAT PAGE

    private JPanel createChatPage() {
        JPanel chatPage = new JPanel(
                new BorderLayout(0, 12));

        chatPage.setBackground(background);

        chatMessages.setLayout(
                new BoxLayout(chatMessages, BoxLayout.Y_AXIS));

        chatMessages.setBackground(Color.WHITE);
        chatMessages.setBorder(
                new EmptyBorder(18, 18, 18, 18));

        chatScroll = new JScrollPane(chatMessages);

        chatScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 229, 238)));

        chatScroll.getVerticalScrollBar()
                  .setUnitIncrement(16);

        chatScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

        chatPage.add(chatScroll, BorderLayout.CENTER);

        chatInput.setLineWrap(true);
        chatInput.setWrapStyleWord(true);

        chatInput.setFont(
                new Font("SansSerif", Font.PLAIN, 15));

        chatInput.setBorder(
                new EmptyBorder(12, 12, 12, 12));

        chatInput.setToolTipText(
                "Type your question here, then click Send");

        chatInput.getInputMap().put(
                KeyStroke.getKeyStroke("control ENTER"),
                "sendMessage");

        chatInput.getActionMap().put(
                "sendMessage",
                new AbstractAction() {
                    @Override
                    public void actionPerformed(
                            java.awt.event.ActionEvent e) {
                        sendChatMessage();
                    }
                }
        );

        JScrollPane inputScroll =
                new JScrollPane(chatInput);

        inputScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 229, 238)));

        chatSendButton.setFont(
                new Font("SansSerif", Font.BOLD, 14));


		chatSendButton.setBackground(purple);
		chatSendButton.setForeground(Color.WHITE);
		chatSendButton.setOpaque(true);
		chatSendButton.setContentAreaFilled(true);
		chatSendButton.setBorderPainted(false);
		chatSendButton.setFocusPainted(false);
		chatSendButton.setText("Send");


        chatSendButton.setPreferredSize(
                new Dimension(95, 54));

        chatSendButton.addActionListener(
                e -> sendChatMessage());

        JPanel inputRow = new JPanel(
                new BorderLayout(10, 0));

        inputRow.setOpaque(false);

        inputRow.add(
                inputScroll, BorderLayout.CENTER);

        inputRow.add(
                chatSendButton, BorderLayout.EAST);

        JLabel hint = new JLabel(
                "Ask about deadlines, priorities, or study plans"
                + "  •  Ctrl+Enter to send");

        hint.setForeground(
                new Color(110, 119, 137));

        hint.setFont(
                new Font("SansSerif", Font.PLAIN, 11));

        JPanel bottom = new JPanel(
                new BorderLayout(0, 6));

        bottom.setOpaque(false);

        bottom.add(
                inputRow, BorderLayout.CENTER);

        bottom.add(
                hint, BorderLayout.SOUTH);

        chatPage.add(bottom, BorderLayout.SOUTH);

        return chatPage;
    }

    private void askAI() {
        pageTitle.setText("AI Planning Assistant");

        pageSubtitle.setText(
                "Ask questions about your courses, "
                + "deadlines, and study schedule.");

        pageLayout.show(pageContainer, "chat");

        if (!chatInitialized) {
            addChatMessage(
                    "UniSync AI",
                    "Hi! I'm your UniSync planning assistant. "
                    + "Ask me about your assignments, "
                    + "deadlines, or weekly schedule.");

            chatInitialized = true;
        }

        SwingUtilities.invokeLater(
                () -> chatInput.requestFocusInWindow());
    }

    private JPanel addChatMessage(
            String sender, String message) {

        boolean userMessage = "You".equals(sender);

        JPanel row = new JPanel(
                new FlowLayout(
                        userMessage
                                ? FlowLayout.RIGHT
                                : FlowLayout.LEFT,
                        0, 0));

        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel bubble = new JPanel(
                new BorderLayout(0, 7));

        bubble.setBackground(
                userMessage
                        ? new Color(235, 232, 255)
                        : new Color(244, 246, 251));

        bubble.setBorder(
                new EmptyBorder(12, 15, 12, 15));

        JLabel name = new JLabel(sender);

        name.setFont(
                new Font("SansSerif", Font.BOLD, 12));

        name.setForeground(
                userMessage ? purple : navy);

        bubble.add(name, BorderLayout.NORTH);

        JTextArea text = new JTextArea(message);

        text.setEditable(false);
        text.setFocusable(false);
        text.setLineWrap(true);
        text.setWrapStyleWord(true);

        text.setFont(
                new Font("SansSerif", Font.PLAIN, 14));

        text.setForeground(navy);
        text.setOpaque(false);
        text.setBorder(null);

        int width = Math.max(
                260,
                Math.min(
                        540,
                        chatScroll.getViewport().getWidth() - 95));

        text.setSize(
                new Dimension(width, Short.MAX_VALUE));

        Dimension size = text.getPreferredSize();

        text.setPreferredSize(
                new Dimension(width, size.height));

        bubble.add(text, BorderLayout.CENTER);

        row.add(bubble);

        chatMessages.add(row);
        chatMessages.add(
                Box.createVerticalStrut(12));

        chatMessages.revalidate();
        chatMessages.repaint();

        scrollChatToBottom();

        return row;
    }

    private void scrollChatToBottom() {
        SwingUtilities.invokeLater(() -> {
            JScrollBar bar =
                    chatScroll.getVerticalScrollBar();

            bar.setValue(bar.getMaximum());
        });
    }

    private void sendChatMessage() {
        if (aiBusy) {
            return;
        }

        String question =
                chatInput.getText().trim();

        if (question.isEmpty()) {
            return;
        }

        chatInput.setText("");

        aiBusy = true;
        chatSendButton.setEnabled(false);
        chatSendButton.setText("Wait...");

        addChatMessage("You", question);

        JPanel waitingRow =
                addChatMessage("UniSync AI", "Thinking...");

        PlanningAgent agent =
                new PlanningAgent(data);

        SwingWorker<String, Void> worker =
                new SwingWorker<>() {

            @Override
            protected String doInBackground()
                    throws Exception {

                return agent.askPlanningAssistant(
                        question,
                        LocalDate.now());
            }

            @Override
            protected void done() {

                chatMessages.remove(waitingRow);

                int last =
                        chatMessages.getComponentCount() - 1;

                if (last >= 0
                        && chatMessages.getComponent(last)
                                instanceof Box.Filler) {

                    chatMessages.remove(last);
                }

                try {
                    String answer = get();

                    addChatMessage(
                            "UniSync AI", answer);

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();

                    addChatMessage(
                            "UniSync AI",
                            "The request was interrupted. "
                            + "Please try again.");

                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();

                    addChatMessage(
                            "UniSync AI",
                            "Unable to get a response: "
                            + (cause == null
                                    ? "Unexpected error."
                                    : cause.getMessage()));

                } finally {
                    aiBusy = false;

                    chatSendButton.setEnabled(true);
                    chatSendButton.setText("Send");

                    chatMessages.revalidate();
                    chatMessages.repaint();

                    scrollChatToBottom();
                }
            }
        };

        worker.execute();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            UniSyncGUI gui =
                    new UniSyncGUI(new StudentData());

            gui.setVisible(true);
        });
    }
}
