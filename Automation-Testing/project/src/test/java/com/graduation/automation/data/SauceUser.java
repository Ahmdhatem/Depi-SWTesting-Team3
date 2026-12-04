package com.graduation.automation.data;

/** Demo accounts published on the SauceDemo login page. */
public enum SauceUser {
    STANDARD("standard_user"),
    LOCKED_OUT("locked_out_user"),
    PROBLEM("problem_user"),
    ERROR("error_user"),
    VISUAL("visual_user");

    private final String username;

    SauceUser(String username) {
        this.username = username;
    }

    public String getUsername() {
        return username;
    }
}
