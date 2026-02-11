package com.pm.patientservice.service;

import com.pm.patientservice.DTO.PatientRequestDTO;
import com.pm.patientservice.DTO.PatientResponseDTO;
import com.pm.patientservice.exception.EmailAlreadyExistsException;
import com.pm.patientservice.exception.PatientNotFoundException;
import com.pm.patientservice.grpc.BillingServiceGrpcClient;
import com.pm.patientservice.kafka.KafkaProducer;
import com.pm.patientservice.mapper.PatientMapper;
import com.pm.patientservice.model.Patient;
import com.pm.patientservice.repoistory.PatientRepoistory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
public class PatientService {
    private PatientRepoistory patientRepoistory;
    private final BillingServiceGrpcClient billingServiceGrpcClient;
    private final KafkaProducer kafkaProducer;

    @Autowired
    public PatientService(PatientRepoistory thePatientRepoistory
            ,KafkaProducer theKafkaProducer,BillingServiceGrpcClient theBillingServiceGrpcClient){
        patientRepoistory=thePatientRepoistory;
        billingServiceGrpcClient=theBillingServiceGrpcClient;
        kafkaProducer=theKafkaProducer;
    }
    public  List<PatientResponseDTO>getPatients(){
        List<Patient> patients=patientRepoistory.findAll();


        return patients.stream().map(PatientMapper::toDTO).toList();
    }
    public PatientResponseDTO createPatient(PatientRequestDTO patientRequestDTO){
        //convert patient dto to entity
        //add it to the db
        if (patientRepoistory.existsByEmail(patientRequestDTO.getEmail())){
            throw new EmailAlreadyExistsException("Email already exist");
        }
        Patient newPatient=PatientMapper.toModel(patientRequestDTO);
        patientRepoistory.save(newPatient);
        billingServiceGrpcClient.createBillingAccount(newPatient.getId().toString(),newPatient.getName(),newPatient.getEmail());
        //get it from the db
        kafkaProducer.sentEvent(newPatient);
        return PatientMapper.toDTO(newPatient);


    }

    public PatientResponseDTO updatePatient(UUID id,PatientRequestDTO patientRequestDTO){
        Patient patient=patientRepoistory.findById(id).orElseThrow(()->new PatientNotFoundException("patient not found with ID :"+id.toString()));
        if (patientRepoistory.existsByEmail(patientRequestDTO.getEmail()) && !Objects.equals(patient.getEmail(), patientRequestDTO.getEmail())){
            throw new EmailAlreadyExistsException("Email already exist");
        }

        patient.setEmail(patientRequestDTO.getEmail());
        patient.setName(patientRequestDTO.getName());
        patient.setAddress(patientRequestDTO.getAddress());
        patient.setDateOfBirth(LocalDate.parse(patientRequestDTO.getDateOfBirth()));

        return PatientMapper.toDTO(patientRepoistory.save(patient));
    }

    public void deletePatient(UUID id){
        patientRepoistory.deleteById(id);
    }
}
