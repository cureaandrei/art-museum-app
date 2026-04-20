package com.museum.user.domain.model;

public enum UserRole {
    VISITOR,
    EMPLOYEE,
    MANAGER,
    ADMINISTRATOR;

    public String authority() {
        return "ROLE_" + name();
    }
}
