package unisync;

import java.awt.*;

import java.time.*;

import java.time.format.DateTimeFormatter;

import java.util.List;

import java.util.concurrent.CancellationException;

import java.util.concurrent.ExecutionException;

import unisync.factory.AcademicTaskFactory;

import unisync.factory.AssignmentFactory;

import unisync.factory.QuizFactory;

import unisync.factory.ExamFactory;

import unisync.observer.GUINotificationObserver;

import unisync.command.CommandManager;

import unisync.command.CompleteTaskCommand;

import javax.swing.*;

import javax.swing.border.EmptyBorder;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;

import unisync.agent.PlanningAgent;

import unisync.model.*;

import unisync.planner.*;

public class UniSyncGUI extends JFrame {

	private final PlanningFacade planningFacade = new PlanningFacade();

	private final CommandManager commandManager = new CommandManager();

    private final StudentData data;

    private final JTextArea output = new JTextArea();

    private final JLabel pageTitle = new JLabel("Dashboard");

    private final JLabel pageSubtitle = new JLabel("Your academic life, organized.");

    private final JLabel notificationLabel =

            new JLabel("Welcome to UniSync!");

    private final Color navy = new Color(33, 36, 61);

    private final Color purple = new Color(111, 86, 216);
    private final Color muted = new Color(112, 119, 140);
    private final Color borderColor = new Color(228, 230, 241);
    private final java.util.List<JButton> navigationButtons = new java.util.ArrayList<>();

    private final Color background = new Color(249, 248, 253);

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

        this.data.addObserver(

                new GUINotificationObserver(notificationLabel));

        setTitle("UniSync | Student Planner");

        setSize(1180, 760);

        setMinimumSize(new Dimension(920, 580));

