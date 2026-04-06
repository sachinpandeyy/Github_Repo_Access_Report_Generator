package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserDto {
    private String login;

    public String getLogin() { return login; }
    public void setLogin(String login) { this.login = login; }
}
