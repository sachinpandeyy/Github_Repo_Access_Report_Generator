package com.example.github.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

@JsonIgnoreProperties(ignoreUnknown = true)
public class RepositoryDto {
    private String name;
    
    @JsonProperty("full_name")
    private String fullName;
    
    private OwnerDto owner;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    
    public OwnerDto getOwner() { return owner; }
    public void setOwner(OwnerDto owner) { this.owner = owner; }
    
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class OwnerDto {
        private String login;
        
        public String getLogin() { return login; }
        public void setLogin(String login) { this.login = login; }
    }
}
