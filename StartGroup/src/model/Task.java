package model;

public class Task {
    private int id;
    private String title;
    private String description;
    private int success;

    public Task(int id, String title, String description, int success) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.success = success;
    }

    public Task(String title, String description, int success) {
        this(0, title, description, success);
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getSuccess() { return success; }
}
