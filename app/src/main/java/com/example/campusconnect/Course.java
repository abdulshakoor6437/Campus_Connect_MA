package com.example.campusconnect;

/**
 * Course: Model class representing a registered academic course.
 * Assignment 3 (Data Source & Adapters): Extended with SQLite primary key {@code id}
 * and {@code favorite} state while preserving the Assignment 2 constructor.
 */
public class Course {
    private final long id;
    private final String name;
    private final String code;
    private final String instructor;
    private final int creditHours;
    private final boolean favorite;

    public Course(String name, String code, String instructor, int creditHours) {
        this(-1L, name, code, instructor, creditHours, false);
    }

    public Course(long id, String name, String code, String instructor, int creditHours) {
        this(id, name, code, instructor, creditHours, false);
    }

    public Course(long id, String name, String code, String instructor, int creditHours, boolean favorite) {
        this.id = id;
        this.name = name;
        this.code = code;
        this.instructor = instructor;
        this.creditHours = creditHours;
        this.favorite = favorite;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getCode() {
        return code;
    }

    public String getInstructor() {
        return instructor;
    }

    public int getCreditHours() {
        return creditHours;
    }

    public boolean isFavorite() {
        return favorite;
    }
}
