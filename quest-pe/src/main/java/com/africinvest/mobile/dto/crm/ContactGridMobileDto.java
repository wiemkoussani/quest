package com.africinvest.mobile.dto.crm;

import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;

public class ContactGridMobileDto {

  private Long id;

  private String mainEmail;

  private String type;

  private String fullName;

  private DocumentDto profilePicture;

  private String firstName;

  private String lastName;

  private String company;

  private ParameterDto jobTitle;

  private List<String> contactOwnerShortcut;

  public ContactGridMobileDto() {
    this.contactOwnerShortcut = new ArrayList<>();
  }

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
  }

  public String getMainEmail() {
    return mainEmail;
  }

  public void setMainEmail(String mainEmail) {
    this.mainEmail = mainEmail;
  }

  public String getType() {
    return type;
  }

  public void setType(String type) {
    this.type = type;
  }

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public DocumentDto getProfilePicture() {
    return profilePicture;
  }

  public void setProfilePicture(DocumentDto businessCard) {
    this.profilePicture = businessCard;
  }

  public String getFirstName() {
    return firstName;
  }

  public void setFirstName(String firstName) {
    this.firstName = firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public void setLastName(String lastName) {
    this.lastName = lastName;
  }

  public String getCompany() {
    return company;
  }

  public void setCompany(String company) {
    this.company = company;
  }

  public ParameterDto getJobTitle() {
    return jobTitle;
  }

  public void setJobTitle(ParameterDto jobTitle) {
    this.jobTitle = jobTitle;
  }

  public List<String> getContactOwnerShortcut() {
    return contactOwnerShortcut;
  }

  public void setContactOwnerShortcut(List<String> contactOwnerShortcut) {
    this.contactOwnerShortcut = contactOwnerShortcut;
  }
}
