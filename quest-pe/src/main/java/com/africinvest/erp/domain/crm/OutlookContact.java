package com.africinvest.erp.domain.crm;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class OutlookContact {

  private String id;
  private String familyName;
  private String givenName;
  private String birthdays;
  private String phoneNumber;
  private List<String> emailAddress;
  private String streetAddress;
  private String city;
  private String countryCode;
  private String postalCode;
  private String country;
  private String tag;
  private String jobTitle;
  private String profilePicturePath;
  private boolean selected =false;


  @Override
  public String toString() {
    // Retournez une représentation sous forme de chaîne de l'objet si nécessaire
    return "OutlookContact{id='" + id + "', familyName='" + familyName + "', givenName='"
        + givenName + "', ...}";
  }
}