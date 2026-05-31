package com.hapifyme.api.utils;

/**
 * Clasa utilitara pentru generarea de date de test UNICE la fiecare rulare.
 *
 * De ce avem nevoie de date unice?
 * -> Daca trimiti acelasi email de doua ori, API-ul va returna eroare ("Email already exists").
 * -> System.currentTimeMillis() returneaza milisecundele curente (ex: 1748694231000)
 *    si este diferit la fiecare rulare -> email unic garantat.
 */
public class DataGenerator {

    /**
     * Genereaza un email unic de test.
     * Exemplu rezultat: "test_user_1748694231000@test.com"
     */
    public static String generateUniqueEmail() {
        return "test_user_" + System.currentTimeMillis() + "@test.com";
    }

    /**
     * Genereaza un username unic de test.
     * Exemplu rezultat: "user_1748694231000"
     */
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
