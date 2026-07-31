package com.africinvest.erp.converters.mappers;

import com.africinvest.erp.converters.mappers.config.GlobalMapperConfig;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.crm.KycContact;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.dto.crm.ContactDto;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.commons.AfricinvestEntityRepository;
import com.africinvest.erp.repository.commons.AfricinvestEntitySummaryRepository;
import com.africinvest.erp.repository.crm.KycContactRepository;
import com.africinvest.utils.constants.DateFormatConstants;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import org.javers.core.Javers;
import org.javers.core.JaversBuilder;
import org.javers.core.diff.Diff;
import org.javers.core.diff.changetype.NewObject;
import org.javers.core.diff.changetype.ObjectRemoved;
import org.javers.core.diff.changetype.ValueChange;
import org.jsoup.Jsoup;
import org.mapstruct.Mapper;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(config = GlobalMapperConfig.class)
public abstract class ContactChangeDetectorMapper {

  protected final static List<String> BOOLEAN_FIELDS = new ArrayList<String>(
      Arrays.asList("pep", "haveReputationIssues"));

  protected final static List<String> PARAMETER_FIELDS = new ArrayList<String>(
      Arrays.asList("fatcaStatusType"));

  protected final static List<String> NON_DUPLICATED_FIELDS = new ArrayList<String>(
      Arrays.asList("introducers", "relations", "activities"));

  @Autowired
  protected AfricinvestEntitySummaryRepository africinvestEntitySummaryRepository;

  @Autowired
  protected AfricinvestEntityRepository africinvestEntityRepository;

  @Autowired
  protected ContactMapper contactMapper;
  @Autowired
  protected KycContactRepository kycContactRepository;
  @Autowired
  protected DocumentMapper documentMapper;
  @Autowired
  protected ContactInfoMapper contactInfoMapper;

  protected Contact cloneContact(Contact contact) {
    Contact clone = new Contact();
    clone.setId(contact.getId());
    clone.setFirstName(contact.getFirstName());
    clone.setLastName(contact.getLastName());
    clone.setAddress(contact.getAddress());
    clone.setBackground(contact.getBackground());
    clone.setCreationDate(contact.getCreationDate());
    clone.setDisabled(contact.isDisabled());
    KycContact kycContact = new KycContact(contact.getKyc().getPepDescription(),
        contact.getKyc().getIsPep(),
        contact.getKyc().getIssuesDescription(), contact.getKyc().getHaveReputationIssues(),
        contact.getKyc().getFatcaStatusType(),
        contact.getKyc().getFatcaDescription(), contact.getKyc().getDocuments(),
        contact.getKyc().getContact());

    clone.setKyc(kycContactRepository.save(kycContact));
    clone.setHowDoWeMeet(contact.getHowDoWeMeet());
    clone.setIntroducedDate(contact.getIntroducedDate());
    clone.setJob(contact.getJob());
    if (contact.getContactOwner() != null) {
      contact.getContactOwner().forEach(contactOwner -> {
        clone.getContactOwner()
            .add(africinvestEntityRepository.findById(contactOwner.getId()).orElse(null));
      });
    }
    if (contact.getContactOwnerShortcut() != null) {
      contact.getContactOwnerShortcut().forEach(contactOwnerShortCut -> {
        clone.getContactOwnerShortcut().add(
            africinvestEntitySummaryRepository.findById(contactOwnerShortCut.getId()).orElse(null));
      });
    }

    if (contact.getEmployerShortcut() != null) {
      clone.setEmployerShortcut(
          africinvestEntitySummaryRepository.findById(contact.getEmployerShortcut().getId())
              .orElse(null));
    }
    if (contact.getParentGroup() != null) {
      clone.setParentGroup(
          africinvestEntityRepository.findById(contact.getParentGroup().getId()).orElse(null));
    }
    clone.setLinkedTo(contact.getLinkedTo());
    clone.setInfo(contact.getInfo());
    return clone;
  }

