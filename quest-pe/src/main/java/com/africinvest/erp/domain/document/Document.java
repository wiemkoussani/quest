package com.africinvest.erp.domain.document;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.crm.Activity;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.KycContact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.mission.Mission;
import com.africinvest.erp.domain.mission.MissionRequest;
import com.africinvest.erp.domain.parameter.EdmCategory;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.Role;
import com.africinvest.erp.domain.workflow.ProcessArtifactInstanceVersion;
import com.africinvest.erp.dto.crm.AfricinvestEntityDto;
import com.africinvest.erp.dto.document.DocumentDto;
import com.africinvest.erp.dto.document.EdmCategoryDto;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import jakarta.persistence.*;
import java.util.*;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

@Entity
@Audited
@Getter
@Setter
public class Document {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne
  private Company company;

  @Column
  private String description;

  @Column
  private String name;

  @Column
  private String path;

  @ManyToOne
  private Contact contact;
  @ManyToOne
  private MissionRequest request;
  @ManyToOne
  private Mission missionDoc;
  @Column
  private String uniqueName;

  @Column(columnDefinition = "boolean default false")
  private boolean exclusive;

  @ManyToOne
  private KycContact kycContact;

  @ManyToOne
  private Company esgCompany;

  @ManyToOne
  private Company shareholdingCompany;

  @ManyToOne
  private Company affiliateCompany;

  @Column
  private Date docDate;

  @ManyToMany
  private Set<AfricinvestEntitySummary> relatedTo;

  @ManyToOne
  @Deprecated
  private EdmCategory category;

  @ManyToMany
  private Set<EdmCategory> categories;

  @Column
  private Integer year;

  @ManyToOne
  private AIUser owner;

  @Column
  private String ownerGhost;

  @ManyToOne
  private Deal deal;

  @ManyToOne(fetch = FetchType.LAZY)
  private Investor investor;

  @ManyToOne(fetch = FetchType.LAZY)
  private Activity activity;

  @ManyToOne(fetch = FetchType.LAZY)
  private ProcessArtifactInstanceVersion processArtifactInstanceVersion;

  @ManyToMany
  private List<Role> authorizedRoles;

  @ManyToMany
  private List<AIUser> authorizedUsers;

  @ManyToMany
  @JoinTable(name = "Document_blackListUsers", joinColumns = @JoinColumn(name = "Document_id", referencedColumnName = "id"), inverseJoinColumns = @JoinColumn(name = "blackListedUsers_id", referencedColumnName = "id"))
  private List<AIUser> blackListedUsers;

  @ManyToOne
  private AfricinvestEntity africinvestEntity;

  @Column(columnDefinition = "boolean default false")
  private boolean isObsolete;

  @Column
  private Date uploadDate;

  @Column
  private Date expireDate;

  @Column
  private Long notifyMe;

  @Column(columnDefinition = "boolean default false")
  private Boolean taskIsSent;

  @OneToMany()
  private List<Document> versions;

  @Column
  private String documentName;

  @Column
  private Long years;

  @Column
  private Long months;

  @Column
  private Long weeks;

  @Column
  private Long days;

  @Column
  private Date lastSent;

  @Column
  private Date nextSent;

  @Column(columnDefinition = "boolean default false")
  private Boolean isPrivate = false;

  private GrantStatusEnum ftiGrantStatus;

  @NotAudited
  @Lob
  @Column(name = "data", columnDefinition = "LONGBLOB")
  @Basic(fetch = FetchType.LAZY)
  private byte[] data;

  private String mimeType;

