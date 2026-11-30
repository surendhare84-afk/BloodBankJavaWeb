package com.bloodbank.app;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
class Donor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    private String phone;
    private String bloodGroup;
    private int unitsDonated;
    protected Donor() {}
    Donor(String name, String phone, String bloodGroup, int unitsDonated) {
        this.name=name; this.phone=phone; this.bloodGroup=bloodGroup; this.unitsDonated=unitsDonated;
    }
    public Long getId(){return id;} public String getName(){return name;}
    public String getPhone(){return phone;} public String getBloodGroup(){return bloodGroup;}
    public int getUnitsDonated(){return unitsDonated;}
}

@Entity
class Patient {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String name;
    private String phone;
    private String hospital;
    private String bloodGroup;
    protected Patient() {}
    Patient(String name, String phone, String hospital, String bloodGroup) {
        this.name=name; this.phone=phone; this.hospital=hospital; this.bloodGroup=bloodGroup;
    }
    public Long getId(){return id;} public String getName(){return name;}
    public String getPhone(){return phone;} public String getHospital(){return hospital;}
    public String getBloodGroup(){return bloodGroup;}
}

@Entity
class BloodStock {
    @Id private String bloodGroup;
    private int units;
    protected BloodStock() {}
    BloodStock(String bloodGroup, int units){this.bloodGroup=bloodGroup;this.units=units;}
    public String getBloodGroup(){return bloodGroup;} public int getUnits(){return units;}
    public void add(int amount){units+=amount;}
    public boolean issue(int amount){if(amount<=0 || units<amount)return false; units-=amount; return true;}
}

@Entity
class BloodRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    private String patientName;
    private String hospital;
    private String bloodGroup;
    private int units;
    private String status;
    private LocalDateTime createdAt;
    protected BloodRequest() {}
    BloodRequest(String patientName,String hospital,String bloodGroup,int units,String status){
        this.patientName=patientName;this.hospital=hospital;this.bloodGroup=bloodGroup;
        this.units=units;this.status=status;this.createdAt=LocalDateTime.now();
    }
    public Long getId(){return id;} public String getPatientName(){return patientName;}
    public String getHospital(){return hospital;} public String getBloodGroup(){return bloodGroup;}
    public int getUnits(){return units;} public String getStatus(){return status;}
    public LocalDateTime getCreatedAt(){return createdAt;}
    public void setStatus(String status){this.status=status;}
}
