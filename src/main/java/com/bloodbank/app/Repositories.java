package com.bloodbank.app;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

interface DonorRepository extends JpaRepository<Donor, Long> {}
interface PatientRepository extends JpaRepository<Patient, Long> {}
interface StockRepository extends JpaRepository<BloodStock, String> {}
interface RequestRepository extends JpaRepository<BloodRequest, Long> {
    List<BloodRequest> findAllByOrderByCreatedAtDesc();
}
