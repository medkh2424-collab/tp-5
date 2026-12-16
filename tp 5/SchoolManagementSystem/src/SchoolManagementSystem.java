import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

import java.util.Optional;

public class SchoolManagementSystem extends Application {

    private final ObservableList<Student> students = FXCollections.observableArrayList();
    private final ObservableList<Teacher> teachers = FXCollections.observableArrayList();
    private final ObservableList<Grade> grades = FXCollections.observableArrayList();

    private ComboBox<Student> gradeStudentCombo;
    private TableView<Grade> gradeTable;

    @Override
    public void start(Stage stage) {
        seedData();

        Label header = new Label("School Management System");
        header.setFont(Font.font("System", FontWeight.BOLD, 16));
        header.setPadding(new Insets(10, 14, 10, 14));

        TabPane tabs = new TabPane();
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        tabs.getTabs().add(new Tab("Students", createStudentPane()));
        tabs.getTabs().add(new Tab("Teachers", createTeacherPane()));
        tabs.getTabs().add(new Tab("Grades", createGradePane()));

        BorderPane root = new BorderPane();
        root.setTop(new VBox(header, new Separator()));
        root.setCenter(tabs);

        stage.setTitle("School Management System");
        stage.setScene(new Scene(root, 860, 560));
        stage.centerOnScreen();
        stage.show();
    }

    private void seedData() {
        Student s1 = new Student("S001", "Amine Benali", 20, "amine.benali@school.edu", "Year 2 CS");
        Student s2 = new Student("S002", "Sara Mansouri", 19, "sara.mansouri@school.edu", "Year 1 CS");
        Student s3 = new Student("S003", "Yacine Kaci", 21, "yacine.kaci@school.edu", "Year 3 Math");
        students.addAll(s1, s2, s3);

        teachers.addAll(
                new Teacher("T001", "Dr. Karim Haddad", "Algorithms", "k.haddad@school.edu", "0550-12-34-56"),
                new Teacher("T002", "Prof. Nadia Toumi", "Mathematics", "n.toumi@school.edu", "0551-98-76-54")
        );

        grades.addAll(
                new Grade(s1, "Algorithms", 88.5, letterGrade(88.5)),
                new Grade(s2, "Java Programming", 92.0, letterGrade(92.0)),
                new Grade(s3, "Calculus", 74.0, letterGrade(74.0))
        );
    }

    // ==================== STUDENTS ====================

    private BorderPane createStudentPane() {
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField ageField = new TextField();
        TextField emailField = new TextField();
        TextField levelField = new TextField();

        GridPane form = makeGrid();
        form.add(new Label("Student ID:"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Full Name:"), 2, 0);
        form.add(nameField, 3, 0);
        form.add(new Label("Age:"), 0, 1);
        form.add(ageField, 1, 1);
        form.add(new Label("Email:"), 2, 1);
        form.add(emailField, 3, 1);
        form.add(new Label("Level:"), 0, 2);
        form.add(levelField, 1, 2);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear");
        HBox buttons = new HBox(8, addBtn, updateBtn, deleteBtn, clearBtn);

        TableView<Student> table = new TableView<>(students);
        TableColumn<Student, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> d.getValue().idProperty());
        idCol.setPrefWidth(90);

        TableColumn<Student, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(d -> d.getValue().nameProperty());
        nameCol.setPrefWidth(210);

        TableColumn<Student, Integer> ageCol = new TableColumn<>("Age");
        ageCol.setCellValueFactory(d -> d.getValue().ageProperty().asObject());
        ageCol.setPrefWidth(70);

        TableColumn<Student, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> d.getValue().emailProperty());
        emailCol.setPrefWidth(230);

        TableColumn<Student, String> levelCol = new TableColumn<>("Level");
        levelCol.setCellValueFactory(d -> d.getValue().levelProperty());
        levelCol.setPrefWidth(160);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(ageCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(levelCol);
        table.setPlaceholder(new Label("No students registered."));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, s) -> {
            if (s != null) {
                idField.setText(s.getId());
                nameField.setText(s.getName());
                ageField.setText(String.valueOf(s.getAge()));
                emailField.setText(s.getEmail());
                levelField.setText(s.getLevel());
            }
        });

