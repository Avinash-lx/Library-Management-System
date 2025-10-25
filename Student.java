package library.management.system.model;

public class Student {
    private String studentId;
    private String name;
    private String course;
    private String contact;
    private String email;
    private String createdAt;
    private String updatedAt;

    // Constructors
    public Student() {}

    public Student(String studentId, String name, String course, String contact, String email) {
        this.studentId = studentId;
        this.name = name;
        this.course = course;
        this.contact = contact;
        this.email = email;
    }

    // Getters and Setters
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }
}
