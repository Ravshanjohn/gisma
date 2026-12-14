package com.app.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class SignupRequest {
    @JsonAlias("firstName")
    @NotBlank private String first_name;

    @JsonAlias("lastName")
    private String last_name;

    @NotBlank @Email private String email;

    @NotBlank @Size(min = 6) private String password;

    public String getFirst_name() { return first_name; }
    public void setFirst_name(String v) { this.first_name = v; }
    public String getLast_name() { return last_name; }
    public void setLast_name(String v) { this.last_name = v; }
    public String getEmail() { return email; }
    public void setEmail(String v) { this.email = v; }
    public String getPassword() { return password; }
    public void setPassword(String v) { this.password = v; }
}
