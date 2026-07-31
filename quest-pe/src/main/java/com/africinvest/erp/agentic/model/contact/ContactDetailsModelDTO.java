package com.africinvest.erp.agentic.model.contact;

import com.africinvest.erp.agentic.model.activity.ActivityModelDTO;
import lombok.Getter;
import lombok.Setter;

import java.util.Date;
import java.util.Set;

@Getter
@Setter
public class ContactDetailsModelDTO {


    private String firstName;
    private String lastName;

    // Main email and phone
    private String email;
    private String phone;
    private boolean exclusivePhone;
    private boolean exclusiveMail;

    // Employer type / contact type
    private String type;

    // Lists simplified as strings
    private Set<String> addresses;
    private Set<String> tags;

    // Job, office, employer, owner
    private String job;
    private String officeName;
    private String employerShortcutName;
    private Set<String> contactOwnerShortcutName;

    // social media
    private boolean followed;
    private String linkedInLink;
    private String instagramLink;
    private String whatsappNumber;
    private String howDoWeMeet;

    // activities
    private Date introducedDate;
    private Date creationDate;

    private Set<ActivityModelDTO> activities;

    // categories > values
    private Set<String> categories;
    // introducers names
    private Set<String> introducers;



}
