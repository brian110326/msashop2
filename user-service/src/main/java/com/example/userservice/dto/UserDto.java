package com.example.userservice.dto;

import lombok.Data;
import lombok.Getter;

import java.util.Date;

@Data
public class UserDto {

    private String email;
    private String username;
    private String password;
    private String userId;
    private String role;

}
