package com.africinvest.erp.dto.crm;

import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactGridView {

  private String address;

  private List<AfricinvestEntitySummary> contactOwnerShortcut;

  private String mainMail;

  private AfricinvestEntitySummary employerShortcut;

  private String firstName;

  private Long id;

  private ParameterDto jobTitle;

  private String lastName;

  private String mainPhone;

  // private String type;

  public ContactGridView(String address, List<AfricinvestEntitySummary> contactOwnerShortcut,
      String mainMail,
      AfricinvestEntitySummary employerShortcut, String firstName, Long id, ParameterDto jobTitle,
      String lastName,
      String mainPhone) {
    this.address = address;
    this.contactOwnerShortcut = contactOwnerShortcut;
    this.mainMail = mainMail;
    this.employerShortcut = employerShortcut;
    this.firstName = firstName;
    this.id = id;
    this.jobTitle = jobTitle;
    this.lastName = lastName;
    this.mainPhone = mainPhone;
  }
}
