import java.util.ArrayList;
import java.util.Scanner;

/**
 * ============================================================
 *  Student Grade Tracker
 *  A simple console-based Java application to manage students
 *  and their grades, and to generate summary/statistics reports.
 *
 *  CodeAlpha Internship Project
 * ============================================================
 */
public class StudentGradeTracker {

    // ------------------------------------------------------------
    // Inner class: Student
    // Represents a single student with a name, ID, and a list of grades.
    // ------------------------------------------------------------
    static class Student {
        private String name;
        private String id;
        private ArrayList<Double> grades;

        // Constructor: creates a new student with an empty grade list
        public Student(String name, String id) {
            this.name = name;
            this.id = id;
            this.grades = new ArrayList<>();
        }

        public String getName() {
            return name;
        }

        public String getId() {
            return id;
        }

        public ArrayList<Double> getGrades() {
            return grades;
        }

        // Adds a new grade/score to this student's record
        public void addGrade(double grade) {
            grades.add(grade);
        }

        // Computes the average of all grades for this student.
        // Returns 0.0 if the student has no grades yet (avoids division by zero).
        public double getAverage() {
            if (grades.isEmpty()) {
                return 0.0;
            }
            double sum = 0.0;
            for (double g : grades) {
                sum += g;
            }
            return sum / grades.size();
        }

        // Converts a numeric average into a letter grade
        public String getLetterGrade() {
            double avg = getAverage();
            if (avg >= 90) {
                return "A";
            } else if (avg >= 80) {
                return "B";
            } else if (avg >= 70) {
                return "C";
            } else if (avg >= 60) {
                return "D";
            } else {
                return "F";
            }
        }

        // Returns the highest individual grade this student has scored
        public double getHighestGrade() {
            if (grades.isEmpty()) return 0.0;
            double max = grades.get(0);
            for (double g : grades) {
                if (g > max) max = g;
            }
            return max;
        }

        // Returns the lowest individual grade this student has scored
        public double getLowestGrade() {
            if (grades.isEmpty()) return 0.0;
            double min = grades.get(0);
            for (double g : grades) {
                if (g < min) min = g;
            }
            return min;
        }

        // Builds a readable, comma-separated string of all grades
        public String gradesAsString() {
            if (grades.isEmpty()) {
                return "No grades yet";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < grades.size(); i++) {
                sb.append(String.format("%.1f", grades.get(i)));
                if (i != grades.size() - 1) {
                    sb.append(", ");
                }
            }
            return sb.toString();
        }
    }

    // ------------------------------------------------------------
    // Main program data & entry point
    // ------------------------------------------------------------
    private static ArrayList<Student> students = new ArrayList<>();
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        boolean running = true;

        System.out.println("=========================================");
        System.out.println("     WELCOME TO STUDENT GRADE TRACKER");
        System.out.println("=========================================");

        while (running) {
            printMenu();
            int choice = readIntInput("Enter your choice (1-5): ");

            switch (choice) {
                case 1:
                    addNewStudent();
                    break;
                case 2:
                    addGradeToStudent();
                    break;
                case 3:
                    viewAllStudentsDetailedReport();
                    break;
                case 4:
                    viewClassStatistics();
                    break;
                case 5:
                    running = false;
                    System.out.println("\nExiting Student Grade Tracker. Goodbye!");
                    break;
                default:
                    System.out.println("\nInvalid choice! Please enter a number between 1 and 5.\n");
            }
        }

