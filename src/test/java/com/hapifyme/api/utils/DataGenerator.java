package com.hapifyme.api.utils;

public class DataGenerator {

    public static String generateUniqueEmail() {
        return "test_user_" + System.currentTimeMillis() + "@test.com";
    }

    public static String generateUniqueUsername() {
        return "user_" + System.currentTimeMillis();
    }

    // Datele statice de test (nu se schimba)
    public static final String FIRST_NAME         = "TestFirstName";
    public static final String LAST_NAME          = "TestLastName";
    public static final String PASSWORD           = "Test@12345";

    // Date pentru Update Profile
    public static final String UPDATED_FIRST_NAME = "UpdatedFirstName";
    public static final String UPDATED_LAST_NAME  = "UpdatedLastName";
}
