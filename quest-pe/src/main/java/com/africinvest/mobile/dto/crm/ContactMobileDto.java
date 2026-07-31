package com.africinvest.mobile.dto.crm;

import com.africinvest.erp.dto.crm.ActivityDto;
import com.africinvest.erp.dto.crm.KycContactDto;
import com.africinvest.erp.dto.crm.ParameterDto;
import com.africinvest.erp.dto.crm.RelationDto;
import com.africinvest.erp.dto.document.DocumentDto;
import java.util.ArrayList;
import java.util.List;
import jakarta.validation.constraints.NotBlank;

public class ContactMobileDto {

  private Long id;

  @NotBlank
  private String firstName;

  @NotBlank
  private String lastName;

  private String fullName;

  private String employerFullName;

  private ParameterDto jobTitle;

  private String mainEmail;

  private String mainPhoneNumber;

  private List<RelationDto> relations = new ArrayList<RelationDto>();

  private List<ActivityDto> activities = new ArrayList<ActivityDto>();


  private boolean hasPrivateEmail;

  private boolean hasMainEmail;

  private boolean hasPrivatePhone;

  private boolean hasMainPhone;

  private DocumentDto profilePicture;


  private KycContactDto kyc;

  public Long getId() {
    return id;
  }

  public void setId(Long id) {
    this.id = id;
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

  public String getFullName() {
    return fullName;
  }

  public void setFullName(String fullName) {
    this.fullName = fullName;
  }

  public String getEmployerFullName() {
    return employerFullName;
  }

  public void setEmployerFullName(String employerFullName) {
    this.employerFullName = employerFullName;
  }

  public ParameterDto getJobTitle() {
    return jobTitle;
  }

  public void setJobTitle(ParameterDto jobTitle) {
    this.jobTitle = jobTitle;
  }

  public String getMainEmail() {
    return mainEmail;
  }

  public void setMainEmail(String mainEmail) {
    this.mainEmail = mainEmail;
  }

  public String getMainPhoneNumber() {
    return mainPhoneNumber;
  }

  public void setMainPhoneNumber(String mainPhoneNumber) {
    this.mainPhoneNumber = mainPhoneNumber;
  }

  public List<RelationDto> getRelations() {
    return relations;
  }

  public void setRelations(List<RelationDto> relations) {
    this.relations = relations;
  }

  public List<ActivityDto> getActivities() {
    return activities;
  }

  public void setActivities(List<ActivityDto> activities) {
    this.activities = activities;
  }

  public boolean isHasPrivateEmail() {
    return hasPrivateEmail;
  }

  public void setHasPrivateEmail(boolean hasPrivateEmail) {
    this.hasPrivateEmail = hasPrivateEmail;
  }

  public boolean isHasMainEmail() {
    return hasMainEmail;
  }

  public void setHasMainEmail(boolean hasMainEmail) {
    this.hasMainEmail = hasMainEmail;
  }

  public boolean isHasPrivatePhone() {
    return hasPrivatePhone;
  }

  public void setHasPrivatePhone(boolean hasPrivatePhone) {
    this.hasPrivatePhone = hasPrivatePhone;
  }

  public boolean isHasMainPhone() {
    return hasMainPhone;
  }

  public void setHasMainPhone(boolean hasMainPhone) {
    this.hasMainPhone = hasMainPhone;
  }

  public DocumentDto getProfilePicture() {
    return profilePicture;
  }

  public void setProfilePicture(DocumentDto profilePicture) {
    this.profilePicture = profilePicture;
  }

  public KycContactDto getKyc() {
    return kyc;
  }

  public void setKyc(KycContactDto kyc) {
    this.kyc = kyc;
  }
}
