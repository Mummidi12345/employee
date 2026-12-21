package com.practice.employee;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
public record Employee(Long id, @NotBlank String name, @Email @NotBlank String email, @NotBlank String role) {}
