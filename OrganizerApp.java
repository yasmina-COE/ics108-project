import java.time.chrono.IsoChronology;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;

public class OrganizerApp extends Application {

    private static final DateTimeFormatter DATE_FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private Organizer organizer;

    private TextField courseNameField;
    private TextField courseCodeField;
    private TextField instructorField;
    private TextField creditHoursField;
    private ListView<String> courseList;

    private DatePicker searchDateField;
    private ListView<String> searchResults;

    private TextField sessionTitleField;
    private ComboBox<String> sessionCourseBox;
    private TextField sessionDurationField;
    private DatePicker sessionDateField;
    private ComboBox<String> sessionHourBox;
    private ComboBox<String> sessionMinuteBox;
    private ComboBox<String> sessionAmPmBox;

    private TextField deadlineTitleField;
    private ComboBox<String> deadlineCourseBox;
    private DatePicker deadlineDateField;
    private ComboBox<String> deadlineHourBox;
    private ComboBox<String> deadlineMinuteBox;
    private ComboBox<String> deadlineAmPmBox;
    private ComboBox<String> deadlinePriorityBox;

    private TextField examTitleField;
    private ComboBox<String> examCourseBox;
    private ComboBox<String> examTypeBox;
    private DatePicker examDateField;
    private ComboBox<String> examHourBox;
    private ComboBox<String> examMinuteBox;
    private ComboBox<String> examAmPmBox;
    private ComboBox<String> examPriorityBox;

    private TextField personalTitleField;
    private DatePicker personalDateField;
    private ComboBox<String> personalHourBox;
    private ComboBox<String> personalMinuteBox;
    private ComboBox<String> personalAmPmBox;
    private TextField personalLocationField;
    private TextArea personalDescriptionArea;
    private ComboBox<String> personalCategoryBox;

    private TextField socialTitleField;
    private DatePicker socialDateField;
    private ComboBox<String> socialHourBox;
    private ComboBox<String> socialMinuteBox;
    private ComboBox<String> socialAmPmBox;
    private TextField socialLocationField;
    private TextArea socialDescriptionArea;
    private TextField personNameField;
    private ListView<String> peopleList;

    @Override
    public void start(Stage stage) {

        organizer = new Organizer();

        TabPane tabPane = new TabPane();

        tabPane.getTabs().addAll(
                createCoursesTab(),
                createSearchTab(),
                createStudySessionsTab(),
                createDeadlineTab(),
                createExamTab(),
                createPersonalEventTab(),
                createSocialEventTab()
        );

        Scene scene = new Scene(tabPane, 700, 600);


        scene.getStylesheets().add(
                getClass()
                        .getResource("style.css")
                        .toExternalForm()
        );

        stage.setTitle("Student Activity Organizer");
        stage.setScene(scene);
        stage.show();
    }