        scanner.close();
    }

    // Displays the main interactive menu
    private static void printMenu() {
        System.out.println("\n----------------- MAIN MENU -----------------");
        System.out.println("1. Add New Student");
        System.out.println("2. Add Grade to Student");
        System.out.println("3. View All Students & Detailed Report");
        System.out.println("4. View Class Statistics (Average, Highest, Lowest)");
        System.out.println("5. Exit");
        System.out.println("----------------------------------------------");
    }

    // ------------------------------------------------------------
    // Menu Option 1: Add a new student to the system
    // ------------------------------------------------------------
    private static void addNewStudent() {
        System.out.println("\n-- Add New Student --");

        System.out.print("Enter student name: ");
        String name = scanner.nextLine().trim();

        if (name.isEmpty()) {
            System.out.println("Student name cannot be empty. Operation cancelled.");
            return;
        }

        System.out.print("Enter student ID/roll number: ");
        String id = scanner.nextLine().trim();

        if (id.isEmpty()) {
            System.out.println("Student ID cannot be empty. Operation cancelled.");
            return;
        }

        // Check for duplicate ID
        if (findStudentById(id) != null) {
            System.out.println("A student with ID \"" + id + "\" already exists. Operation cancelled.");
            return;
        }

        Student newStudent = new Student(name, id);
        students.add(newStudent);
        System.out.println("Student \"" + name + "\" (ID: " + id + ") added successfully!");
    }

    // ------------------------------------------------------------
    // Menu Option 2: Add a grade/score to an existing student
    // ------------------------------------------------------------
    private static void addGradeToStudent() {
        if (students.isEmpty()) {
            System.out.println("\nNo students found. Please add a student first (Option 1).");
            return;
        }

        System.out.println("\n-- Add Grade to Student --");
        System.out.print("Enter student ID: ");
        String id = scanner.nextLine().trim();

        Student student = findStudentById(id);
        if (student == null) {
            System.out.println("No student found with ID \"" + id + "\".");
            return;
        }

        double grade = readDoubleInput("Enter grade/score (0-100) for " + student.getName() + ": ");

        if (grade < 0 || grade > 100) {
            System.out.println("Grade must be between 0 and 100. Operation cancelled.");
            return;
        }

        student.addGrade(grade);
        System.out.println("Grade " + grade + " added for " + student.getName() + ".");
    }

    // ------------------------------------------------------------
    // Menu Option 3: Show a detailed, formatted report for every student
    // ------------------------------------------------------------
    private static void viewAllStudentsDetailedReport() {
        if (students.isEmpty()) {
            System.out.println("\nNo students found. Please add a student first (Option 1).");
            return;
        }

        System.out.println("\n===================== DETAILED STUDENT REPORT =====================");
        System.out.printf("%-10s %-15s %-10s %-10s %-30s%n",
                "ID", "Name", "Average", "Letter", "Scores");
        System.out.println("---------------------------------------------------------------------");

        for (Student s : students) {
            System.out.printf("%-10s %-15s %-10.2f %-10s %-30s%n",
                    s.getId(),
                    s.getName(),
                    s.getAverage(),
                    s.getLetterGrade(),
                    s.gradesAsString());
        }
        System.out.println("=======================================================================");

        // Show overall class statistics right after the individual report
        printClassStatisticsBlock();
    }

    // ------------------------------------------------------------
    // Menu Option 4: Show only the overall class statistics
    // ------------------------------------------------------------
    private static void viewClassStatistics() {
        if (students.isEmpty()) {
            System.out.println("\nNo students found. Please add a student first (Option 1).");
            return;
        }
        printClassStatisticsBlock();
    }

    // Computes and prints class-wide average, highest, and lowest scores
    // across ALL grades of ALL students.
    private static void printClassStatisticsBlock() {
        double total = 0.0;
        int count = 0;
        double highest = Double.NEGATIVE_INFINITY;
        double lowest = Double.POSITIVE_INFINITY;
        String topStudent = "N/A";
        String bottomStudent = "N/A";

        for (Student s : students) {
            for (double g : s.getGrades()) {
                total += g;
                count++;

                if (g > highest) {
                    highest = g;
                    topStudent = s.getName();
                }
                if (g < lowest) {
                    lowest = g;
                    bottomStudent = s.getName();
                }
            }
        }

        System.out.println("\n-------------------- CLASS STATISTICS --------------------");
        if (count == 0) {
            System.out.println("No grades have been entered yet.");
        } else {
            double classAverage = total / count;
            System.out.printf("Total Students        : %d%n", students.size());
            System.out.printf("Total Grades Recorded  : %d%n", count);
            System.out.printf("Class Average Score    : %.2f%n", classAverage);
            System.out.printf("Highest Score           : %.2f (by %s)%n", highest, topStudent);
            System.out.printf("Lowest Score            : %.2f (by %s)%n", lowest, bottomStudent);
        }
        System.out.println("------------------------------------------------------------");
    }

    // ------------------------------------------------------------
    // Helper: Search for a student by their ID
    // Returns the Student object if found, otherwise null.
    // ------------------------------------------------------------
    private static Student findStudentById(String id) {
        for (Student s : students) {
            if (s.getId().equalsIgnoreCase(id)) {
                return s;
            }
        }
        return null;
    }

    // ------------------------------------------------------------
    // Input helper methods (handle invalid input gracefully)
    // ------------------------------------------------------------

    // Reads an integer from the console; re-prompts on invalid input
    private static int readIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a whole number.");
            }
        }
    }

    // Reads a double from the console; re-prompts on invalid input
    private static double readDoubleInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Double.parseDouble(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric value.");
            }
        }
    }
}
