package com.example.studyblog.dto.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChangePasswordRequest {

    @NotBlank(message = "Old password is required.")
    private String oldPassword;

    @NotBlank(message = "New password is required.")
    @Size(min = 8, max = 64, message = "New password must be 8-64 characters.")
    private String newPassword;

    @NotBlank(message = "Please confirm the new password.")
    private String confirmPassword;
}
