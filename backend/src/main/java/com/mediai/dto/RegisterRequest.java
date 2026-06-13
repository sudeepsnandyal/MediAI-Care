package com.mediai.dto;

import com.mediai.entity.User;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    private String name;
    private String email;
    private String password;
    private String phone;
    private String gender;
    private String dateOfBirth;
    private User.Role role = User.Role.PATIENT;
}
