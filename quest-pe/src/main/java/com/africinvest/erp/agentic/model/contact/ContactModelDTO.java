package com.africinvest.erp.agentic.model.contact;

import lombok.Getter;
import lombok.Setter;

import java.util.Set;

@Getter
@Setter
public class ContactModelDTO {

    private String firstName;
    private String lastName;

    // Main email and phone
    private String email;
    private String phone;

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

}