  @NotAudited
  private Boolean staging;


  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "document_source_id")
  private DocumentSource documentSource;

  @Column
  private String documentReference;

  @Column
  private AiStatus aiStatus;

  @Lob
  @Column(columnDefinition = "LONGTEXT")
  private String summary;


  public Document() {
    super();
    this.taskIsSent = false;
    this.uploadDate = new Date();
    // TODO Auto-generated constructor stub
  }

  public Document(String name, String uniqueName, String path) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.taskIsSent = false;
    this.uploadDate = new Date();
  }

  public Document(String name, String uniqueName, String path, byte[] data) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.taskIsSent = false;
    this.uploadDate = new Date();
    this.data = data;
  }

  public Document(String name, String uniqueName, String path, byte[] data, Boolean staging) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.taskIsSent = false;
    this.uploadDate = new Date();
    this.data = data;
    this.staging = staging;
  }

  public Document(String name, String uniqueName, String documentName, String mimeType, List<AIUser> authorizedUsers, AIUser owner,
      String path, byte[] data, Boolean isPrivate, Boolean staging) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.documentName = documentName;
    this.mimeType = mimeType;
    this.taskIsSent = false;
    this.uploadDate = new Date();
    this.data = data;
    this.authorizedUsers = authorizedUsers;
    this.owner = owner;
    this.staging = staging;
    this.isPrivate = isPrivate;
  }

  public Document(String name, String uniqueName, String path, String description) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.description = description;
    this.taskIsSent = false;
    this.uploadDate = new Date();
  }

  public Document(String name, String uniqueName, String path, String description,
      ExtraDocumentInfo extraDocumentInfo) {
    super();
    this.name = name;
    this.path = path;
    this.uniqueName = uniqueName;
    this.description = description;
    this.taskIsSent = false;
    this.uploadDate = new Date();
  }

  @Deprecated
  public DocumentDto toDocumentDto() {
    DocumentDto documentDto = new DocumentDto();
    if (this.id != null) {
      documentDto.setId(this.id);
    }
    if (this.name != null) {
      documentDto.setName(this.name);
    }
    if (this.description != null) {
      documentDto.setDescription(this.description);
    }
    if (this.docDate != null) {
      documentDto.setDocDate(this.docDate);
    }
    if (this.year != null) {
      documentDto.setYear(this.year);
    }

    if (this.categories != null) {
      documentDto.setCategories(this.categories.stream().map(this::convertToEdmCategoryDto).collect(Collectors.toSet()));
    }
    if (this.relatedTo != null) {
      List<AfricinvestEntityDto> africinvestEntityDtoList = new ArrayList<>();
      for (AfricinvestEntitySummary africinvestEntitySummary : this.relatedTo) {
        africinvestEntityDtoList.add(africinvestEntitySummary.toAfricinvestEntityDto());
      }
      documentDto.setRelatedTo(africinvestEntityDtoList);
    }
    if (this.deal != null) {
      documentDto.setDealId(deal.getId());
    }
    documentDto.setExclusive(this.exclusive);
    if (this.owner != null) {
      documentDto.setOwner(this.owner.toAIUserDto());
    }
    if (this.expireDate != null) {
      documentDto.setExpireDate(expireDate);
    }
    if (this.notifyMe != null) {
      documentDto.setNotifyMe(notifyMe);
    }
    if (this.versions != null) {
      List<DocumentDto> versions = new ArrayList<>();
      for (Document doc : this.versions
      ) {
        versions.add(doc.toDocumentDto());
      }
      documentDto.setVersions(versions);
			/*for(Document doc : this.versions) {
				documentDto.getVersions().add(doc.toDocumentDto());
			}*/
    }
    if (this.documentName != null) {
      documentDto.setDocumentName(documentName);
    }
    if (this.years != null) {
      documentDto.setYears(years);
    }
    if (this.months != null) {
      documentDto.setMonths(months);
    }
    if (this.weeks != null) {
      documentDto.setWeeks(weeks);
    }
    if (this.days != null) {
      documentDto.setDays(days);
    }
    if (this.uploadDate != null) {
      documentDto.setUploadDate(this.uploadDate);
    }
    if (this.path != null) {
      documentDto.setPath(this.getPath());
    }
    return documentDto;
  }


  @Deprecated
  public EdmCategoryDto convertToEdmCategoryDto(EdmCategory folder) {
    EdmCategoryDto folderDto = new EdmCategoryDto();
    folderDto.setId(folder.getId());
    folderDto.setName(folder.getName());
    folderDto.setActive(folder.getActive());
    folderDto.setSortRank(folder.getSortRank());
    return folderDto;
  }


  public Contact get_Contact() {
    return contact;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) {
      return true;
    }
    if (o == null || getClass() != o.getClass()) {
      return false;
    }
    Document document = (Document) o;
    return Objects.equals(description, document.description) &&
        Objects.equals(documentName, document.documentName) &&
        categoriesEquals(document.categories);
  }


  private boolean categoriesEquals(Set<EdmCategory> otherCategories) {

    if (categories.size() != otherCategories.size()) {
      return false;
    }
    // Check if each category in this document exists in the other document's categories
    for (EdmCategory category : categories) {
      if (!otherCategories.contains(category)) {
        return false;
      }
    }
    // Check if each category in the other document exists in this document's categories
    for (EdmCategory otherCategory : otherCategories) {
      if (!categories.contains(otherCategory)) {
        return false;
      }
    }
    return true;
  }

  @Override
  public int hashCode() {
    return Objects.hash(description, categories, documentName);
  }


  public Document clone() {
    Document cloned = new Document();
    cloned.setCompany(this.company);
    cloned.setDescription(this.description);
    cloned.setName(this.name);
    cloned.setPath(this.path);
    cloned.setContact(this.contact);
    cloned.setRequest(this.request);
    cloned.setMissionDoc(this.missionDoc);
    cloned.setUniqueName(this.uniqueName);
    cloned.setExclusive(this.exclusive);
    cloned.setKycContact(this.kycContact);
    cloned.setEsgCompany(this.esgCompany);
    cloned.setShareholdingCompany(this.shareholdingCompany);
    cloned.setAffiliateCompany(this.affiliateCompany);
    cloned.setDocDate(this.docDate);
    cloned.setCategory(this.category);
    cloned.setYear(this.year);
    cloned.setOwner(this.owner);
    cloned.setOwnerGhost(this.ownerGhost);
    cloned.setDeal(this.deal);
    cloned.setInvestor(this.investor);
    cloned.setActivity(this.activity);
    cloned.setProcessArtifactInstanceVersion(this.processArtifactInstanceVersion);
    cloned.setAfricinvestEntity(this.africinvestEntity);
    cloned.setObsolete(this.isObsolete);
    cloned.setUploadDate(this.uploadDate);
    cloned.setExpireDate(this.expireDate);
    cloned.setNotifyMe(this.notifyMe);
    cloned.setTaskIsSent(this.taskIsSent);
    cloned.setDocumentName(this.documentName);
    cloned.setYears(this.years);
    cloned.setMonths(this.months);
    cloned.setWeeks(this.weeks);
    cloned.setDays(this.days);
    cloned.setLastSent(this.lastSent);
    cloned.setNextSent(this.nextSent);
    cloned.setIsPrivate(this.isPrivate);
    cloned.setFtiGrantStatus(this.ftiGrantStatus);
    cloned.setData(this.data);
    cloned.setMimeType(this.mimeType);
    cloned.setStaging(this.staging);
    cloned.setDocumentSource(this.documentSource);

    if (this.relatedTo != null) {
      cloned.setRelatedTo(new HashSet<>(this.relatedTo));
    }
    if (this.categories != null) {
      cloned.setCategories(new HashSet<>(this.categories));
    }
    if (this.authorizedRoles != null) {
      cloned.setAuthorizedRoles(new ArrayList<>(this.authorizedRoles));
    }
    if (this.authorizedUsers != null) {
      cloned.setAuthorizedUsers(new ArrayList<>(this.authorizedUsers));
    }
    if (this.blackListedUsers != null) {
      cloned.setBlackListedUsers(new ArrayList<>(this.blackListedUsers));
    }
    if (this.versions != null) {
      cloned.setVersions(new ArrayList<>(this.versions));
    }

    return cloned;
  }
}
