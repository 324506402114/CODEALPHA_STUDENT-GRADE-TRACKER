import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Student Grade Tracker
 * ----------------------
 * A console-based Java program to input and manage student grades.
 * Supports adding students, recording multiple scores per student,
 * calculating average/highest/lowest scores, and displaying a
 * full summary report for the class.
 */
public class StudentGradeTracker {

    // ---------- Student model ----------
    static class Student {
        private final String name;
        private final List<Double> scores = new ArrayList<>();

        Student(String name) {
            this.name = name;
        }

        void addScore(double score) {
            scores.add(score);
        }

        String getName() {
            return name;
        }

        List<Double> getScores() {
            return scores;
        }

        double getAverage() {
            if (scores.isEmpty()) return 0.0;
            double sum = 0;
            for (double s : scores) sum += s;
            return sum / scores.size();
        }

        double getHighest() {
            if (scores.isEmpty()) return 0.0;
            double max = scores.get(0);
            for (double s : scores) if (s > max) max = s;
            return max;
        }

        double getLowest() {
            if (scores.isEmpty()) return 0.0;
            double min = scores.get(0);
            for (double s : scores) if (s < min) min = s;
            return min;
        }

        String getLetterGrade() {
            double avg = getAverage();
            if (avg >= 90) return "A";
            if (avg >= 80) return "B";
            if (avg >= 70) return "C";
            if (avg >= 60) return "D";
            return "F";
        }
    }

    // ---------- Program state ----------
    private final List<Student> students = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        StudentGradeTracker tracker = new StudentGradeTracker();
        tracker.run();
    }

    void run() {
        boolean running = true;
        System.out.println("=========================================");
        System.out.println("     STUDENT GRADE TRACKER");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    addStudent();
                    break;
                case "2":
                    addScoreToStudent();
                    break;
                case "3":
                    viewStudentDetails();
                    break;
                case "4":
                    displaySummaryReport();
                    break;
                case "5":
                    removeStudent();
                    break;
                case "0":
                    running = false;
                    System.out.println("Goodbye!");
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.\n");
            }
        }
        scanner.close();
    }

    private void printMenu() {
        System.out.println("\n----------------- MENU -----------------");
        System.out.println("1. Add new student");
        System.out.println("2. Add score to a student");
        System.out.println("3. View one student's details");
        System.out.println("4. Display full summary report");
        System.out.println("5. Remove a student");
        System.out.println("0. Exit");
        System.out.print("Enter your choice: ");
    }

    // ---------- Feature: add student ----------
    private void addStudent() {
        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Name cannot be empty.");
            return;
        }
        if (findStudent(name) != null) {
            System.out.println("A student with that name already exists.");
            return;
        }

        Student student = new Student(name);
        System.out.print("Enter number of initial scores to add (0 to skip): ");
        int count = readInt(0, 50);

        for (int i = 0; i < count; i++) {
            double score = readScore("  Score " + (i + 1) + ": ");
            student.addScore(score);
        }

        students.add(student);
        System.out.println("Student \"" + name + "\" added successfully.");
    }

    // ---------- Feature: add score to existing student ----------
    private void addScoreToStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet. Add a student first.");
            return;
        }
        Student student = selectStudent();
        if (student == null) return;

        System.out.print("How many scores to add? ");
        int count = readInt(1, 50);
        for (int i = 0; i < count; i++) {
            double score = readScore("  Score " + (i + 1) + ": ");
            student.addScore(score);
        }
        System.out.println("Scores added to " + student.getName() + ".");
    }

    // ---------- Feature: view one student ----------
    private void viewStudentDetails() {
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        Student s = selectStudent();
        if (s == null) return;

        System.out.println("\n--- " + s.getName() + " ---");
        System.out.println("Scores: " + s.getScores());
        if (s.getScores().isEmpty()) {
            System.out.println("No scores recorded yet.");
            return;
        }
        System.out.printf("Average: %.2f%n", s.getAverage());
        System.out.printf("Highest: %.2f%n", s.getHighest());
        System.out.printf("Lowest : %.2f%n", s.getLowest());
        System.out.println("Grade  : " + s.getLetterGrade());
    }

    // ---------- Feature: remove student ----------
    private void removeStudent() {
        if (students.isEmpty()) {
            System.out.println("No students yet.");
            return;
        }
        Student s = selectStudent();
        if (s == null) return;
        students.remove(s);
        System.out.println("Removed " + s.getName() + ".");
    }

    // ---------- Feature: full summary report ----------
    private void displaySummaryReport() {
        if (students.isEmpty()) {
            System.out.println("No students to report on yet.");
            return;
        }

        System.out.println("\n=====================================================================");
        System.out.println("                         CLASS SUMMARY REPORT");
        System.out.println("=====================================================================");
        System.out.printf("%-15s %-10s %-10s %-10s %-8s %-8s%n",
                "Name", "Average", "Highest", "Lowest", "Grade", "#Scores");
        System.out.println("---------------------------------------------------------------------");

        double classTotal = 0;
        int studentsWithScores = 0;
        Student topStudent = null;
        Student bottomStudent = null;

        for (Student s : students) {
            String avgStr = s.getScores().isEmpty() ? "N/A" : String.format("%.2f", s.getAverage());
            String highStr = s.getScores().isEmpty() ? "N/A" : String.format("%.2f", s.getHighest());
            String lowStr = s.getScores().isEmpty() ? "N/A" : String.format("%.2f", s.getLowest());
            String gradeStr = s.getScores().isEmpty() ? "-" : s.getLetterGrade();

            System.out.printf("%-15s %-10s %-10s %-10s %-8s %-8d%n",
                    s.getName(), avgStr, highStr, lowStr, gradeStr, s.getScores().size());

            if (!s.getScores().isEmpty()) {
                classTotal += s.getAverage();
                studentsWithScores++;
                if (topStudent == null || s.getAverage() > topStudent.getAverage()) topStudent = s;
                if (bottomStudent == null || s.getAverage() < bottomStudent.getAverage()) bottomStudent = s;
            }
        }

        System.out.println("---------------------------------------------------------------------");
        if (studentsWithScores > 0) {
            System.out.printf("Class average (of student averages): %.2f%n", classTotal / studentsWithScores);
            System.out.println("Top performer   : " + topStudent.getName()
                    + String.format(" (%.2f)", topStudent.getAverage()));
            System.out.println("Needs attention : " + bottomStudent.getName()
                    + String.format(" (%.2f)", bottomStudent.getAverage()));
        } else {
            System.out.println("No scores recorded yet for any student.");
        }
        System.out.println("Total students   : " + students.size());
        System.out.println("=====================================================================");
    }

    // ---------- Helpers ----------
    private Student findStudent(String name) {
        for (Student s : students) {
            if (s.getName().equalsIgnoreCase(name)) return s;
        }
        return null;
    }

    private Student selectStudent() {
        System.out.println("Students:");
        for (int i = 0; i < students.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + students.get(i).getName());
        }
        System.out.print("Enter student number (0 to cancel): ");
        int idx = readInt(0, students.size());
        if (idx == 0) return null;
        return students.get(idx - 1);
    }

    private int readInt(int min, int max) {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(line);
                if (value < min || value > max) {
                    System.out.print("Enter a number between " + min + " and " + max + ": ");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid number, try again: ");
            }
        }
    }

    private double readScore(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                double value = Double.parseDouble(line);
                if (value < 0 || value > 100) {
                    System.out.print("Score should be between 0 and 100. ");
                    continue;
                }
                return value;
            } catch (NumberFormatException e) {
                System.out.print("Invalid score. ");
            }
        }
    }
}
