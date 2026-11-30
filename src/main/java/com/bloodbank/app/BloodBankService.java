package com.bloodbank.app;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BloodBankService {
    private final DonorRepository donors;
    private final PatientRepository patients;
    private final StockRepository stocks;
    private final RequestRepository requests;
    private static final String[] GROUPS={"A+","A-","B+","B-","AB+","AB-","O+","O-"};

    public BloodBankService(DonorRepository donors, PatientRepository patients,
                            StockRepository stocks, RequestRepository requests) {
        this.donors=donors; this.patients=patients; this.stocks=stocks; this.requests=requests;
    }

    @Transactional
    public void initializeStock() {
        for(String group:GROUPS) if(!stocks.existsById(group)) stocks.save(new BloodStock(group,0));
    }
    public List<Donor> donors(){return donors.findAll();}
    public List<Patient> patients(){return patients.findAll();}
    public List<BloodStock> stock(){
        initializeStock();
        return stocks.findAll().stream().sorted((a,b)->a.getBloodGroup().compareTo(b.getBloodGroup())).toList();
    }
    public List<BloodRequest> requests(){return requests.findAllByOrderByCreatedAtDesc();}
    @Transactional
    public void addDonor(String name,String phone,String group,int units) {
        check(name,phone,group,units);
        donors.save(new Donor(name.trim(),phone.trim(),group,units));
        initializeStock(); stocks.findById(group).orElseThrow().add(units);
    }
    @Transactional
    public void addPatient(String name,String phone,String hospital,String group) {
        if(blank(name)||blank(phone)||blank(hospital)||!validGroup(group)) throw new IllegalArgumentException("Complete all patient fields.");
        patients.save(new Patient(name.trim(),phone.trim(),hospital.trim(),group));
    }
    @Transactional
    public void submitRequest(String patient,String hospital,String group,int units) {
        if(blank(patient)||blank(hospital)||!validGroup(group)||units<=0) throw new IllegalArgumentException("Enter valid request details.");
        requests.save(new BloodRequest(patient.trim(),hospital.trim(),group,units,"PENDING"));
    }
    @Transactional
    public void approve(Long id) {
        BloodRequest req=requests.findById(id).orElseThrow();
        if(!"PENDING".equals(req.getStatus())) throw new IllegalArgumentException("This request is already processed.");
        BloodStock stock=stocks.findById(req.getBloodGroup()).orElseThrow();
        if(!stock.issue(req.getUnits())) {
            req.setStatus("REJECTED - INSUFFICIENT STOCK");
        } else req.setStatus("APPROVED");
    }
    @Transactional
    public void reject(Long id) {
        BloodRequest req=requests.findById(id).orElseThrow();
        if(!"PENDING".equals(req.getStatus())) throw new IllegalArgumentException("This request is already processed.");
        req.setStatus("REJECTED");
    }
    private void check(String name,String phone,String group,int units){
        if(blank(name)||blank(phone)||!validGroup(group)||units<=0) throw new IllegalArgumentException("Enter valid donor details and units.");
    }
    private boolean validGroup(String group){for(String g:GROUPS)if(g.equals(group))return true;return false;}
    private boolean blank(String s){return s==null||s.trim().isEmpty();}
}