  public String checkForContactChanges(Contact oldContact, Contact contactAfterModification) {
    String message = "";
    Javers javers = JaversBuilder.javers().build();
    Contact beforeContact = cloneContact(oldContact);
    Contact afterContact = cloneContact(contactAfterModification);
    ContactDto beforeContactDto = contactMapper.contactToContactDto(beforeContact);
    ContactDto afterContactDto = contactMapper.contactToContactDto(afterContact);
    List<ContactInfo> beforeEmails = new ArrayList<ContactInfo>();
    List<ContactInfo> afterEmails = new ArrayList<ContactInfo>();
    for (ContactInfo info : beforeContact.getInfo()) {
      if (info.getInfoType().equals(ContactInfoEnum.EMAIL)) {
        beforeEmails.add(info);
      }
      beforeContactDto.getInfos().add(contactInfoMapper.contactInfoToContactInfoDto(info));
    }
    for (ContactInfo info : afterContact.getInfo()) {
      if (info.getInfoType().equals(ContactInfoEnum.EMAIL)) {
        afterEmails.add(info);
      }
      afterContactDto.getInfos().add(contactInfoMapper.contactInfoToContactInfoDto(info));
    }
    for (Document doc : beforeContact.getKyc().getDocuments()) {
      beforeContactDto.getKyc().getDocuments().add(documentMapper.documentToDocumentDto(doc));
    }
    for (Document doc : afterContact.getKyc().getDocuments()) {
      afterContactDto.getKyc().getDocuments().add(documentMapper.documentToDocumentDto(doc));
    }
    Diff diff = javers.compare(beforeContactDto, afterContactDto);
    List<ValueChange> changes = diff.getChangesByType(ValueChange.class);
    List<NewObject> added = diff.getChangesByType(NewObject.class);
    List<ObjectRemoved> removed = diff.getChangesByType(ObjectRemoved.class);
    //System.out.println("global changes " + diff);
    for (ValueChange valueChange : changes) {
      //System.out.println(formatSimpleChange(valueChange));
      message += formatSimpleChange(valueChange);
    }
    for (NewObject valueChange : added) {
      String addNotif = valueChange.getAffectedGlobalId().toString();
      String field = addNotif.substring(addNotif.indexOf("#") + 1);
      if (field.contains("/")) {
        field = field.substring(0, field.indexOf("/"));
      }
      //System.out.println("added: " + addNotif.substring(addNotif.indexOf("#")));
      message += "-" + field + " added\n";
    }
    for (ObjectRemoved valueChange : removed) {
      String deleteNotif = valueChange.getAffectedGlobalId().toString();
      String field = deleteNotif.substring(deleteNotif.indexOf("#") + 1);
      if (field.contains("/")) {
        field = field.substring(0, field.indexOf("/"));
      }
      //System.out.println("removed: " + field);
      message += "-" + field + " removed\n";
    }
    // collection diff
    // Diff collectionDiff = javers.compareCollections(beforeContactDto.getEmails(),
    // afterContactDto.getEmails(),
    // ContactInfoDto.class);
    Diff collectionDiff = javers.compareCollections(beforeEmails, afterEmails, ContactInfo.class);
    //System.out.println("collection changes " + collectionDiff);

    //System.out.println("message " + message);
    return message;
  }

  public void checkForRelationChanges(Contact oldContact, Contact contactAfterModification) {
    Javers javers = JaversBuilder.javers().build();
    Contact beforeContact = cloneContactRelations(oldContact);
    Contact afterContact = cloneContactRelations(contactAfterModification);
    ContactDto beforeContactDto = contactMapper.contactToContactDto(beforeContact);
    ContactDto afterContactDto = contactMapper.contactToContactDto(afterContact);
    Diff diff = javers.compare(beforeContactDto, afterContactDto);

    //System.out.println("relation changes " + diff);
  }

  protected Contact cloneContactRelations(Contact contact) {
    Contact clone = new Contact();
    clone.setId(contact.getId());
    clone.setRelations(contact.getRelations());
    return clone;
  }

  public void checkForActivitiesChanges(Contact oldContact, Contact contactAfterModification) {
    Javers javers = JaversBuilder.javers().build();
    Contact beforeContact = cloneContactActivities(oldContact);
    Contact afterContact = cloneContactActivities(contactAfterModification);
    ContactDto beforeContactDto = contactMapper.contactToContactDto(beforeContact);
    ContactDto afterContactDto = contactMapper.contactToContactDto(afterContact);
    Diff diff = javers.compare(beforeContactDto, afterContactDto);

    //System.out.println("activity changes " + diff);
  }

  protected Contact cloneContactActivities(Contact contact) {
    Contact clone = new Contact();
    clone.setId(contact.getId());
    clone.setActivities(contact.getActivities());
    return clone;
  }

  protected Contact cloneContactIntroducersAndCountries(Contact contact) {
    Contact clone = new Contact();
    clone.setId(contact.getId());
    clone.setIntroducers(contact.getIntroducers());
    clone.setCountries(contact.getCountries());
    return clone;
  }