        setLocationRelativeTo(null);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());

        root.setBackground(background);

        setContentPane(root);

        JPanel sidebar = new JPanel();

        sidebar.setBackground(navy);

        sidebar.setPreferredSize(new Dimension(218, 0));

        sidebar.setBorder(new EmptyBorder(26, 12, 20, 12));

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

        sidebar.add(Box.createVerticalStrut(25));

        nav(sidebar, "Dashboard", this::dashboard);

        nav(sidebar, "Add Course", this::addCourse);

        nav(sidebar, "View Courses", this::viewCourses);

        nav(sidebar, "Add Task", this::addTask);

        nav(sidebar, "View Tasks", this::viewTasks);

        nav(sidebar, "Complete Task", this::completeTask);

        nav(sidebar, "Undo Last Action", this::undoLastAction);

        nav(sidebar, "Add Commitment", this::addCommitment);

        nav(sidebar, "View Commitments", this::viewCommitments);

        nav(sidebar, "Weekly Study Plan", this::generateSchedule);

        nav(sidebar, "Workload Analysis", this::analyzeWorkload);

        nav(sidebar, "Check Conflicts", this::checkConflicts);

        nav(sidebar, "AI Assistant", this::askAI);

        // Keep every navigation action reachable on smaller laptop screens.
        JScrollPane sidebarScroll = new JScrollPane(sidebar,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScroll.setPreferredSize(new Dimension(218, 0));
        sidebarScroll.setBorder(null);
        sidebarScroll.getVerticalScrollBar().setUnitIncrement(16);
        sidebarScroll.getViewport().setBackground(navy);
        root.add(sidebarScroll, BorderLayout.WEST);

        JPanel content = new JPanel(new BorderLayout(0, 20));

        content.setBackground(background);

        content.setBorder(new EmptyBorder(28, 30, 24, 30));

        JPanel header = new JPanel(new GridLayout(2, 1, 0, 5));

        header.setOpaque(false);

        pageTitle.setFont(new Font("SansSerif", Font.BOLD, 29));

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

        output.setMargin(new Insets(28, 32, 28, 32));
        output.setTabSize(4);

        output.setLineWrap(true);

        output.setWrapStyleWord(true);

        JScrollPane regularScroll = new JScrollPane(output);

        regularScroll.setBorder(

                BorderFactory.createLineBorder(borderColor));

        regularScroll.getVerticalScrollBar().setUnitIncrement(18);
        pageContainer.add(regularScroll, "regular");

        pageContainer.add(createChatPage(), "chat");

        content.add(pageContainer, BorderLayout.CENTER);

        root.add(content, BorderLayout.CENTER);

        notificationLabel.setFont(

                new Font("SansSerif", Font.PLAIN, 13));

        notificationLabel.setForeground(navy);

        notificationLabel.setBorder(

                new EmptyBorder(10, 25, 10, 25));

        notificationLabel.setOpaque(true);

        notificationLabel.setBackground(

                new Color(240, 237, 253));

        root.add(notificationLabel, BorderLayout.SOUTH);

        dashboard();

    }

    private void nav(JPanel panel, String label, Runnable action) {
        JButton button = new JButton(label);
        button.setFont(new Font("SansSerif", Font.PLAIN, 13));
        button.setForeground(new Color(232, 232, 246));
        button.setBackground(new Color(45, 47, 78));
        button.setOpaque(true);
        button.setBorder(new EmptyBorder(10, 14, 10, 8));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setMaximumSize(new Dimension(194, 39));
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        navigationButtons.add(button);

        button.addActionListener(e -> {
            try {
                action.run();
                for (JButton navButton : navigationButtons) {
                    boolean selected = navButton == button;
                    navButton.setBackground(selected ? purple : new Color(45, 47, 78));
                    navButton.setForeground(selected ? Color.WHITE : new Color(232, 232, 246));
                    navButton.setFont(new Font("SansSerif",
                            selected ? Font.BOLD : Font.PLAIN, 13));
                }
            } catch (CancellationException ex) {
                // Closing a dialog is not an error.
            } catch (RuntimeException ex) {
                JOptionPane.showMessageDialog(this,
                        ex.getMessage() == null ? "Please check your input and try again." : ex.getMessage(),
                        "Unable to complete action", JOptionPane.ERROR_MESSAGE);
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

        // FACTORY METHOD PATTERN

        AcademicTaskFactory factory;

        switch (type.trim().toLowerCase()) {

            case "assignment":

                factory = new AssignmentFactory();

                break;

            case "quiz":

                factory = new QuizFactory();

                break;

            case "exam":

                factory = new ExamFactory();

                break;

            default:

                throw new IllegalArgumentException(

                        "Invalid task type. Enter Assignment, Quiz, or Exam.");

        }

        // Create the task through the selected factory

        AcademicTask task = factory.createTask(

                title, code, due, hours);

        data.addTask(task);

        show(

                "Task Added",

                "Your deadline has been recorded",

                "SUCCESS\n\n"

                + title

                + "\nType: " + task.getType()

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

        commandManager.executeCommand(

                new CompleteTaskCommand(data, tasks.get(index)));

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

    private void undoLastAction() {

        if (!commandManager.canUndo()) {

            JOptionPane.showMessageDialog(

                    this,

                    "There are no actions to undo.");

            return;

        }

        commandManager.undoLastCommand();

        JOptionPane.showMessageDialog(

                this,

                "Last task completion undone successfully!");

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

                planningFacade.generateWeeklyPlan(data, week);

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

	    String summary =

	            planningFacade.getWeeklyWorkload(data, week);

	    show(

	            "Workload Analysis",

	            "Understand your upcoming academic workload",

	            summary

	    );

	}

	private void checkConflicts() {

	    List<String> conflicts =

	            planningFacade.findConflicts(data);

	    StringBuilder result = new StringBuilder();

	    for (String conflict : conflicts) {

	        result.append("CONFLICT DETECTED\n\n")

	              .append(conflict)

	              .append("\n\n");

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
