package com.pm.patientservice.DTO;

import com.pm.patientservice.DTO.validators.CreatePatientValidatorGroup;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class PatientRequestDTO {
    @NotBlank
    @Size(max = 100,message = "name cannot exceed 100 char")
    private String name;
    @NotBlank(message="Email is Required")
    @Email(message="Email should be valid")
    private String email;
    @NotBlank(message="Address is Required")
    private String address;
    @NotBlank(message="Date of birth is Required")
    private String dateOfBirth;

    @NotBlank(groups = CreatePatientValidatorGroup.class,message=" Register Date  is Required")
    private String registerDate;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getRegisterDate() {
        return registerDate;
    }

    public void setRegisterDate(String registerDate) {
        this.registerDate = registerDate;
    }
}
