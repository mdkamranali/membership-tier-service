package com.firstclub.membership.dto.request;

import com.firstclub.membership.enums.CohortType;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload for creating a new user (demo convenience endpoint).
 */
public class CreateUserRequest {

    @NotBlank(message = "Email is required")
    @Email(message = "Must be a valid email")
    private String email;

    @NotBlank(message = "Name is required")
    private String name;

    private CohortType cohort = CohortType.STANDARD;

    public CreateUserRequest() {}

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public CohortType getCohort() { return cohort; }
    public void setCohort(CohortType cohort) { this.cohort = cohort; }
}
