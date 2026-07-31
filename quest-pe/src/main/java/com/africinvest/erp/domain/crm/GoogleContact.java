package com.africinvest.erp.domain.crm;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.document.DocumentDto;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class GoogleContact {
  private String id;
  private String givenName;
  private String familyName;
  private String phoneNumber;
  private List<String> emailAddress;
  private String city;
  private String country;
  private String countryCode;
  private String postalCode;
  private String streetAddress;
  private String birthdays;
  private String tag;
  private String profilePicturePath;
  private String occupation;
  private boolean selected =false;
}
