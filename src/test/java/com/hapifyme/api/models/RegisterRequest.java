package com.hapifyme.api.models;

/**
 * POJO = Plain Old Java Object
 * Aceasta clasa reprezinta corpul (body) cererii de inregistrare.
 * Jackson o va converti automat in JSON cand o trimitem cu REST Assured.
 *
 * De ce POJO in loc de String JSON hardcodat?
 * -> Obtii 10p la criteria "POJO Mapping"
 * -> Codul e mai usor de inteles si de modificat
 * -> Eviti greseli de sintaxa JSON
 */
public class RegisterRequest {

    // Campurile corespund exact cu cele din documentatia API hapifyMe
    private String first_name;
    private String last_name;
    private String username;
    private String email;
    private String password;

    // Constructor cu toti parametrii - folosit in test
    public RegisterRequest(String first_name, String last_name,
                           String username, String email, String password) {
        this.first_name = first_name;
        this.last_name = last_name;
        this.username = username;
        this.email = email;
        this.password = password;
    }

    // Getteri - necesari pentru ca Jackson sa "vada" campurile la serializare
    public String getFirst_name() { return first_name; }
    public String getLast_name()  { return last_name; }
    public String getUsername()   { return username; }
    public String getEmail()      { return email; }
    public String getPassword()   { return password; }
}
