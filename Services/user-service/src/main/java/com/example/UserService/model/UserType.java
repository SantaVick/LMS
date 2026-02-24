package com.example.UserService.model;

public enum UserType {
    ROOT_ADMIN,    // Can create admins, cannot be deleted
    ADMIN,         // Can manage users (except root admin), create instructors
    INSTRUCTOR,    // Can create/manage courses, view students
    STUDENT;       // Can enroll in courses, view content

    public boolean canCreateUserType(UserType targetType) {
        return switch (this) {
            case ROOT_ADMIN -> targetType == ADMIN || targetType == INSTRUCTOR || targetType == STUDENT;
            case ADMIN -> targetType == INSTRUCTOR || targetType == STUDENT;
            case INSTRUCTOR -> false; // Instructors cannot create users
            case STUDENT -> false;    // Students cannot create users
        };
    }

    public boolean canDeleteUserType(UserType targetType) {
        return switch (this) {
            case ROOT_ADMIN -> targetType == ADMIN || targetType == INSTRUCTOR || targetType == STUDENT;
            case ADMIN -> targetType == INSTRUCTOR || targetType == STUDENT;
            default -> false;
        };
    }
}
