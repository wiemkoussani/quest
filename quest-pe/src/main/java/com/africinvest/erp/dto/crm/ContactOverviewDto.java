package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Getter
@Setter
public class ContactOverviewDto {
  private Long id;
  private DocumentDto profilePicture;
  private String firstName;
  private String lastName;
  private ParameterDto jobTitle;
  private AfricinvestEntityDto employedBy;
  private String mainMail;
  private String mainPhone;
  private List<AddressDto> addresses = new ArrayList<>();
  private String howDoWeMeet;
  private Set<StaticCategoryDto> categories = new HashSet<>();
  private List<AfricinvestEntityDto> introducers = new ArrayList<>();
  private List<AfricinvestEntityDto> contactOwner = new ArrayList<>();
  private Long firstActivityDate;
  private Long lastActivityDate;
  private Long introducedDate;
  private List<ActivityDto> activities = new ArrayList<>();
  private boolean followed;
  private String linkedInLink;
  private String instagramLink;
  private String whatsappNumber;
  private boolean exclusivePhone;
  private boolean exclusiveMail;
}
