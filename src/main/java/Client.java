import dto.*;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Scanner;

import static dto.RequestAction.*;

public class Client {

    public static final String HOST_NAME = "localhost";
    public static final int PORT = 8080;

    private static boolean isAuthenticated = false;
    private static StudentDTO student;

    private static final Scanner scanner = new Scanner(System.in);
    private static int choice = -1;

    public static void main(String[] args) {

        try (Socket socket = new Socket(HOST_NAME, PORT)) {

            ObjectOutputStream toServer = new ObjectOutputStream(socket.getOutputStream());
            ObjectInputStream fromServer = new ObjectInputStream(socket.getInputStream());

            System.out.println("\nStudents Grading System\n");

            while (!isAuthenticated) {
                Request request = new Request(LOGIN, loginPrompt());
                toServer.writeObject(request);
                toServer.flush();
                Response response = (Response) fromServer.readObject();
                if (!response.isError()) {
                    student = (StudentDTO) response.getPayload();
                    isAuthenticated = true;
                } else {
                    System.out.println(response.getErrorMsg());
                }
            }

            showWelcome();

            while (true) {
                Request request = mainPrompt();
                if (request == null) {
                    break;
                }
                toServer.writeObject(request);
                toServer.flush();

                Response response = (Response) fromServer.readObject();

                if (response.isError()) {
                    System.out.println(response.getErrorMsg());
                    continue;
                }
                if (choice == 1) {
                    List<CourseRegistrationDTO> studentCourses = (List<CourseRegistrationDTO>) response.getPayload();
                    showCoursesList(studentCourses);
                } else if (choice == 2) {
                    CourseSummaryDTO courseStatistics = (CourseSummaryDTO) response.getPayload();
                    showCourseDetails(courseStatistics);
                } else {
                    fromServer.close();
                    toServer.close();
                    socket.close();
                }

            }

        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    private static LoginRequest loginPrompt() {
        System.out.print("Student Number: ");
        String stdNum = scanner.next();
        System.out.print("Password: ");
        String password = scanner.next();
        System.out.println();
        return new LoginRequest(stdNum, password);
    }

    private static Request mainPrompt() {
        System.out.println("1- Show Registered courses");
        System.out.println("2- Show Course Details");
        System.out.println("3- Logout");
        System.out.print("Enter option number: ");
        choice = scanner.nextInt();
        switch (choice) {
            case 1:
                return new Request(SHOW_REGISTERED_COURSES, student.getNumber());
            case 2:
                System.out.print("Enter course number: ");
                String courseNum = scanner.next();
                return new Request(SHOW_COURSE_STATISTICS, courseNum);
            default:
                return null;
        }
    }

    private static void showCoursesList(List<CourseRegistrationDTO> courses) {
        System.out.println("\n***********************************************");
        courses.forEach(course -> System.out.printf("Course Number: %s \t Course Name: %s \t Grade: %s \n", course.getCourseNumber(), course.getCourseName(), course.getGrade()));
        System.out.println("***********************************************\n");
    }

    private static void showCourseDetails(CourseSummaryDTO course) {
        System.out.println("\n***********************************************");
        System.out.printf("%s-%s\n", course.getCourseNumber(), course.getCourseName());
        System.out.printf("Grades Average: %s\n", course.getAverage());
        System.out.printf("Grades Median: %s\n", course.getMedian());
        System.out.printf("Highest Grade: %s\n", course.getHighestMark());
        System.out.printf("Lowest Grade: %s\n", course.getLowestMark());
        System.out.println("***********************************************\n");
    }

    private static void showWelcome() {
        System.out.println("***********************************************");
        System.out.println("Welcome, " + student.getFirstname() + " " + student.getLastname());
        System.out.println("Student Number: " + student.getNumber());
        System.out.println("Email: " + student.getEmail());
        System.out.println("Major: " + student.getMajor());
        System.out.println("Level " + student.getLevel());
        System.out.println("***********************************************\n");

    }

}
