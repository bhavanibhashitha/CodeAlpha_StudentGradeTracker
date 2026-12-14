import java.util.ArrayList;
import java.util.Collections;
import java.util.Scanner;

/**
 * TASK 1: Student Grade Tracker (console based)
 * - Input and manage student grades (ArrayList)
 * - Average, highest and lowest scores (per student and for the whole class)
 * - Summary report of all students
 *
 * Compile: javac StudentGradeTracker.java
 * Run    : java StudentGradeTracker
 */
public class StudentGradeTracker {

    // ---------------------------------------------------------------- model
    static class Student {
        private final String name;
        private final ArrayList<Double> grades = new ArrayList<>();

        Student(String name) { this.name = name; }

        String getName()               { return name; }
        ArrayList<Double> getGrades()  { return grades; }
        void addGrade(double g)        { grades.add(g); }
        boolean hasGrades()            { return !grades.isEmpty(); }

        double average() {
            if (grades.isEmpty()) return 0;
            double sum = 0;
            for (double g : grades) sum += g;
            return sum / grades.size();
        }
        double highest() { return grades.isEmpty() ? 0 : Collections.max(grades); }
        double lowest()  { return grades.isEmpty() ? 0 : Collections.min(grades); }

        String letter() {
            double a = average();
            if (a >= 90) return "A";
            if (a >= 80) return "B";
            if (a >= 70) return "C";
            if (a >= 60) return "D";
            return "F";
        }
    }

    // ---------------------------------------------------------------- state
    private final ArrayList<Student> students = new ArrayList<>();
    private final Scanner in = new Scanner(System.in);

    // ---------------------------------------------------------------- input helpers
    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) {            // end of input -> leave cleanly
            System.out.println("\nGoodbye!");
            System.exit(0);
        }
        return in.nextLine().trim();
    }

    /** Parses a score between 0 and 100, returns null if invalid. */
    private static Double parseScore(String s) {
        try {
            double v = Double.parseDouble(s);
            return (v >= 0 && v <= 100) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Student findStudent(String name) {
        for (Student s : students)
            if (s.getName().equalsIgnoreCase(name)) return s;
        return null;
    }

    // ---------------------------------------------------------------- actions
    private void addStudent() {
        String name = ask("Student name: ");
        if (name.isEmpty()) { System.out.println("Name cannot be empty."); return; }
        if (findStudent(name) != null) { System.out.println("Student already exists."); return; }

        Student st = new Student(name);
        String line = ask("Enter grades (0-100) separated by spaces, or press Enter to skip: ");
        if (!line.isEmpty()) {
            for (String tok : line.split("[\\s,]+")) {
                Double g = parseScore(tok);
                if (g == null) { System.out.println("Ignored invalid grade: " + tok); continue; }
                st.addGrade(g);
            }
        }
        students.add(st);
        System.out.println("Student added: " + name + " (" + st.getGrades().size() + " grade(s)).");
    }

    private void addGrade() {
        Student st = findStudent(ask("Student name: "));
        if (st == null) { System.out.println("Student not found."); return; }
        Double g = parseScore(ask("Grade (0-100): "));
        if (g == null) { System.out.println("Invalid grade. Must be a number from 0 to 100."); return; }
        st.addGrade(g);
        System.out.printf("Grade %.2f added to %s.%n", g, st.getName());
    }

    private void removeStudent() {
        Student st = findStudent(ask("Student name to remove: "));
        if (st == null) { System.out.println("Student not found."); return; }
        students.remove(st);
        System.out.println("Removed " + st.getName() + ".");
    }

    private void showStudent() {
        Student st = findStudent(ask("Student name: "));
        if (st == null) { System.out.println("Student not found."); return; }
        System.out.println("Name   : " + st.getName());
        System.out.println("Grades : " + (st.hasGrades() ? st.getGrades() : "none"));
        if (st.hasGrades()) {
            System.out.printf("Average: %.2f  Highest: %.2f  Lowest: %.2f  Letter: %s%n",
                    st.average(), st.highest(), st.lowest(), st.letter());
        }
    }

    private void summaryReport() {
        if (students.isEmpty()) { System.out.println("No students recorded yet."); return; }

        String line = "-".repeat(72);
        System.out.println("\n" + line);
        System.out.println("                      STUDENT SUMMARY REPORT");
        System.out.println(line);
        System.out.printf("%-20s %7s %9s %9s %9s %6s%n", "Name", "Grades", "Average", "Highest", "Lowest", "Grade");
        System.out.println(line);

        double total = 0, hi = Double.NEGATIVE_INFINITY, lo = Double.POSITIVE_INFINITY;
        int count = 0;
        String hiName = "", loName = "";
        Student top = null;

        for (Student s : students) {
            if (s.hasGrades()) {
                System.out.printf("%-20s %7d %9.2f %9.2f %9.2f %6s%n",
                        s.getName(), s.getGrades().size(), s.average(), s.highest(), s.lowest(), s.letter());
                for (double g : s.getGrades()) {
                    total += g; count++;
                    if (g > hi) { hi = g; hiName = s.getName(); }
                    if (g < lo) { lo = g; loName = s.getName(); }
                }
                if (top == null || s.average() > top.average()) top = s;
            } else {
                System.out.printf("%-20s %7d %9s %9s %9s %6s%n", s.getName(), 0, "-", "-", "-", "-");
            }
        }
        System.out.println(line);
        System.out.println("Total students : " + students.size());
        if (count > 0) {
            System.out.printf("Class average  : %.2f%n", total / count);
            System.out.printf("Highest score  : %.2f (%s)%n", hi, hiName);
            System.out.printf("Lowest score   : %.2f (%s)%n", lo, loName);
            System.out.printf("Top student    : %s (average %.2f)%n", top.getName(), top.average());
        } else {
            System.out.println("No grades have been entered yet.");
        }
        System.out.println(line);
    }

    // ---------------------------------------------------------------- main loop
    public void run() {
        System.out.println("=== STUDENT GRADE TRACKER ===");
        while (true) {
            System.out.println("\n1. Add student");
            System.out.println("2. Add grade to a student");
            System.out.println("3. Remove student");
            System.out.println("4. View a student");
            System.out.println("5. Summary report");
            System.out.println("0. Exit");
            switch (ask("Choose an option: ")) {
                case "1": addStudent();    break;
                case "2": addGrade();      break;
                case "3": removeStudent(); break;
                case "4": showStudent();   break;
                case "5": summaryReport(); break;
                case "0": System.out.println("Goodbye!"); return;
                default:  System.out.println("Invalid option, try again.");
            }
        }
    }

    public static void main(String[] args) {
        new StudentGradeTracker().run();
    }
}
