package com.cabinetmedical.services;

import com.cabinetmedical.dto.PatientRequest;
import com.cabinetmedical.dto.PatientResponse;

import java.util.List;

public interface PatientService {
    PatientResponse createPatient(PatientRequest request);
    PatientResponse updatePatient(Long id, PatientRequest request);
    List<PatientResponse> getAllPatients();
    PatientResponse getById(Long id);
}

