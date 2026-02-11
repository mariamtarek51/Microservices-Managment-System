package com.pm.patientservice.mapper;

import com.pm.patientservice.DTO.PatientRequestDTO;
import com.pm.patientservice.DTO.PatientResponseDTO;
import com.pm.patientservice.model.Patient;

import java.time.LocalDate;

public class PatientMapper {
    public  static PatientResponseDTO toDTO ( Patient patient){
        PatientResponseDTO patientResponseDTO =new PatientResponseDTO();
        patientResponseDTO.setId(patient.getId().toString());
        patientResponseDTO.setAddress(patient.getAddress());
        patientResponseDTO.setName(patient.getName());
        patientResponseDTO.setEmail(patient.getEmail());
        patientResponseDTO.setDateOfBirth(patient.getDateOfBirth().toString());
        return patientResponseDTO;
    }
    public static Patient toModel(PatientRequestDTO patientRequestDTO){
        Patient newPatient=new Patient();
        newPatient.setName(patientRequestDTO.getName());
        newPatient.setAddress(patientRequestDTO.getAddress());
        newPatient.setEmail(patientRequestDTO.getEmail());
        newPatient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));
        newPatient.setRegisteredDate(LocalDate.parse(patientRequestDTO.getRegisterDate()));
        return newPatient;
    }
}
