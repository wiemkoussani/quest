package com.africinvest.erp.repository.crm;

import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.crm.ContactInfo;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import com.africinvest.erp.enumerations.AfricinvestEntityEnumType;
import com.africinvest.erp.enumerations.ContactInfoEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface ContactRepository
        extends JpaRepository<Contact, Long>,
        GenericDeleteRepository<Contact, Long>,
        ContactRepositoryCustom,
        JpaSpecificationExecutor<Contact>,
        RevisionRepository<Contact, Long, Integer> {

    public List<Contact> findAll();

    public List<Contact> findAllByIdIn(List<Long> ids);

    @Query("select c from Contact c where CONCAT(c.firstName, ' ', c.lastName) in ?1")
    public List<Contact> findAllByFullNameIn(List<String> fullName);

    public List<Contact> findAllByDisabledFalseAndMainMailNotNullAndEmployeeNotNull()
            throws EntityNotFoundException;

    public Page<Contact> findAll(Specification spec, Pageable pageable);

    public List<Contact>
    findAllByDisabledFalseAndMainMailNotNullAndEmployeeNotNullOrderByCreationDateDesc();

    @Query(
            "select distinct contact from Contact as contact left join contact.relations as relation where (contact.employee.id = ?1 OR relation.name.id = ?1) ORDER BY creationDate DESC")
    public Page<Contact> findAllCompanyContacts(Long id, Pageable pageable);

    @Query(
            "select distinct Count(contact) from Contact as contact left join contact.relations as relation where contact.employee.id = ?1 OR relation.name.id = ?1")
    public Long countDealCompanyContact(Long id);

    @Query(
            "select distinct contact from Contact as contact where firstName LIKE %?1%  OR lastName LIKE %?1%")
    public List<Contact> findByWordSearch(String word);

    @Query(
            "select distinct contact from Contact as contact where firstName LIKE %?1%  OR lastName LIKE %?1%")
    public List<Contact> findParcialByWordSearch(String word, Pageable pageable);


    @Query(
            "select distinct contact.id from Contact as contact where concat(contact.firstName,' ',contact.lastName) = ?1 or contact.firstName = ?1 or contact.lastName = ?1")
    public List<Long> findParticipants(String participants);

    @NativeQuery("select SUM(value) from( SELECT COUNT(value) as value FROM contact_info where infoType='EMAIL' and value =?1) x")
    public int countMail(String mail);

    @NativeQuery("select SUM(value) from( SELECT COUNT(value) as value FROM contact_info where infoType='EMAIL' and value in ?1) x")
    public int countMails(List<String> mails);

    @Query(
            "select distinct contact from Contact as contact left join contact.relations as relation where (contact.employee.id = ?1 OR relation.name.id = ?1 )")
    public Page<Contact> findAllInvestorContacts(Long id, Pageable pageable);

    @Query(
            "select Count(contact) from Contact as contact left join contact.relations as relation where (contact.employee.id = ?1 OR relation.name.id = ?1 )")
    public Long countAllInvestorContacts(Long id);

    public List<Contact> findByLastNameAndFirstName(String lastname, String firstname);


    @NativeQuery(
            "select (CASE WHEN ((select count(INTRODUCER_ID) from CONTACT_INTRODUCERS where CONTACT_ID = ?1 OR  INTRODUCER_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from committe_membership where name_id = ?1 OR representing_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(mails) from contact__mails where Contact_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(phones) from contact__phones where Contact_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(ACTIVITY_ID) from EXTERNAL_PARTICIPANTS where PARTICIPANT_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from email where mailOwner_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FICHEESG_ID) from FICHEESG_CONTACTS where CONTACT_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_ACMEMBER where ACMEMBER_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_ADMINISTRATION where ADMINISTRATION_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_CAPITALCALLS where CAPITALCALLS_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_FUNDRAISING where FUNDRAISING_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_LEGAL where LEGAL_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_MONITORING where MONITORING_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_PROXYACMEMBER where PROXYACMEMBER_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDCONTACTS_ID) from FUNDCONTACTS_SIGNATORY where SIGNATORY_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUND_ID) from FUND_ACCOMPOSITION where ACCOMPOSITION_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUND_ID) from FUND_ICCOMPOSITION where ICCOMPOSITION_ID = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUND_ID) from FUND_KEYPERSON where KEYPERSON_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUND_ID) from FUND_LEGALREPRESENTATIVE where LEGALREPRESENTATIVE_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from phone where phoneOwner_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from relation where relationOwner_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(ACTIVITY_ID) from ACTIVITIES_RELATEDTO where AFRICINVESTENTITYSUMMARY_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from affiliate where name_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from benificial_owner where name_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from co_investor where name_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDRAISING_ID) from FUNDRAISING_CONTACTS where CONTACT_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from shareholding where shareholder_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(SPV_ID) from SPV_DIRECTORS where DIRECTOR_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(SPV_ID) from SPV_AUTHORIZED_SIGNATORIES where AUTHORIZED_SIGNATORIES_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(SPV_ID) from SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS where NAME_SIGNATORIES_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(spv_id) from shareholding_spv where shareholder_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from fees where advisor_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from fees where provider_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUND_MEETING_ID) from FUND_MEETING_RELATEDTO where MANAGEMENTMEETING_ID = ?1 ) > 0) "
                    + "THEN '1' else '0' END)")
    public String contactExistence(Long id);

    @Query(
            "select contact from Contact contact left join contact.info as info where info.infoType = ?1 AND UPPER(info.value) = UPPER(?2)")
    public List<Contact> findConflictedContactByMainMail(ContactInfoEnum infoEnum, String email);

    @Query(
            "select contact from Contact as contact where CONCAT(contact.firstName,' ',contact.lastName) = ?1 ")
    public List<Contact> findByFullName(String fullName);

    public List<Contact> findByEmployerShortcutIdIn(List<Long> ids);

    public List<Contact> findAllByIdInAndEmployerShortcutTypeIn(
            List<Long> ids, List<AfricinvestEntityEnumType> types);

    public List<Contact> findAllByEmployerShortcutTypeIn(List<AfricinvestEntityEnumType> types);

    @Query(
            "select Count(contact) from Contact contact left join contact.info as info where contact.id != ?1 AND info.infoType = ?2 AND UPPER(info.value) = UPPER(?3)")
    public Long countAllExistingInfo(Long contactId, ContactInfoEnum infoType, String value);

    @Modifying
    @NativeQuery("delete from CONTACT_INTRODUCERS where CONTACT_ID = ?1 OR  INTRODUCER_ID = ?1")
    public void deleteContactIntroducer(Long contactId);

    public List<Contact> findByFollowersContains(AIUser user);

    @Modifying
    @NativeQuery("delete from CONTACT_INTRODUCERS where INTRODUCER_ID = ?1")
    public void updateOnUserDelete(Long userId);

    @Modifying
    @NativeQuery("UPDATE contact SET contactOwnerShortcut_id = NULL WHERE contactOwnerShortcut_id IN (SELECT id FROM africinvest_entity_summary WHERE id = :summaryId)")
    void clearContactOwnerShortcut(@Param("summaryId") Long summaryId);

    List<Contact> findByFirstNameAndLastName(String firstName, String lastName);

    @NativeQuery("select contact.*  from contact  inner join  CONTACT_COUNTRIES contact_countires on contact_countires.CONTACT_ID=contact.id;")
    public List<Contact> findContactsHavingCountries();

    Contact findByInfo(ContactInfo contactInfo);

    @NativeQuery("SELECT DISTINCT c.id FROM contact AS c INNER JOIN contact__info AS cci ON c.id = cci.contact_id Inner JOIN contact_info as ci ON cci.info_id = ci.id WHERE ci.value is not null AND ci.infoType = 'Email' AND ci.main = true;")
    public Set<Long> findAllContactIdsMainMailNotNull();

    @Modifying
    @NativeQuery("update deal set  source_id= null where source_id = ?1")
    public void updateDealSourceName(Long contactId);

    @Query("select contact.id from Contact as contact")
    List<Long> findAllContactIds();

    public Optional<Contact> findByCinPassport(String cinPassport);

    @NativeQuery("select * from contact where id in (select promoter_id from project where company_id  in (select id from company where uniqueIdentifier = ?1))")
    public Optional<Contact> findByCompanyRelatedToProject(String companyUniqueIdentifier);

    public Optional<List<Contact>> findByIdIn(List<Long> idList);

    @Modifying
    @NativeQuery("delete from USERS_FOLLOWED_CONTACTS where CONTACT_ID =?1")
    void deleteUsersFollowedByContactId(Long id);

    @Modifying
    @Query("UPDATE Contact cls SET cls.auditRelated = CASE WHEN cls.auditRelated IS NULL THEN true WHEN cls.auditRelated = true THEN false ELSE true END WHERE cls.id = ?1")
    void toggleAuditField(Long id);

    @Query("SELECT c.submittedForm FROM Contact c WHERE c.id IN :contactIds")
    List<SubmittedForm> findSubmittedFormsByContactIds(@Param("contactIds") Set<Long> contactIds);

    @Query("SELECT c FROM Contact c WHERE c.submittedForm.id = :submittedFormId")
    List<Contact> findBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Query("SELECT DISTINCT ct FROM Activity a " +
            "JOIN a.documents d " +
            "JOIN a.relatedTo aes " +
            "JOIN Contact ct ON aes.id = ct.id " +
            "WHERE d.id = :documentId")
    Set<Contact> findContactsByActivityDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT c FROM Activity a " +
            "JOIN a.documents d " +
            "JOIN a.extParticipants c " +
            "WHERE d.id = :documentId")
    Set<Contact> findExternalParticipantsContactsByDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT ct FROM FollowUp f " +
            "JOIN f.documents d " +
            "JOIN f.relatedTo aes " +
            "JOIN Contact ct ON aes.id = ct.id " +
            "WHERE d.id = :documentId")
    Set<Contact> findContactsByFollowUpDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT c FROM Contact c " +
            "JOIN c.kyc k " +
            "JOIN k.submittedForm sf " +
            "WHERE sf.id = :submittedFormId")
    List<Contact> findContactsKycContactBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Modifying
    @Query("update Contact c set c.category = :category where c.id = :contactId")
    void updateCategoryById(
            @Param("contactId") Long contactId,
            @Param("category") AfricinvestEntityCategoryEnum category
    );

    @Modifying
    @NativeQuery("delete from mass_mail_info where contactId = ?1")
    void deleteMassMailInfoByContactId(Long contactId);

    @Modifying
    @NativeQuery("""
                delete from mail_job__mail_infos
                where mailInfos_id in (
                    select id from mass_mail_info where contactId = :contactId
                )
            """)
    void deleteMailJobMassMailInfoLinksByContactId(@Param("contactId") Long contactId);

    @Modifying
    @NativeQuery("delete from Company_AfricinvestEntity where contacts_id = ?1")
    void deleteCompanyContactsByContactId(Long contactId);

    @Modifying
    @NativeQuery("delete from company_opportunity__contacts where contacts_id = ?1")
    void deleteCompanyOpportunityContactsByContactId(Long contactId);

    @Modifying
    @NativeQuery("delete from task_form_company_fields__contacts where contacts_id = ?1")
    void deleteTaskFormCompanyFieldsContactsByContactId(Long contactId);
}
