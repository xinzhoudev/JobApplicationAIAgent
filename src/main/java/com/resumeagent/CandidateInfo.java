package com.resumeagent;

public class CandidateInfo {
    public final String name;
    public final String email;
    public final String phone;
    public final String location;
    public final String linkedIn;
    public final String coverLetter;
 
    public CandidateInfo(String name, String email, String phone,
                         String location, String linkedIn, String coverLetter) {
        this.name         = name;
        this.email        = email;
        this.phone        = phone;
        this.location     = location;
        this.linkedIn     = linkedIn;
        this.coverLetter  = coverLetter;
    }
}



