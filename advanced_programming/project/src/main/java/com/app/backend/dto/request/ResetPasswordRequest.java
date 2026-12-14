package com.app.backend.dto.request;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class ResetPasswordRequest {
    @JsonAlias("newPassword")
    @NotBlank @Size(min = 6)
    private String new_password;

    public String getNew_password() { return new_password; }
    public void setNew_password(String v) { this.new_password = v; }
}
