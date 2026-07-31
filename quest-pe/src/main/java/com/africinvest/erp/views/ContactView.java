package com.africinvest.erp.views;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.AfricinvestEntitySummary;
import com.africinvest.erp.domain.commons.ExtraDetails;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.enumerations.grantmanagement.GrantStatusEnum;
import com.blazebit.persistence.view.EntityView;
import com.blazebit.persistence.view.IdMapping;
import java.util.Date;
import java.util.Set;

@EntityView(Contact.class)
public interface ContactView {

  @IdMapping
  Long getId();

  String getAddress();

  boolean isExclusivePhone();

  boolean isExclusiveMail();

  Set<AfricinvestEntitySummaryView> getContactOwnerShortcut();

  Set<AfricinvestEntityView> getContactOwner();

  AfricinvestEntitySummaryView getEmployerShortcut();

  String getFirstName();

  String getJobTitle();

  ParameterView getJob();

  String getLastName();

  Set<ContactInfoView> getInfo();

  String getMainPhone();

  DocumentView getProfilePicture();

  DocumentView getBusinessCard();

  AfricinvestEntityCategoryEnum getCategory();

  @EntityView(AfricinvestEntitySummary.class)
  public interface AfricinvestEntitySummaryView {

    @IdMapping
    Long getId();

    boolean isActive();

    AfricinvestEntityCategoryEnum getCategory();

    String getName();

    AfricinvestEntityEnumType getType();

    String getSubType();

    ExtraDetails getExtraDetails();

  }


  @EntityView(ContactInfo.class)
  public interface ContactInfoView {

    @IdMapping
    Long getId();

    String getValue();

    boolean isExclusive();

    boolean isMain();

    ContactInfoEnum getInfoType();
  }

  @EntityView(Document.class)
  public interface DocumentView {

    @IdMapping
    Long getId();

    String getDescription();

    String getName();

    String getPath();

    String getUniqueName();

    boolean isExclusive();

    Date getDocDate();

    Integer getYear();

    String getOwnerGhost();

    boolean isIsObsolete();

    Date getUploadDate();

    Date getExpireDate();

    Long getNotifyMe();

    Boolean isTaskIsSent();

    String getDocumentName();

    Long getYears();

    Long getMonths();

    Long getWeeks();

    Long getDays();

    Date getLastSent();

    Date getNextSent();

    Boolean isIsPrivate();

    GrantStatusEnum getFtiGrantStatus();

    byte[] getData();

    String getMimeType();

    Boolean isStaging();
  }

  @EntityView(AfricinvestEntity.class)
  public interface AfricinvestEntityView {

    @IdMapping
    Long getId();

    AfricinvestEntitySummaryView getSummary();

  }

}