    private Tab createCoursesTab() {

        Tab tab = new Tab("Courses");
        tab.setClosable(false);

        GridPane grid = createGrid();

        courseNameField = new TextField();
        courseCodeField = new TextField();
        instructorField = new TextField();
        creditHoursField = new TextField();
        courseList = new ListView<>();

        Button addButton = new Button("Add Course");

        grid.add(new Label("Course Name:"), 0, 0);
        grid.add(courseNameField, 1, 0);

        grid.add(new Label("Course Code:"), 0, 1);
        grid.add(courseCodeField, 1, 1);

        grid.add(new Label("Instructor:"), 0, 2);
        grid.add(instructorField, 1, 2);

        grid.add(new Label("Credit Hours:"), 0, 3);
        grid.add(creditHoursField, 1, 3);

        grid.add(addButton, 1, 4);
        grid.add(courseList, 0, 5, 2, 1);

        addButton.setOnAction(event -> {

            try {
                int creditHours =
                        Integer.parseInt(creditHoursField.getText());

                Course course = new Course(
                        courseNameField.getText(),
                        courseCodeField.getText(),
                        instructorField.getText(),
                        creditHours
                );

                organizer.addCourse(course);

                refreshCourseList();
                refreshCourseBoxes();

                courseNameField.clear();
                courseCodeField.clear();
                instructorField.clear();
                creditHoursField.clear();

                showInfo("Course added successfully");

            } catch (NumberFormatException e) {
                showError("Credit hours must be a number");

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createSearchTab() {

        Tab tab = new Tab("Search by Day");
        tab.setClosable(false);

        GridPane grid = createGrid();

        searchDateField = createDatePicker();
        searchResults = new ListView<>();

        Button searchButton = new Button("Search");

        grid.add(new Label("Date:"), 0, 0);
        grid.add(searchDateField, 1, 0);

        grid.add(searchButton, 1, 1);
        grid.add(searchResults, 0, 2, 2, 1);

        searchButton.setOnAction(event -> {

            try {
                ArrayList<ScheduledItem> result =
                        organizer.getItemsForDate(
                                getDate(searchDateField)
                        );

                searchResults.getItems().clear();

                if (result.isEmpty()) {
                    searchResults.getItems().add(
                            "No activities on this date"
                    );
                } else {
                    for (ScheduledItem item : result) {
                        searchResults.getItems().add(
                                item.toString()
                        );
                    }
                }

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createStudySessionsTab() {

        Tab tab = new Tab("Study Sessions");
        tab.setClosable(false);

        GridPane grid = createGrid();

        sessionTitleField = new TextField();
        sessionCourseBox = new ComboBox<>();
        sessionDurationField = new TextField();
        sessionDateField = createDatePicker();

        sessionHourBox = new ComboBox<>();
        sessionMinuteBox = new ComboBox<>();
        sessionAmPmBox = new ComboBox<>();

        HBox timeBoxes = createTimeBoxes(
                sessionHourBox,
                sessionMinuteBox,
                sessionAmPmBox
        );

        refreshCourseBoxes();

        Button addButton = new Button("Add Study Session");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(sessionTitleField, 1, 0);

        grid.add(new Label("Course:"), 0, 1);
        grid.add(sessionCourseBox, 1, 1);

        grid.add(new Label("Duration:"), 0, 2);
        grid.add(sessionDurationField, 1, 2);

        grid.add(new Label("Date:"), 0, 3);
        grid.add(sessionDateField, 1, 3);

        grid.add(new Label("Time:"), 0, 4);
        grid.add(timeBoxes, 1, 4);

        grid.add(addButton, 1, 5);

        addButton.setOnAction(event -> {

            try {
                if (sessionCourseBox.getValue() == null) {
                    showError("Please select a course");
                    return;
                }

                int duration =
                        Integer.parseInt(
                                sessionDurationField.getText()
                        );

                Course course = organizer.findCourseByCode(
                        sessionCourseBox.getValue()
                );

                StudySession session = new StudySession(
                        sessionTitleField.getText(),
                        course,
                        duration,
                        getDate(sessionDateField),
                        getTime(
                                sessionHourBox,
                                sessionMinuteBox,
                                sessionAmPmBox
                        )
                );

                organizer.addItem(session);

                showInfo("Study session added successfully");

                sessionTitleField.clear();
                sessionCourseBox.setValue(null);
                sessionDurationField.clear();
                sessionDateField.setValue(null);

                clearTimeBoxes(
                        sessionHourBox,
                        sessionMinuteBox,
                        sessionAmPmBox
                );

            } catch (NumberFormatException e) {
                showError("Duration must be a number");

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createDeadlineTab() {

        Tab tab = new Tab("Deadlines");
        tab.setClosable(false);

        GridPane grid = createGrid();

        deadlineTitleField = new TextField();
        deadlineCourseBox = new ComboBox<>();
        deadlineDateField = createDatePicker();

        deadlineHourBox = new ComboBox<>();
        deadlineMinuteBox = new ComboBox<>();
        deadlineAmPmBox = new ComboBox<>();

        HBox timeBoxes = createTimeBoxes(
                deadlineHourBox,
                deadlineMinuteBox,
                deadlineAmPmBox
        );

        deadlinePriorityBox = new ComboBox<>();

        deadlinePriorityBox.getItems().addAll(
                Deadlines.HIGH,
                Deadlines.MID,
                Deadlines.LOW
        );

        refreshCourseBoxes();

        Button addButton = new Button("Add Deadline");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(deadlineTitleField, 1, 0);

        grid.add(new Label("Course:"), 0, 1);
        grid.add(deadlineCourseBox, 1, 1);

        grid.add(new Label("Due Date:"), 0, 2);
        grid.add(deadlineDateField, 1, 2);

        grid.add(new Label("Due Time:"), 0, 3);
        grid.add(timeBoxes, 1, 3);

        grid.add(new Label("Priority:"), 0, 4);
        grid.add(deadlinePriorityBox, 1, 4);

        grid.add(addButton, 1, 5);

        addButton.setOnAction(event -> {

            try {
                if (deadlineCourseBox.getValue() == null) {
                    showError("Please select a course");
                    return;
                }

                Course course = organizer.findCourseByCode(
                        deadlineCourseBox.getValue()
                );

                Deadlines deadline = new Deadlines(
                        deadlineTitleField.getText(),
                        course,
                        getDate(deadlineDateField),
                        getTime(
                                deadlineHourBox,
                                deadlineMinuteBox,
                                deadlineAmPmBox
                        ),
                        deadlinePriorityBox.getValue()
                );

                organizer.addItem(deadline);

                showInfo("Deadline added successfully");

                deadlineTitleField.clear();
                deadlineCourseBox.setValue(null);
                deadlineDateField.setValue(null);
                deadlinePriorityBox.setValue(null);

                clearTimeBoxes(
                        deadlineHourBox,
                        deadlineMinuteBox,
                        deadlineAmPmBox
                );

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createExamTab() {

        Tab tab = new Tab("Exams");
        tab.setClosable(false);

        GridPane grid = createGrid();

        examTitleField = new TextField();
        examCourseBox = new ComboBox<>();
        examTypeBox = new ComboBox<>();
        examDateField = createDatePicker();

        examHourBox = new ComboBox<>();
        examMinuteBox = new ComboBox<>();
        examAmPmBox = new ComboBox<>();

        HBox timeBoxes = createTimeBoxes(
                examHourBox,
                examMinuteBox,
                examAmPmBox
        );

        examPriorityBox = new ComboBox<>();

        examTypeBox.getItems().addAll(
                Exams.MAJOR,
                Exams.MIDTERM,
                Exams.QUIZ,
                Exams.FINAL
        );

        examPriorityBox.getItems().addAll(
                Exams.HIGH,
                Exams.MID,
                Exams.LOW
        );

        refreshCourseBoxes();

        Button addButton = new Button("Add Exam");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(examTitleField, 1, 0);

        grid.add(new Label("Course:"), 0, 1);
        grid.add(examCourseBox, 1, 1);

        grid.add(new Label("Exam Type:"), 0, 2);
        grid.add(examTypeBox, 1, 2);

        grid.add(new Label("Date:"), 0, 3);
        grid.add(examDateField, 1, 3);

        grid.add(new Label("Time:"), 0, 4);
        grid.add(timeBoxes, 1, 4);

        grid.add(new Label("Priority:"), 0, 5);
        grid.add(examPriorityBox, 1, 5);

        grid.add(addButton, 1, 6);

        addButton.setOnAction(event -> {

            try {
                if (examCourseBox.getValue() == null) {
                    showError("Please select a course");
                    return;
                }

                Course course = organizer.findCourseByCode(
                        examCourseBox.getValue()
                );

                Exams exam = new Exams(
                        examTitleField.getText(),
                        course,
                        examTypeBox.getValue(),
                        getDate(examDateField),
                        getTime(
                                examHourBox,
                                examMinuteBox,
                                examAmPmBox
                        ),
                        examPriorityBox.getValue()
                );

                organizer.addItem(exam);

                showInfo("Exam added successfully");

                examTitleField.clear();
                examCourseBox.setValue(null);
                examTypeBox.setValue(null);
                examDateField.setValue(null);
                examPriorityBox.setValue(null);

                clearTimeBoxes(
                        examHourBox,
                        examMinuteBox,
                        examAmPmBox
                );

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createPersonalEventTab() {

        Tab tab = new Tab("Personal Events");
        tab.setClosable(false);

        GridPane grid = createGrid();

        personalTitleField = new TextField();
        personalDateField = createDatePicker();

        personalHourBox = new ComboBox<>();
        personalMinuteBox = new ComboBox<>();
        personalAmPmBox = new ComboBox<>();

        HBox timeBoxes = createTimeBoxes(
                personalHourBox,
                personalMinuteBox,
                personalAmPmBox
        );

        personalLocationField = new TextField();
        personalDescriptionArea = new TextArea();
        personalCategoryBox = new ComboBox<>();

        personalDescriptionArea.setPrefRowCount(3);

        personalCategoryBox.getItems().addAll(
                PersonalEvent.HEALTH,
                PersonalEvent.FAMILY,
                PersonalEvent.ERRAND,
                PersonalEvent.HOBBY
        );

        Button addButton = new Button("Add Personal Event");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(personalTitleField, 1, 0);

        grid.add(new Label("Date:"), 0, 1);
        grid.add(personalDateField, 1, 1);

        grid.add(new Label("Time:"), 0, 2);
        grid.add(timeBoxes, 1, 2);

        grid.add(new Label("Location:"), 0, 3);
        grid.add(personalLocationField, 1, 3);

        grid.add(new Label("Description:"), 0, 4);
        grid.add(personalDescriptionArea, 1, 4);

        grid.add(new Label("Category:"), 0, 5);
        grid.add(personalCategoryBox, 1, 5);

        grid.add(addButton, 1, 6);

        addButton.setOnAction(event -> {

            try {
                PersonalEvent personalEvent =
                        new PersonalEvent(
                                personalTitleField.getText(),
                                getDate(personalDateField),
                                getTime(
                                        personalHourBox,
                                        personalMinuteBox,
                                        personalAmPmBox
                                ),
                                personalLocationField.getText(),
                                personalDescriptionArea.getText(),
                                personalCategoryBox.getValue()
                        );

                organizer.addItem(personalEvent);

                showInfo("Personal event added successfully");

                personalTitleField.clear();
                personalDateField.setValue(null);
                personalLocationField.clear();
                personalDescriptionArea.clear();
                personalCategoryBox.setValue(null);

                clearTimeBoxes(
                        personalHourBox,
                        personalMinuteBox,
                        personalAmPmBox
                );

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        tab.setContent(grid);
        return tab;
    }

    private Tab createSocialEventTab() {

        Tab tab = new Tab("Social Events");
        tab.setClosable(false);

        GridPane grid = createGrid();

        socialTitleField = new TextField();
        socialDateField = createDatePicker();

        socialHourBox = new ComboBox<>();
        socialMinuteBox = new ComboBox<>();
        socialAmPmBox = new ComboBox<>();

        HBox timeBoxes = createTimeBoxes(
                socialHourBox,
                socialMinuteBox,
                socialAmPmBox
        );

        socialLocationField = new TextField();
        socialDescriptionArea = new TextArea();
        personNameField = new TextField();
        peopleList = new ListView<>();

        socialDescriptionArea.setPrefRowCount(3);

        Button addPersonButton = new Button("Add Person");
        Button addEventButton = new Button("Add Social Event");

        grid.add(new Label("Title:"), 0, 0);
        grid.add(socialTitleField, 1, 0);

        grid.add(new Label("Date:"), 0, 1);
        grid.add(socialDateField, 1, 1);

        grid.add(new Label("Time:"), 0, 2);
        grid.add(timeBoxes, 1, 2);

        grid.add(new Label("Location:"), 0, 3);
        grid.add(socialLocationField, 1, 3);

        grid.add(new Label("Description:"), 0, 4);
        grid.add(socialDescriptionArea, 1, 4);

        grid.add(new Label("Person Name:"), 0, 5);
        grid.add(personNameField, 1, 5);

        grid.add(addPersonButton, 1, 6);
        grid.add(peopleList, 0, 7, 2, 1);
        grid.add(addEventButton, 1, 8);

        addPersonButton.setOnAction(event -> {

            String person = personNameField.getText().trim();

            if (person.isEmpty()) {
                showError("Person name cannot be empty");
                return;
            }

            if (peopleList.getItems().contains(person)) {
                showError("This person is already added");
                return;
            }

            peopleList.getItems().add(person);
            personNameField.clear();
        });

        addEventButton.setOnAction(event -> {

            try {
                SocialEvent socialEvent =
                        new SocialEvent(
                                socialTitleField.getText(),
                                getDate(socialDateField),
                                getTime(
                                        socialHourBox,
                                        socialMinuteBox,
                                        socialAmPmBox
                                ),
                                socialLocationField.getText(),
                                socialDescriptionArea.getText()
                        );

                for (String person : peopleList.getItems()) {
                    socialEvent.addPerson(person);
                }

                organizer.addItem(socialEvent);

                showInfo("Social event added successfully");

                socialTitleField.clear();
                socialDateField.setValue(null);
                socialLocationField.clear();
                socialDescriptionArea.clear();
                personNameField.clear();
                peopleList.getItems().clear();

                clearTimeBoxes(
                        socialHourBox,
                        socialMinuteBox,
                        socialAmPmBox
                );

            } catch (IllegalArgumentException e) {
                showError(e.getMessage());
            }
        });

        ScrollPane scrollPane = new ScrollPane(grid);
        scrollPane.setFitToWidth(true);

        tab.setContent(scrollPane);
        return tab;
    }

    private GridPane createGrid() {

        GridPane grid = new GridPane();

        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        return grid;
    }

    private DatePicker createDatePicker() {

        DatePicker picker = new DatePicker();

        picker.setChronology(IsoChronology.INSTANCE);

        return picker;
    }

    private String getDate(DatePicker picker) {

        if (picker.getValue() == null) {
            return null;
        }

        return picker.getValue().format(DATE_FORMATTER);
    }

    private HBox createTimeBoxes(
            ComboBox<String> hourBox,
            ComboBox<String> minuteBox,
            ComboBox<String> amPmBox) {

        for (int hour = 1; hour <= 12; hour++) {

            if (hour < 10) {
                hourBox.getItems().add("0" + hour);
            } else {
                hourBox.getItems().add("" + hour);
            }
        }

        for (int minute = 0; minute <= 55; minute += 5) {

            if (minute < 10) {
                minuteBox.getItems().add("0" + minute);
            } else {
                minuteBox.getItems().add("" + minute);
            }
        }

        amPmBox.getItems().addAll("AM", "PM");

        HBox box = new HBox(
                5,
                hourBox,
                minuteBox,
                amPmBox
        );

        return box;
    }

    private String getTime(
            ComboBox<String> hourBox,
            ComboBox<String> minuteBox,
            ComboBox<String> amPmBox) {

        if (hourBox.getValue() == null
                || minuteBox.getValue() == null
                || amPmBox.getValue() == null) {

            return null;
        }

        return hourBox.getValue()
                + ":"
                + minuteBox.getValue()
                + " "
                + amPmBox.getValue();
    }

    private void clearTimeBoxes(
            ComboBox<String> hourBox,
            ComboBox<String> minuteBox,
            ComboBox<String> amPmBox) {

        hourBox.setValue(null);
        minuteBox.setValue(null);
        amPmBox.setValue(null);
    }

    private void refreshCourseList() {

        courseList.getItems().clear();

        for (Course course : organizer.getCourses()) {

            courseList.getItems().add(
                    "Course: " + course.getCourseCode()
                            + " - " + course.getCourseName()
                            + "\nInstructor: "
                            + course.getInstructor()
                            + "\nCredit Hours: "
                            + course.getCreditHours()
            );
        }
    }

    private void refreshCourseBoxes() {

        fillCourseBox(sessionCourseBox);
        fillCourseBox(deadlineCourseBox);
        fillCourseBox(examCourseBox);
    }

    private void fillCourseBox(ComboBox<String> box) {

        if (box == null) {
            return;
        }

        box.getItems().clear();

        for (Course course : organizer.getCourses()) {
            box.getItems().add(
                    course.getCourseCode()
            );
        }
    }

    private void showError(String message) {

        Alert alert = new Alert(Alert.AlertType.ERROR);

        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    private void showInfo(String message) {

        Alert alert = new Alert(Alert.AlertType.INFORMATION);

        alert.setTitle("Information");
        alert.setHeaderText(null);
        alert.setContentText(message);

        alert.showAndWait();
    }

    public static void main(String[] args) {

        launch(args);
    }
}