        Runnable clear = () -> {
            idField.clear();
            nameField.clear();
            ageField.clear();
            emailField.clear();
            levelField.clear();
            table.getSelectionModel().clearSelection();
        };

        addBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String email = emailField.getText().trim();
            String level = levelField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || ageText.isEmpty() || email.isEmpty() || level.isEmpty()) {
                alert("Missing Fields", "Please fill in all student fields.");
                return;
            }
            Integer age = parseAge(ageText);
            if (age == null) return;
            if (existsStudentId(id, null)) {
                alert("Duplicate ID", "Student ID '" + id + "' already exists.");
                return;
            }

            students.add(new Student(id, name, age, email, level));
            clear.run();
        });

        updateBtn.setOnAction(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s == null) {
                alert("No Selection", "Select a student row first.");
                return;
            }
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String email = emailField.getText().trim();
            String level = levelField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || ageText.isEmpty() || email.isEmpty() || level.isEmpty()) {
                alert("Missing Fields", "Please fill in all student fields.");
                return;
            }
            Integer age = parseAge(ageText);
            if (age == null) return;
            if (existsStudentId(id, s)) {
                alert("Duplicate ID", "Another student already uses ID '" + id + "'.");
                return;
            }

            s.setId(id);
            s.setName(name);
            s.setAge(age);
            s.setEmail(email);
            s.setLevel(level);

            int idx = students.indexOf(s);
            if (idx >= 0) {
                Student selectedInGrades = gradeStudentCombo != null ? gradeStudentCombo.getValue() : null;
                students.set(idx, s);
                if (gradeStudentCombo != null && selectedInGrades != null) {
                    gradeStudentCombo.setValue(null);
                    gradeStudentCombo.setValue(selectedInGrades);
                }
            }
            table.refresh();
            if (gradeTable != null) gradeTable.refresh();
            clear.run();
        });

        deleteBtn.setOnAction(e -> {
            Student s = table.getSelectionModel().getSelectedItem();
            if (s == null) {
                alert("No Selection", "Select a student row first.");
                return;
            }
            if (!confirm("Delete student '" + s.getName() + "' and their grades?")) return;

            grades.removeIf(g -> g.getStudent() == s);
            students.remove(s);
            if (gradeStudentCombo != null && gradeStudentCombo.getValue() == s) {
                gradeStudentCombo.setValue(null);
            }
            clear.run();
        });

        clearBtn.setOnAction(e -> clear.run());

        VBox top = new VBox(10, makeTitle("Student Registration Form"), form, buttons);
        top.setPadding(new Insets(12));

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setCenter(table);
        BorderPane.setMargin(table, new Insets(0, 12, 12, 12));
        return pane;
    }

    // ==================== TEACHERS ====================

    private BorderPane createTeacherPane() {
        TextField idField = new TextField();
        TextField nameField = new TextField();
        TextField subjectField = new TextField();
        TextField emailField = new TextField();
        TextField phoneField = new TextField();

        GridPane form = makeGrid();
        form.add(new Label("Teacher ID:"), 0, 0);
        form.add(idField, 1, 0);
        form.add(new Label("Full Name:"), 2, 0);
        form.add(nameField, 3, 0);
        form.add(new Label("Subject:"), 0, 1);
        form.add(subjectField, 1, 1);
        form.add(new Label("Email:"), 2, 1);
        form.add(emailField, 3, 1);
        form.add(new Label("Phone:"), 0, 2);
        form.add(phoneField, 1, 2);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear");
        HBox buttons = new HBox(8, addBtn, updateBtn, deleteBtn, clearBtn);

        TableView<Teacher> table = new TableView<>(teachers);
        TableColumn<Teacher, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> d.getValue().idProperty());
        idCol.setPrefWidth(90);

        TableColumn<Teacher, String> nameCol = new TableColumn<>("Full Name");
        nameCol.setCellValueFactory(d -> d.getValue().nameProperty());
        nameCol.setPrefWidth(210);

        TableColumn<Teacher, String> subjectCol = new TableColumn<>("Subject");
        subjectCol.setCellValueFactory(d -> d.getValue().subjectProperty());
        subjectCol.setPrefWidth(160);

        TableColumn<Teacher, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> d.getValue().emailProperty());
        emailCol.setPrefWidth(210);

        TableColumn<Teacher, String> phoneCol = new TableColumn<>("Phone");
        phoneCol.setCellValueFactory(d -> d.getValue().phoneProperty());
        phoneCol.setPrefWidth(140);

        table.getColumns().add(idCol);
        table.getColumns().add(nameCol);
        table.getColumns().add(subjectCol);
        table.getColumns().add(emailCol);
        table.getColumns().add(phoneCol);
        table.setPlaceholder(new Label("No teachers added."));

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, t) -> {
            if (t != null) {
                idField.setText(t.getId());
                nameField.setText(t.getName());
                subjectField.setText(t.getSubject());
                emailField.setText(t.getEmail());
                phoneField.setText(t.getPhone());
            }
        });

        Runnable clear = () -> {
            idField.clear();
            nameField.clear();
            subjectField.clear();
            emailField.clear();
            phoneField.clear();
            table.getSelectionModel().clearSelection();
        };

        addBtn.setOnAction(e -> {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String subject = subjectField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || subject.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                alert("Missing Fields", "Please fill in all teacher fields.");
                return;
            }
            if (existsTeacherId(id, null)) {
                alert("Duplicate ID", "Teacher ID '" + id + "' already exists.");
                return;
            }

            teachers.add(new Teacher(id, name, subject, email, phone));
            clear.run();
        });

        updateBtn.setOnAction(e -> {
            Teacher t = table.getSelectionModel().getSelectedItem();
            if (t == null) {
                alert("No Selection", "Select a teacher row first.");
                return;
            }
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String subject = subjectField.getText().trim();
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || subject.isEmpty() || email.isEmpty() || phone.isEmpty()) {
                alert("Missing Fields", "Please fill in all teacher fields.");
                return;
            }
            if (existsTeacherId(id, t)) {
                alert("Duplicate ID", "Another teacher already uses ID '" + id + "'.");
                return;
            }

            t.setId(id);
            t.setName(name);
            t.setSubject(subject);
            t.setEmail(email);
            t.setPhone(phone);
            table.refresh();
            clear.run();
        });

        deleteBtn.setOnAction(e -> {
            Teacher t = table.getSelectionModel().getSelectedItem();
            if (t == null) {
                alert("No Selection", "Select a teacher row first.");
                return;
            }
            if (confirm("Delete teacher '" + t.getName() + "'?")) {
                teachers.remove(t);
                clear.run();
            }
        });

        clearBtn.setOnAction(e -> clear.run());

        VBox top = new VBox(10, makeTitle("Teacher Management"), form, buttons);
        top.setPadding(new Insets(12));

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setCenter(table);
        BorderPane.setMargin(table, new Insets(0, 12, 12, 12));
        return pane;
    }

    // ==================== GRADES ====================

    private BorderPane createGradePane() {
        gradeStudentCombo = new ComboBox<>(students);
        gradeStudentCombo.setPromptText("Select student");
        gradeStudentCombo.setPrefWidth(210);

        TextField subjectField = new TextField();
        TextField scoreField = new TextField();
        scoreField.setPromptText("0 - 100");

        GridPane form = makeGrid();
        form.add(new Label("Student:"), 0, 0);
        form.add(gradeStudentCombo, 1, 0);
        form.add(new Label("Subject:"), 2, 0);
        form.add(subjectField, 3, 0);
        form.add(new Label("Score (0-100):"), 0, 1);
        form.add(scoreField, 1, 1);

        Button addBtn = new Button("Add");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear");
        HBox buttons = new HBox(8, addBtn, updateBtn, deleteBtn, clearBtn);

        gradeTable = new TableView<>(grades);

        TableColumn<Grade, String> studentIdCol = new TableColumn<>("Student ID");
        studentIdCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getStudent() == null ? "" : d.getValue().getStudent().getId()
        ));
        studentIdCol.setPrefWidth(110);

        TableColumn<Grade, String> studentNameCol = new TableColumn<>("Student Name");
        studentNameCol.setCellValueFactory(d -> new ReadOnlyStringWrapper(
                d.getValue().getStudent() == null ? "" : d.getValue().getStudent().getName()
        ));
        studentNameCol.setPrefWidth(220);

        TableColumn<Grade, String> subjectCol = new TableColumn<>("Subject");
        subjectCol.setCellValueFactory(d -> d.getValue().subjectProperty());
        subjectCol.setPrefWidth(200);

        TableColumn<Grade, Double> scoreCol = new TableColumn<>("Score");
        scoreCol.setCellValueFactory(d -> d.getValue().scoreProperty().asObject());
        scoreCol.setPrefWidth(100);

        TableColumn<Grade, String> letterCol = new TableColumn<>("Letter");
        letterCol.setCellValueFactory(d -> d.getValue().letterProperty());
        letterCol.setPrefWidth(100);

        gradeTable.getColumns().add(studentIdCol);
        gradeTable.getColumns().add(studentNameCol);
        gradeTable.getColumns().add(subjectCol);
        gradeTable.getColumns().add(scoreCol);
        gradeTable.getColumns().add(letterCol);
        gradeTable.setPlaceholder(new Label("No grades recorded."));

        gradeTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, g) -> {
            if (g != null) {
                gradeStudentCombo.setValue(g.getStudent());
                subjectField.setText(g.getSubject());
                scoreField.setText(String.valueOf(g.getScore()));
            }
        });

        Runnable clear = () -> {
            gradeStudentCombo.setValue(null);
            subjectField.clear();
            scoreField.clear();
            gradeTable.getSelectionModel().clearSelection();
        };

        addBtn.setOnAction(e -> {
            Student s = gradeStudentCombo.getValue();
            String subject = subjectField.getText().trim();
            String scoreText = scoreField.getText().trim();

            if (s == null || subject.isEmpty() || scoreText.isEmpty()) {
                alert("Missing Fields", "Select a student and enter subject and score.");
                return;
            }
            Double score = parseScore(scoreText);
            if (score == null) return;

            grades.add(new Grade(s, subject, score, letterGrade(score)));
            clear.run();
        });

        updateBtn.setOnAction(e -> {
            Grade g = gradeTable.getSelectionModel().getSelectedItem();
            if (g == null) {
                alert("No Selection", "Select a grade row first.");
                return;
            }
            Student s = gradeStudentCombo.getValue();
            String subject = subjectField.getText().trim();
            String scoreText = scoreField.getText().trim();

            if (s == null || subject.isEmpty() || scoreText.isEmpty()) {
                alert("Missing Fields", "Select a student and enter subject and score.");
                return;
            }
            Double score = parseScore(scoreText);
            if (score == null) return;

            g.setStudent(s);
            g.setSubject(subject);
            g.setScore(score);
            g.setLetter(letterGrade(score));
            gradeTable.refresh();
            clear.run();
        });

        deleteBtn.setOnAction(e -> {
            Grade g = gradeTable.getSelectionModel().getSelectedItem();
            if (g == null) {
                alert("No Selection", "Select a grade row first.");
                return;
            }
            String who = g.getStudent() == null ? "student" : g.getStudent().getName();
            if (confirm("Delete grade for '" + who + "' in " + g.getSubject() + "?")) {
                grades.remove(g);
                clear.run();
            }
        });

        clearBtn.setOnAction(e -> clear.run());

        VBox top = new VBox(10, makeTitle("Grade Management"), form, buttons);
        top.setPadding(new Insets(12));

        BorderPane pane = new BorderPane();
        pane.setTop(top);
        pane.setCenter(gradeTable);
        BorderPane.setMargin(gradeTable, new Insets(0, 12, 12, 12));
        return pane;
    }

    // ==================== HELPERS ====================

    private GridPane makeGrid() {
        GridPane g = new GridPane();
        g.setHgap(12);
        g.setVgap(8);
        return g;
    }

    private Label makeTitle(String text) {
        Label l = new Label(text);
        l.setFont(Font.font("System", FontWeight.BOLD, 14));
        return l;
    }

    private boolean existsStudentId(String id, Student ignore) {
        for (Student s : students) {
            if (s != ignore && s.getId().equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    private boolean existsTeacherId(String id, Teacher ignore) {
        for (Teacher t : teachers) {
            if (t != ignore && t.getId().equalsIgnoreCase(id)) return true;
        }
        return false;
    }

    private Integer parseAge(String text) {
        try {
            int age = Integer.parseInt(text);
            if (age < 1 || age > 120) {
                alert("Invalid Age", "Enter an age between 1 and 120.");
                return null;
            }
            return age;
        } catch (NumberFormatException ex) {
            alert("Invalid Age", "Age must be a whole number.");
            return null;
        }
    }

    private Double parseScore(String text) {
        try {
            double score = Double.parseDouble(text);
            if (!(score >= 0 && score <= 100)) {
                alert("Invalid Score", "Score must be between 0 and 100.");
                return null;
            }
            return score;
        } catch (NumberFormatException ex) {
            alert("Invalid Score", "Score must be a number.");
            return null;
        }
    }

    private String letterGrade(double score) {
        if (score >= 90) return "A";
        if (score >= 80) return "B";
        if (score >= 70) return "C";
        if (score >= 60) return "D";
        return "F";
    }

    private void alert(String title, String message) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setTitle(title);
        a.setHeaderText(null);
        a.setContentText(message);
        a.showAndWait();
    }

    private boolean confirm(String message) {
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Confirm Delete");
        a.setHeaderText(null);
        a.setContentText(message);
        Optional<ButtonType> res = a.showAndWait();
        return res.isPresent() && res.get() == ButtonType.OK;
    }

    // ==================== MODELS ====================

    public static class Student {
        private final StringProperty id;
        private final StringProperty name;
        private final IntegerProperty age;
        private final StringProperty email;
        private final StringProperty level;

        public Student(String id, String name, int age, String email, String level) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.age = new SimpleIntegerProperty(age);
            this.email = new SimpleStringProperty(email);
            this.level = new SimpleStringProperty(level);
        }

        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public StringProperty idProperty() { return id; }

        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public StringProperty nameProperty() { return name; }

        public int getAge() { return age.get(); }
        public void setAge(int v) { age.set(v); }
        public IntegerProperty ageProperty() { return age; }

        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
        public StringProperty emailProperty() { return email; }

        public String getLevel() { return level.get(); }
        public void setLevel(String v) { level.set(v); }
        public StringProperty levelProperty() { return level; }

        @Override
        public String toString() {
            return getId() + " - " + getName();
        }
    }

    public static class Teacher {
        private final StringProperty id;
        private final StringProperty name;
        private final StringProperty subject;
        private final StringProperty email;
        private final StringProperty phone;

        public Teacher(String id, String name, String subject, String email, String phone) {
            this.id = new SimpleStringProperty(id);
            this.name = new SimpleStringProperty(name);
            this.subject = new SimpleStringProperty(subject);
            this.email = new SimpleStringProperty(email);
            this.phone = new SimpleStringProperty(phone);
        }

        public String getId() { return id.get(); }
        public void setId(String v) { id.set(v); }
        public StringProperty idProperty() { return id; }

        public String getName() { return name.get(); }
        public void setName(String v) { name.set(v); }
        public StringProperty nameProperty() { return name; }

        public String getSubject() { return subject.get(); }
        public void setSubject(String v) { subject.set(v); }
        public StringProperty subjectProperty() { return subject; }

        public String getEmail() { return email.get(); }
        public void setEmail(String v) { email.set(v); }
        public StringProperty emailProperty() { return email; }

        public String getPhone() { return phone.get(); }
        public void setPhone(String v) { phone.set(v); }
        public StringProperty phoneProperty() { return phone; }
    }

    public static class Grade {
        private final ObjectProperty<Student> student;
        private final StringProperty subject;
        private final DoubleProperty score;
        private final StringProperty letter;

        public Grade(Student student, String subject, double score, String letter) {
            this.student = new SimpleObjectProperty<>(student);
            this.subject = new SimpleStringProperty(subject);
            this.score = new SimpleDoubleProperty(score);
            this.letter = new SimpleStringProperty(letter);
        }

        public Student getStudent() { return student.get(); }
        public void setStudent(Student v) { student.set(v); }
        public ObjectProperty<Student> studentProperty() { return student; }

        public String getSubject() { return subject.get(); }
        public void setSubject(String v) { subject.set(v); }
        public StringProperty subjectProperty() { return subject; }

        public double getScore() { return score.get(); }
        public void setScore(double v) { score.set(v); }
        public DoubleProperty scoreProperty() { return score; }

        public String getLetter() { return letter.get(); }
        public void setLetter(String v) { letter.set(v); }
        public StringProperty letterProperty() { return letter; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}