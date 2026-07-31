package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import java.util.ArrayList;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactGridDto {

  private String address;

  private List<AfricinvestEntityDto> contactOwner = new ArrayList<>();

  private String email;

  private AfricinvestEntityDto employee;

  private String company;

  private Long companyId;

  private String firstName;

  private Long id;

  private ParameterDto jobTitle;

  private String jobTitleName;

  private String lastName;

  private String phone;

  private String type;

  private Long identicalContactId;

  private List<String> contactOwnerShortcut = new ArrayList<>();

  private boolean sameMailTest;

  private boolean followed;

  private DocumentDto profilePicture;

  private DocumentDto businessCard;

  private KycContactDto kyc;

  private AfricinvestEntityCategoryEnum category;
}
