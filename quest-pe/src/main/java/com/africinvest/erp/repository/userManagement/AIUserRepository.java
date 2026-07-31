package com.africinvest.erp.repository.userManagement;

import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.enumerations.UserAccountStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.NativeQuery;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Set;

@Repository
public interface AIUserRepository
        extends AIUserRepositoryCustom, CrudRepository<AIUser, Long>, JpaSpecificationExecutor<AIUser>,
        RevisionRepository<AIUser, Long, Integer> {

    @Query("SELECT DISTINCT u FROM AIUser u " +
            "LEFT JOIN FETCH u.roles r " +
            "LEFT JOIN FETCH r.operations " +
            "WHERE u.login = :login")
    AIUser findByLoginWithRolesAndOperations(@Param("login") String login);

    @Query("SELECT DISTINCT u FROM AIUser u " +
            "LEFT JOIN FETCH u.roles " +
            "WHERE u.login = :login")
    AIUser findByLoginWithRoles(@Param("login") String login);

    AIUser findByLogin(String username);

    @Query("SELECT a.id FROM AIUser a WHERE a.login = :login")
    Long findIdByLogin(@Param("login") String login);

    AIUser getById(Long id);

    @Modifying
    @Query("update AIUser user set locked=false, nbFailed=0 where user.login=?1")
    public void unlockAccountByUsername(String username);

    public List<AIUser> findAll();

    @Query("from AIUser aiuser where aiuser.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER  and aiuser.disabled=false order by aiuser.firstName asc NULLS FIRST")
    public List<AIUser> findAllActive();

    @Query("select user from AIUser as user left join user.position position where position.value = ?1")
    public List<AIUser> findByPosition(String position);

    @Query("from AIUser aiuser where aiuser.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER  and aiuser.disabled=false order by aiuser.firstName asc NULLS FIRST")
    public Page<AIUser> findAllActiveByPage(Pageable pageable);

    @Query("select distinct count(aiuser) from AIUser aiuser where aiuser.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER  and aiuser.disabled=false")
    public Long countAllActive();

    @Query("select distinct user from AIUser as user where user.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER and firstName LIKE %?1% OR lastName LIKE %?1% OR CONCAT(user.firstName, ' ', user.lastName) LIKE %?1% and user.disabled=false order by user.firstName ")
    public List<AIUser> findByWordSearch(String word);

    @Query("select distinct user from AIUser as user where user.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER and firstName LIKE %?1% OR lastName LIKE %?1% and user.disabled=false")
    public List<AIUser> findParcialByWordSearch(String word, Pageable pageable);

    public int countByLogin(String username);

    @Query("select distinct user from AIUser as user where user.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER and user.disabled=false")
    public List<AIUser> findUsers();

    @NativeQuery("select (CASE WHEN ((select count(ACTION_ID) from ACTION_OWNERS where OWNER_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(ACTIVITY_ID) from INTERNAL_PARTICIPANTS where PARTICIPANT_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from activity where introducer_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_BOARD_REPRESENTATIVES where BOARD_REPRESENTATIVES_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_DUE_DILIGENCE where DUE_DILIGENCE_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_EXECUTION where EXECUTION_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_EXIT where EXIT_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_SOURCING where SOURCING_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(DEAL_TEAM_ID) from DEAL_TEAM_MONITORING where MONITORING_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from deal_team where complianceOfficer_id = ?1 OR esgOfficer_id = ?1 OR executiveManager_id = ?1 OR fundOfficer_id = ?1  OR legalOfficer_id  = ?1 OR teamLead_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(EVENT_ID) from EVENT_USER where USER_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from more_information_request where applicant_id = ?1 OR concerned_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from notification where user_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from status_modification_request where applicant_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from validation_request where applicant_id = ?1 OR validator_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(AFFILIATE_ID) from AFFILIATES_BOARD_REPRESENTATIVES where REPRESENTATIVE_ID = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from affiliate where name_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from benificial_owner where name_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from co_investor where name_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(CONTACT_ID) from CONTACT_INTRODUCERS where INTRODUCER_ID = ?1 ) > 0) "
            + "THEN '1' else '0' END)")
    public String userExistence(Long id);

    public List<AIUser> findByLastNameAndFirstName(String lastname, String firstname);

    public List<AIUser> findByLastNameAndFirstNameAndEmail(String lastname, String firstname,
                                                           String email);

    @Query("select user from AIUser as user where CONCAT(user.firstName,' ',user.lastName) = ?1 ")
    public List<AIUser> findByFullName(String fullName);

    @Query("select count(*) from AIUser as user where email = ?1")
    public Long findMailExistance(String mail);

    public AIUser findByEmailAndDisabledFalse(String mail);

    public List<AIUser> findByBackOfficeTrue();

    @Query("SELECT distinct CONCAT(user.firstName,' ',user.lastName) from AIUser as user")
    public List<String> findAllNames();

    public List<AIUser> findByOffice_Id(Long officeId);

    @Query("select distinct aiuser from AIUser as aiuser inner join aiuser.roles as role where aiuser.type = com.africinvest.erp.enumerations.AIUserTypeEnum.USER  and aiuser.disabled=false and role.id = ?1 order by aiuser.firstName asc NULLS FIRST")
    public List<AIUser> findAllActiveUsersByStaticRole(Long roleId);

    public Long countByIdAndSuperAdminTrue(Long id);

    public List<AIUser> findBySuperAdminTrueAndDisabledFalse();

    public List<AIUser> findByIdIn(List<Long> ids);

    public AIUser findByEmail(String email);
    
    @Query("select distinct user from AIUser user where user.disabled = false and (user.firstName LIKE %?1% or user.lastName LIKE %?1%)")
    List<AIUser> findByWord(String word);

    List<AIUser> findAllByIdIn(List<Long> ids);

    @Query("SELECT aiu.id FROM AIUser aiu where aiu.disabled = true  and aiu.enabled = false")
    List<Long> findDisabledUsersIds();

    @Modifying
    @Query("update AIUser set customWorkflow = null where customWorkflow.id = ?1")
    void dissociateWorkflow(Long workflowId);

    @Modifying
    @NativeQuery("""
            DELETE c1 FROM CONTACT_CONTACTOWNERS c1 INNER JOIN CONTACT_CONTACTOWNERS c2 ON c1.CONTACT_ID = c2.CONTACT_ID
            WHERE c1.CONTACTOWNER_ID = :oldOwnerId AND c2.CONTACTOWNER_ID = :newOwnerId AND c1.CONTACT_ID IN (:entityIds)
            """)
    void deleteOldContactsOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                   @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE c1 FROM CONTACT_CONTACTOWNERS_SHORTCUTS c1 INNER JOIN CONTACT_CONTACTOWNERS_SHORTCUTS c2 ON c1.CONTACT_ID = c2.CONTACT_ID
            WHERE c1.CONTACTOWNER_SHORTCUT_ID = :oldOwnerId AND c2.CONTACTOWNER_SHORTCUT_ID = :newOwnerId AND c1.CONTACT_ID IN (:entityIds)
            """)
    void deleteOldContactsOwnerShortcutsWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                            @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM CONTACT_CONTACTOWNERS WHERE CONTACTOWNER_ID = :oldOwnerId AND CONTACT_ID IN (:entityIds)")
    void deleteOldContactsOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM CONTACT_CONTACTOWNERS_SHORTCUTS WHERE CONTACTOWNER_SHORTCUT_ID = :oldOwnerId AND CONTACT_ID IN (:entityIds)")
    void deleteOldContactsOwnerShortcut(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE CONTACT_CONTACTOWNERS SET CONTACTOWNER_ID = :newOwnerId WHERE CONTACTOWNER_ID = :oldOwnerId AND CONTACT_ID IN (:entityIds)")
    void updateContactsOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                             @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE CONTACT_CONTACTOWNERS_SHORTCUTS SET CONTACTOWNER_SHORTCUT_ID = :newOwnerId WHERE CONTACTOWNER_SHORTCUT_ID = :oldOwnerId AND CONTACT_ID IN (:entityIds)")
    void updateContactsOwnerShortcuts(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                      @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE f1 FROM fund__fund_owners f1 INNER JOIN fund__fund_owners f2 ON f1.fund_id = f2.fund_id
            WHERE f1.fundOwners_id = :oldOwnerId AND f2.fundOwners_id = :newOwnerId AND f1.Fund_id IN (:entityIds)
            """)
    void deleteOldFundsOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM fund__fund_owners WHERE fundOwners_id = :oldOwnerId AND fund_id IN (:entityIds)")
    void deleteOldFundsOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE fund__fund_owners SET fundOwners_id = :newOwnerId WHERE fundOwners_id = :oldOwnerId AND fund_id IN (:entityIds)")
    void updateFundsOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                          @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE cu1 FROM company__company_owners cu1 INNER JOIN company__company_owners cu2 ON cu1.company_id = cu2.company_id
            WHERE cu1.companyOwners_id = :oldOwnerId AND cu2.companyOwners_id = :newOwnerId AND cu1.company_id IN (:entityIds)
            """)
    void deleteOldCompaniesOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                    @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM company__company_owners WHERE companyOwners_id = :oldOwnerId AND company_id IN (:entityIds)")
    void deleteOldCompaniesOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE company__company_owners SET companyOwners_id = :newOwnerId WHERE companyOwners_id = :oldOwnerId AND company_id IN (:entityIds)")
    void updateCompaniesOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                              @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE d1 FROM DEALS_OWNERS d1 INNER JOIN DEALS_OWNERS d2 ON d1.DEAL_ID = d2.DEAL_ID
            WHERE d1.OWNER_ID = :oldOwnerId AND d2.OWNER_ID = :newOwnerId AND d1.DEAL_ID IN (:entityIds)
            """)
    void deleteOldDealsOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM DEALS_OWNERS WHERE OWNER_ID = :oldOwnerId AND DEAL_ID IN (:entityIds)")
    void deleteOldDealsOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE DEALS_OWNERS SET OWNER_ID = :newOwnerId WHERE OWNER_ID = :oldOwnerId AND DEAL_ID IN (:entityIds)")
    void updateDealsOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                          @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE i1 FROM investor__investor_owners i1 INNER JOIN investor__investor_owners i2 ON i1.investor_id = i2.investor_id
            WHERE i1.investorOwners_id = :oldOwnerId AND i2.investorOwners_id = :newOwnerId AND i1.Investor_id IN (:entityIds)
            """)
    void deleteOldInvestorsOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                    @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM investor__investor_owners WHERE investorOwners_id = :oldOwnerId AND investor_id IN (:entityIds)")
    void deleteOldInvestorsOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE investor__investor_owners SET investorOwners_id = :newOwnerId WHERE investorOwners_id = :oldOwnerId AND investor_id IN (:entityIds)")
    void updateInvestorsOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                              @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("""
            DELETE iv1 FROM INVESTOR_VEHICLE_OWNERS iv1 INNER JOIN INVESTOR_VEHICLE_OWNERS iv2 ON iv1.INVESTOR_VEHICLE_ID = iv2.INVESTOR_VEHICLE_ID
            WHERE iv1.OWNER_ID = :oldOwnerId AND iv2.OWNER_ID = :newOwnerId AND iv1.INVESTOR_VEHICLE_ID IN (:entityIds)
            """)
    void deleteOldInvestorVehiclesOwnerWhereNewOwnerExists(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                                           @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("DELETE FROM INVESTOR_VEHICLE_OWNERS WHERE OWNER_ID = :oldOwnerId AND INVESTOR_VEHICLE_ID IN (:entityIds)")
    void deleteOldInvestorVehiclesOwner(@Param("oldOwnerId") Long oldOwnerId, @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @NativeQuery("UPDATE INVESTOR_VEHICLE_OWNERS SET OWNER_ID = :newOwnerId WHERE OWNER_ID = :oldOwnerId AND INVESTOR_VEHICLE_ID IN (:entityIds)")
    void updateInvestorVehiclesOwner(@Param("newOwnerId") Long newOwnerId, @Param("oldOwnerId") Long oldOwnerId,
                                     @Param("entityIds") Set<Long> entityIds);

    @Modifying
    @Query("UPDATE AIUser u SET u.lastLoginDate = :lastLoginDate WHERE u.id = :userId")
    void updateLastLoginDate(@Param("userId") Long userId, @Param("lastLoginDate") Date lastLoginDate);

    @Modifying
    @Query("UPDATE AIUser u SET u.lastLoginDate = :lastLoginDate, u.accountStatus = :accountStatus WHERE u.id = :userId")
    void updateLastLoginDateAndStatus(@Param("userId") Long userId,
                                      @Param("lastLoginDate") Date lastLoginDate,
                                      @Param("accountStatus") UserAccountStatusEnum accountStatus);

    @Modifying
    @Query("update CustomRevisionEntity r set r.user = null where r.user.id = ?1")
    void clearUserFromRevisions(Long userId);

    @Modifying
    @Query("update AIUser u set u.company = null where u.company.id = :companyId")
    void nullifyCompanyByCompanyId(@Param("companyId") Long companyId);
}
