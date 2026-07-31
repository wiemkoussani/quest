package com.africinvest.erp.dto.crm;

import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.formBuilder.SubmittedFormDto;
import com.africinvest.erp.dto.general.StaticCategoryDto;
import com.africinvest.erp.dto.loan.LocationDto;
import com.africinvest.erp.dto.parameter.OfficeDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.FatcaStatusEnum;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ContactDto {

  private Long id;

  @NotBlank
  private String firstName;

  @NotBlank
  private String lastName;

  private String type;

  private ParameterDto importance;

  private ParameterDto status;

  private String otherJobTitle;

  private boolean linkedToPrivateEquity;

  private boolean linkedToSFC;

  private String linkedInLink;

  private String instagramLink;

  private String whatsappNumber;

  private List<AfricinvestEntityDto> introducers = new ArrayList<>();

  private List<LocationDto> countries = new ArrayList<>();

  private Long introducedDate;

  private List<AfricinvestEntityDto> contactOwner = new ArrayList<>();

  private String howDoWeMeet;

  private AfricinvestEntityDto employedBy;

  private AfricinvestEntityDto parentGroup;

  private ParameterDto jobTitle;

  private String background;

  private String address;

  private String mainMail;

  private String mainPhone;

  private List<RelationDto> relations = new ArrayList<>();

  private List<ActivityDto> activities = new ArrayList<>();

  private boolean pep;

  private String pepDescription;

  private boolean haveReputationIssues;

  private String issuesDescription;

  private FatcaStatusEnum fatcaStatusType;

  private String fatcaDescription;

  private boolean hasPrivateEmail;

  private boolean hasMainEmail;

  private boolean hasPrivatePhone;

  private boolean hasMainPhone;

  private boolean followed;

  private List<AfricinvestEntityDto> linkedTo = new ArrayList<>();

  private List<ParameterDto> linkedToParameters = new ArrayList<>();

  private List<DocumentDto> documents = new ArrayList<>();

  private List<Long> deletedInfos = new ArrayList<>();

  private List<Long> deletedDocs = new ArrayList<>();

  private DocumentDto profilePicture;

  private DocumentDto businessCard;

  private SubmittedFormDto submittedForm;

  private List<AfricinvestEntityDto> tags = new ArrayList<>();

  private List<AddressDto> addresses = new ArrayList<>();

  private Set<String> links = new HashSet<>();

  private Set<StaticCategoryDto> categories = new HashSet<>();

  private KycContactDto kyc;

  private List<ContactInfoDto> infos = new ArrayList<>();

  private boolean exclusivePhone;

  private boolean exclusiveMail;

  private AfricinvestEntityCategoryEnum category;

  private String cinPassport;

  private ParameterDto nationality;

  private OfficeDto office;

  private boolean isOwnerUpdatable;

  public String getFullName() {
    return this.firstName + this.lastName;
  }

}
