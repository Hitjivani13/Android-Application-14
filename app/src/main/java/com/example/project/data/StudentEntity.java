package com.example.project.data;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "students")
public class StudentEntity {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String firebaseId;
    public String name;
    public String rollNumber;
    public String course;
    public String email;
    public String phone;
    public String address;
    public String fileUrl;
    public String fileName;
    public long createdAt;
    public boolean synced;

    public StudentEntity() {
        super();
    }

    public StudentEntity(String name, String rollNumber, String course,
                         String email, String phone, String address,
                         String fileUrl, String fileName) {
        super();
        this.name = name;
        this.rollNumber = rollNumber;
        this.course = course;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.fileUrl = fileUrl;
        this.fileName = fileName;
        this.createdAt = System.currentTimeMillis();
        this.synced = false;
    }

    public int getId() { return id; }
    public String getFirebaseId() { return firebaseId; }
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getCourse() { return course; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public String getFileUrl() { return fileUrl; }
    public String getFileName() { return fileName; }
    public long getCreatedAt() { return createdAt; }
    public boolean isSynced() { return synced; }

    public void setFirebaseId(String firebaseId) { this.firebaseId = firebaseId; }
    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setCourse(String course) { this.course = course; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setFileUrl(String fileUrl) { this.fileUrl = fileUrl; }
    public void setFileName(String fileName) { this.fileName = fileName; }
    public void setSynced(boolean synced) { this.synced = synced; }
}
