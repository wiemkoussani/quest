package com.africinvest.erp.dto.crm;

import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.views.ContactView.AfricinvestEntitySummaryView;
import com.africinvest.erp.views.ContactView.DocumentView;
import com.africinvest.erp.views.ParameterView;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactViewDto {

  private String address;

  private Set<AfricinvestEntitySummaryView> contactOwner = new HashSet<>();

  private String email;

  private AfricinvestEntitySummaryView employee;

  private String company;

  private Long companyId;

  private String firstName;

  private Long id;

  private ParameterView jobTitle;

  private String jobTitleName;

  private String lastName;

  private String phone;

  private String type;

  private Long identicalContactId;

  private Set<String> contactOwnerShortcut = new HashSet<>();

  private boolean sameMailTest;

  private boolean followed;

  private DocumentView profilePicture;

  private DocumentView businessCard;

  private AfricinvestEntityCategoryEnum category;
}