  public String checkForIntroducersAndCountriesChanges(Contact oldContact,
      Contact contactAfterModification) {
    String message = "";
    Javers javers = JaversBuilder.javers().build();
    Contact beforeContact = cloneContactIntroducersAndCountries(oldContact);
    Contact afterContact = cloneContactIntroducersAndCountries(contactAfterModification);
    ContactDto beforeContactDto = contactMapper.contactToContactDto(beforeContact);
    ContactDto afterContactDto = contactMapper.contactToContactDto(afterContact);
    Diff diff = javers.compare(beforeContactDto, afterContactDto);
    List<ValueChange> changes = diff.getChangesByType(ValueChange.class);
    List<NewObject> added = diff.getChangesByType(NewObject.class);
    List<ObjectRemoved> removed = diff.getChangesByType(ObjectRemoved.class);

    for (ValueChange valueChange : changes) {
      //System.out.println(formatSimpleChange(valueChange));
      message += formatSimpleChange(valueChange);
    }
    for (NewObject valueChange : added) {
      String addNotif = valueChange.getAffectedGlobalId().toString();
      String field = addNotif.substring(addNotif.indexOf("#") + 1);
      if (field.contains("/")) {
        field = field.substring(0, field.indexOf("/"));
      }
      //System.out.println("added: " + addNotif.substring(addNotif.indexOf("#")));
      message += "-" + field + " added\n";
    }
    for (ObjectRemoved valueChange : removed) {
      String deleteNotif = valueChange.getAffectedGlobalId().toString();
      String field = deleteNotif.substring(deleteNotif.indexOf("#") + 1);
      if (field.contains("/")) {
        field = field.substring(0, field.indexOf("/"));
      }
      //System.out.println("removed: " + field);
      message += "-" + field + " removed\n";
    }
    //System.out.println("introducers/country message " + message);
    return message;
  }

  public String checkForContactDtoChanges(ContactDto oldContact, ContactDto modifiedDto) {
    StringBuilder messageBuilder = new StringBuilder();
    Javers javers = JaversBuilder.javers().build();
    Diff diff = javers.compare(oldContact, modifiedDto);

    // Process ValueChanges
    diff.getChangesByType(ValueChange.class).stream()
        .filter(change -> shouldProcessChange(change, messageBuilder))
        .map(this::formatSimpleChange)
        .forEach(messageBuilder::append);

    // Process NewObjects
    diff.getObjectsByChangeType(NewObject.class).stream()
        .map(this::getAffectedField)
        .distinct()
        .forEach(field -> messageBuilder.append("-").append(field).append(" added\n"));

    // Process ObjectRemoved
    diff.getObjectsByChangeType(ObjectRemoved.class).stream()
        .map(this::getAffectedField)
        .distinct()
        .forEach(field -> messageBuilder.append("-").append(field).append(" removed\n"));

    return messageBuilder.toString();
  }

  private String getAffectedField(Object object) {
    String notif = object.toString();
    String field = notif.substring(notif.indexOf("#") + 1);
    if (field.contains("/")) {
      field = field.substring(0, field.indexOf("/"));
    }
    return field;
  }

  private boolean shouldProcessChange(ValueChange change, StringBuilder messageBuilder) {
    String field = getAffectedField(change.getAffectedObject());
    if (NON_DUPLICATED_FIELDS.contains(field) && (!messageBuilder.toString().contains(field))) {
      return true;

    }
    return true;
  }

  public String formatSimpleChange(ValueChange valueChange) {
    String fieldName = extractFieldName(valueChange.getPropertyNameWithPath());
    String newValue = valueChange.getRight() != null ? valueChange.getRight().toString() : "";

    StringBuilder changeBuilder = new StringBuilder();

    if (BOOLEAN_FIELDS.contains(fieldName)) {
      boolean enabled = Boolean.parseBoolean(newValue);
      changeBuilder.append(fieldName).append(" is ").append(enabled ? "enabled" : "disabled");
    } else if (fieldName.contains("Description")) {
      changeBuilder.append(fieldName).append(" changed to ").append(Jsoup.parse(newValue).text());
    } else if (fieldName.endsWith("Date")) {
      String formattedDate = formatDateString(newValue);
      changeBuilder.append(fieldName).append(" changed to ").append(formattedDate);
    } else if (PARAMETER_FIELDS.contains(fieldName)) {
      changeBuilder.append(fieldName).append(" changed to ").append(newValue.replace("_", " "));
    } else {
      changeBuilder.append(fieldName).append(" changed to ").append(newValue);
    }

    if (NON_DUPLICATED_FIELDS.contains(fieldName)) {
      changeBuilder.delete(changeBuilder.lastIndexOf("to"), changeBuilder.length());
    }

    return "-" + changeBuilder.toString().trim() + "\n";
  }

  private String extractFieldName(String propertyName) {
    int endIndex = propertyName.contains(".") ? propertyName.indexOf(".") : propertyName.length();
    String fieldName = propertyName.substring(0, endIndex);
    return fieldName.contains("/") ? fieldName.substring(0, fieldName.indexOf("/")) : fieldName;
  }

  private String formatDateString(String dateString) {
    if (dateString == null || dateString.isEmpty()) {
      return "";
    }
    long timestamp = Long.parseLong(dateString);
    SimpleDateFormat formatter = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);
    return formatter.format(new Date(timestamp));
  }
}
