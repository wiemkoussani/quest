package com.africinvest.erp.domain.commons;

import com.africinvest.erp.domain.crm.Contact;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class ContactExtraDetails extends ExtraDetails implements Serializable {

  private Long profilePicture;
  private Long businessCard;
  private String jobTitle;
  private String employedBy;
  private String country;
  private String email;

  public ContactExtraDetails(Long profilePicture, Long businessCard, String jobTitle, String employedBy, String country, String email) {
    this.profilePicture = profilePicture;
    this.businessCard = businessCard;
    this.jobTitle = jobTitle;
    this.employedBy = employedBy;
    this.country = country;
    this.email = email;
  }

  public ContactExtraDetails(Contact contact) {
    if (contact != null) {
      this.profilePicture = (contact.getProfilePicture() != null) ? contact.getProfilePicture().getId() : null;
      this.businessCard = (contact.getBusinessCard() != null) ? contact.getBusinessCard().getId() : null;
      this.jobTitle = contact.getJobTitle();
      this.country =
          (contact.getAddresses() != null && !contact.getAddresses().isEmpty() && contact.getAddresses().get(0).getCountry() != null)
              ? contact.getAddresses().get(0).getCountry().getGenericName() : null;
      this.email = contact.getMainMail();
      this.employedBy =
          contact.getEmployee() != null && contact.getEmployee().getSummary() != null ? contact.getEmployee().getSummary().getName() : null;
    }
  }
}
