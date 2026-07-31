package com.africinvest.migration.partitions.bloc77;

import com.africinvest.erp.domain.mailing.MailingMergeTags;
import com.africinvest.erp.enumerations.MailingTagsTypeEnum;
import com.africinvest.erp.repository.mailing.MailingMergeTagsRepository;
import com.africinvest.migration.SpringUtility;
import org.flywaydb.core.api.migration.BaseJavaMigration;
import org.flywaydb.core.api.migration.Context;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class V1_370_0__InitMailingMergeTagsTable extends BaseJavaMigration {

  private final MailingMergeTagsRepository mailingMergeTagsRepository = SpringUtility.getBean(MailingMergeTagsRepository.class);

  @Override
  public void migrate(Context context) throws Exception {
    List<MailingMergeTags> existingTags = mailingMergeTagsRepository.findAll();
    List<MailingMergeTags> createdTags = this.createTagsToSave();
    List<MailingMergeTags> tagsToSave = getTagsToSave(existingTags, createdTags);
    mailingMergeTagsRepository.saveAll(tagsToSave);
  }

  private List<MailingMergeTags> getTagsToSave(List<MailingMergeTags> existingTags, List<MailingMergeTags> createdTags) {
    return existingTags.isEmpty()
        ? createdTags
        : createdTags.stream()
        .filter(createdTag -> existingTags.stream()
            .noneMatch(existingTag ->
                existingTag.getTagValue().equals(createdTag.getTagValue()) &&
                    (existingTag.getType() == null ? createdTag.getType() == null : existingTag.getType().equals(createdTag.getType()))
            )
        )
        .collect(Collectors.toList());
  }


  public List<MailingMergeTags> createTagsToSave() {
    List<MailingMergeTags> mergeTagsToSave = new ArrayList<>();
    mergeTagsToSave.add(new MailingMergeTags("First Name", "firstName", MailingTagsTypeEnum.ContactMassMailDto));
    mergeTagsToSave.add(new MailingMergeTags("Last Name", "lastName", MailingTagsTypeEnum.ContactMassMailDto));
    mergeTagsToSave.add(new MailingMergeTags("Email", "email", MailingTagsTypeEnum.ContactMassMailDto));

    mergeTagsToSave.add(new MailingMergeTags("topic", "topic", MailingTagsTypeEnum.ActionFollowUp));

    mergeTagsToSave.add(new MailingMergeTags("fund", "fund", MailingTagsTypeEnum.ActivityDto));
    mergeTagsToSave.add(new MailingMergeTags("event", "event", MailingTagsTypeEnum.ActivityDto));
    mergeTagsToSave.add(new MailingMergeTags("introducedDate", "startDate", MailingTagsTypeEnum.ActivityDto));
    mergeTagsToSave.add(new MailingMergeTags("subject", "subject", MailingTagsTypeEnum.ActivityDto));
    mergeTagsToSave.add(new MailingMergeTags("relatedTo", "relatedTo", MailingTagsTypeEnum.ActivityDto));
    mergeTagsToSave.add(new MailingMergeTags("participants", "participants", MailingTagsTypeEnum.ActivityDto));

    mergeTagsToSave.add(new MailingMergeTags("username", "username", MailingTagsTypeEnum.AIUser));
    mergeTagsToSave.add(new MailingMergeTags("fullName", "fullName", MailingTagsTypeEnum.AIUser));

    mergeTagsToSave.add(new MailingMergeTags("startDate", "startDate", MailingTagsTypeEnum.Alert));
    mergeTagsToSave.add(new MailingMergeTags("description", "description", MailingTagsTypeEnum.Alert));
    mergeTagsToSave.add(new MailingMergeTags("endDate", "endDate", MailingTagsTypeEnum.Alert));
    mergeTagsToSave.add(new MailingMergeTags("relatedTo", "relatedTo", MailingTagsTypeEnum.Alert));
    mergeTagsToSave.add(new MailingMergeTags("alertType", "alertType", MailingTagsTypeEnum.Alert));

    mergeTagsToSave.add(new MailingMergeTags("companyName", "companyName", MailingTagsTypeEnum.CompanyDto));
    mergeTagsToSave.add(new MailingMergeTags("sector", "sector", MailingTagsTypeEnum.CompanyDto));
    mergeTagsToSave.add(new MailingMergeTags("country", "country", MailingTagsTypeEnum.CompanyDto));


    mergeTagsToSave.add(new MailingMergeTags("username", "username", MailingTagsTypeEnum.CompanyPortalUser));
    mergeTagsToSave.add(new MailingMergeTags("fullName", "fullName", MailingTagsTypeEnum.CompanyPortalUser));

    mergeTagsToSave.add(new MailingMergeTags("dealName", "dealName", MailingTagsTypeEnum.Deal));

    mergeTagsToSave.add(new MailingMergeTags("applicant", "applicant", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("requestApplicant", "requestApplicant", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("answerText", "answerText", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("requestText", "requestText", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("requestedStatus", "requestedStatus", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("validator", "validator", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("applicantEmail", "applicantEmail", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("dealName", "dealName", MailingTagsTypeEnum.DynamicMoreInformationRequest));
    mergeTagsToSave.add(new MailingMergeTags("validatorEmail", "validatorEmail", MailingTagsTypeEnum.DynamicMoreInformationRequest));

    mergeTagsToSave.add(new MailingMergeTags("applicant", "applicant", MailingTagsTypeEnum.DynamicStatusModificationRequest));
    mergeTagsToSave.add(new MailingMergeTags("requestedStatus", "requestedStatus", MailingTagsTypeEnum.DynamicStatusModificationRequest));
    mergeTagsToSave.add(new MailingMergeTags("applicantEmail", "applicantEmail", MailingTagsTypeEnum.DynamicStatusModificationRequest));
    mergeTagsToSave.add(new MailingMergeTags("dealName", "dealName", MailingTagsTypeEnum.DynamicStatusModificationRequest));
    mergeTagsToSave.add(new MailingMergeTags("currentStatus", "currentStatus", MailingTagsTypeEnum.DynamicStatusModificationRequest));

    mergeTagsToSave.add(new MailingMergeTags("applicant", "applicant", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("requestedStatus", "requestedStatus", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("dealId", "dealId", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("applicantEmail", "applicantEmail", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("dealName", "dealName", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("validator", "validator", MailingTagsTypeEnum.DynamicValidationRequest));
    mergeTagsToSave.add(new MailingMergeTags("validatorEmail", "validatorEmail", MailingTagsTypeEnum.DynamicValidationRequest));

    mergeTagsToSave.add(new MailingMergeTags("location", "location", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("eventType", "eventType", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("endDate", "endDate", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("funds", "funds", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("eventName", "eventName", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("relatedTo", "relatedTo", MailingTagsTypeEnum.Event));
    mergeTagsToSave.add(new MailingMergeTags("startDate", "startDate", MailingTagsTypeEnum.Event));

    mergeTagsToSave.add(new MailingMergeTags("doa", "doa", MailingTagsTypeEnum.FtiGrant));
    mergeTagsToSave.add(new MailingMergeTags("companyName", "companyName", MailingTagsTypeEnum.FtiGrant));
    mergeTagsToSave.add(new MailingMergeTags("primeCategory", "primeCategory", MailingTagsTypeEnum.FtiGrant));

    mergeTagsToSave.add(new MailingMergeTags("username", "username", MailingTagsTypeEnum.InvestorPortalUser));
    mergeTagsToSave.add(new MailingMergeTags("fullName", "fullName", MailingTagsTypeEnum.InvestorPortalUser));

    mergeTagsToSave.add(new MailingMergeTags("event", "event", MailingTagsTypeEnum.MeetingDto));
    mergeTagsToSave.add(new MailingMergeTags("subject", "subject", MailingTagsTypeEnum.MeetingDto));
    mergeTagsToSave.add(new MailingMergeTags("introducedDate", "startDate", MailingTagsTypeEnum.MeetingDto));
    mergeTagsToSave.add(new MailingMergeTags("participants", "participants", MailingTagsTypeEnum.MeetingDto));

    mergeTagsToSave.add(new MailingMergeTags("receivableType", "receivableType", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("amount", "amount", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("currency", "currency", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("paymentDate", "paymentDate", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("invoiceDate", "invoiceDate", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("receiver", "receiver", MailingTagsTypeEnum.Receivable));
    mergeTagsToSave.add(new MailingMergeTags("payer", "payer", MailingTagsTypeEnum.Receivable));


    mergeTagsToSave.add(new MailingMergeTags("topic", "topic", null));
    mergeTagsToSave.add(new MailingMergeTags("username", "username", null));
    mergeTagsToSave.add(new MailingMergeTags("rejectionReason", "rejectionReason", null));
    mergeTagsToSave.add(new MailingMergeTags("taskName", "taskName", null));
    mergeTagsToSave.add(new MailingMergeTags("deblockedAmount", "deblockedAmount", null));
    mergeTagsToSave.add(new MailingMergeTags("sliceName", "sliceName", null));
    mergeTagsToSave.add(new MailingMergeTags("subject", "subject", null));
    mergeTagsToSave.add(new MailingMergeTags("validator", "validator", null));
    mergeTagsToSave.add(new MailingMergeTags("requestedStatus", "requestedStatus", null));
    mergeTagsToSave.add(new MailingMergeTags("resetPasswordUrl", "resetPasswordUrl", null));
    mergeTagsToSave.add(new MailingMergeTags("dealName", "dealName", null));
    mergeTagsToSave.add(new MailingMergeTags("fundName", "fundName", null));
    mergeTagsToSave.add(new MailingMergeTags("message", "message", null));
    mergeTagsToSave.add(new MailingMergeTags("accessToken", "accessToken", null));
    mergeTagsToSave.add(new MailingMergeTags("name", "name", null));
    mergeTagsToSave.add(new MailingMergeTags("client", "client", null));
    mergeTagsToSave.add(new MailingMergeTags("password", "password", null));
    mergeTagsToSave.add(new MailingMergeTags("applicationBaseUrl", "applicationBaseUrl", null));


    return mergeTagsToSave;
  }
}