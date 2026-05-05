package com.example.OneStopBeautySchoolProject.requests;

import lombok.Data;

@Data
public class RegisterRequest {
    private String username;
    private String password;
    private String role; // defaults to "student"
    private String firstName;
    private String middleName;
    private String lastName;
    private String email;
    private String phone;
    private String address;
    private String city;
    private String state;
    private String zipCode;
}
