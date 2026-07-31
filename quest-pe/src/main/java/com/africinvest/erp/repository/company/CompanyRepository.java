package com.africinvest.erp.repository.company;

import com.africinvest.erp.domain.commons.AfricinvestEntity;
import com.africinvest.erp.domain.commons.Location;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.deliverable.SpecificMetricMeta;
import com.africinvest.erp.domain.formBuilder.SubmittedForm;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.dto.LongStringPair;
import com.africinvest.erp.dto.company.CompanyShortNameDto;
import com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.Set;

@Repository
public interface CompanyRepository extends JpaRepository<Company, Long>,
        CrudRepository<Company, Long>, CompanyRepositoryCustom, JpaSpecificationExecutor<Company>,
        RevisionRepository<Company, Long, Integer> {

    @Query("select c.id from Company c")
    List<Long> findAllIds();

    Company findBySpecificMetricMetaListContains(SpecificMetricMeta meta);

    @Modifying
    @NativeQuery("update company  set id=?1 where id =?2")
    public void updateCompanyId(Long newId, Long oldId);

    @Query("select distinct company from Company as company where shortName LIKE %?1%")
    public List<Company> findByWordSearch(String word);

    @Query("select distinct company.id from Company as company where company.name = ?1")
    public List<Long> findCompanies(String relatedTo);

    @Query("select distinct company from Company as company where company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.IN_PORTFOLIO")
    public List<Company> findInPortfolioCompanies();

    @Query("select distinct company from Company as company where company.id not in (?1)")
    public List<Company> findRemainingCompanies(List<Long> ids);

    @Query("select distinct company from Company as company where company.active = true")
    public List<Company> findActiveCompanies();

    @Query("select distinct company from Company as company where shortName LIKE %?1% and company.companyStatus = com.africinvest.erp.enumerations.CompanyStatusEnum.IN_PORTFOLIO")
    public List<Company> findByWordSearchInPortfolioCompanies(String word);

    public List<Company> findByShortName(String shortname);

    public List<Company> findByShortNameAndActiveIsTrue(String shortname);

    public Long countByShortName(String word);

    @Query("select count(company) from Company as company where (company.shortName =?1 or company.name = ?2) and  company.category = com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum.INVESTOR")
    Long countInvestorCompany(String companyShortName, String companyName);

    @Query("select count(company) from Company as company where (company.shortName =?1 or company.name = ?2) and  company.category = com.africinvest.erp.enumerations.AfricinvestEntityCategoryEnum.OTHER and company.type.value = 'SICAR'")
    Long countCompanyBySicarType(String companyShortName, String companyName);

    public Long countByName(String word);

    public List<Company> findByName(String name);

    @Query("SELECT c FROM Company c WHERE LOWER(c.name) LIKE LOWER(:name)")
    List<Company> findByNameLike(@Param("name") String name);


    @NativeQuery("select (CASE WHEN ((select count(id) from action where company_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from activity where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from affiliate where company_id = ?1 OR name_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from committe_membership where company_id = ?1 OR name_id = ?1 OR representing_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from financial where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from impact_data where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(comparator_parameters_id) from comparator_parameters__companies where companies_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from deal where seller_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from document where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from esg_action_plan where company_id = ?1 OR responsible_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from financial_banking where company_id = ?1) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from financial_classic where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from financial_insurance where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from fund_cashflow where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from impact_banking where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from impact_classic where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from impact_insurance where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from meeting where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from shareholding where company_id = ?1 OR shareholder_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from ai_users where company_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(ACTIVITY_ID) from ACTIVITIES_RELATEDTO where AFRICINVESTENTITYSUMMARY_ID = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from company where parentGroup_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from benificial_owner where name_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from contact where parentGroup_id = ?1 OR employee_id = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(FUNDRAISING_ID) from FUNDRAISING_SOURCE where SOURCE_ID = ?1 ) > 0) "
            + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from relation where name_id = ?1) > 0) "
            + "THEN '1' else '0' END)")
    public String companyExistence(Long id);

    // Partially Exited Portfolio Company(a ajouter)
    @Query("select count(company) from Company as company  where company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.IN_PORTFOLIO or company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.EXITED")
    public Long countInPortfolioAndExitedAndPartiallyExitedPortfolioCompanies();

    // Partially Exited Portfolio Company(a ajouter)
    @Query("select count(company) from Company as company  where  company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.EXITED ")
    public Long countExitedAndPartiallyExitedPortfolioCompanies();

    // Partially Exited Portfolio Company(a ajouter)
    @Query("select count(company) from Company as company  where company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.IN_PORTFOLIO")
    public Long countInPortfolioAndPartiallyExitedPortfolioCompanies();

    @Query("select count(company) from Company as company  where company.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.IN_PORTFOLIO")
    public int countInPortfolioCompanies();

    @Query("select count(company) from Company as company  where upper(company.monitoringCategory.value) like  'WATCH%LIST' and company.companyStatus = com.africinvest.erp.enumerations.CompanyStatusEnum.IN_PORTFOLIO")
    public int countWatchListCompanies();

    @Query("select count(company.id) from Company as company where company.companyStatus = com.africinvest.erp.enumerations.CompanyStatusEnum.PIPELINE AND company.country.id = ?1")
    public int countPipelineCompaniesByCountry(Long countryId);

    public Page<Company> findAll(Pageable pageable);


    @Query("select distinct comp.shortName from Company as comp where comp.active=true")
    public List<String> findAllShortNames();

    @Query("select distinct comp.name from Company as comp where comp.active=true")
    public List<String> findAllByName();


    void deleteById(Long id);

    public List<Company> findAllByDynamicCompanyStatusIsNull();

    /**
     * affinity updates
     **/
    @Modifying
    @Query("update Company c set c.name=?2 where c.id= ?1")
    void updateName(Long id, String name);

    @Modifying
    @Query("update Company c set c.website=?2 where c.id= ?1")
    void updateWebsite(Long id, String website);

    @Modifying
    @Query("update Company c set c.businessDescription=?2 where c.id= ?1")
    void updateBusinessDescription(Long id, String value);

    @Modifying
    @Query("update Company c set c.businessModelType=?2 where c.id= ?1")
    void updateBusinessModelType(Long id, Parameter value);

    @Modifying
    @Query("update Company c set c.numberOfEmployees=?2 where c.id= ?1")
    void updateNumberOfEmployees(Long id, Long value);

    @Modifying
    @Query("update Company c set c.yearOfStartOfActivity=?2 where c.id= ?1")
    void updateYearOfStartActivity(Long id, Integer year);

    @Modifying
    @Query("update Company c set c.femaleLed=?2 where c.id= ?1")
    void updateFemaleLed(Long id, Boolean value);

    @Modifying
    @Query("update Company c set c.youthLed=?2 where c.id= ?1")
    void updateYouthLed(Long id, Boolean value);

    @Modifying
    @Query("update Company c set c.africinvestSector=?2 where c.id= ?1")
    void updateAfricinvestSector(Long id, Parameter value);

    @Modifying
    @Query("update Company c set c.country=?2 where c.id= ?1")
    void updateCountry(Long id, Location value);

    @Modifying
    @Query("update Company c set c.address=?2 where c.id= ?1")
    void updateAddress(Long id, String value);

    List<Company> findAll();

    @Query("select distinct comp from Company as comp where comp.id in ?1")
    List<Company> findByIds(List<Long> ids);


    @Query("select new com.africinvest.erp.dto.LongStringPair(company.id, s.name) from Company as company left join company.sectors s")
    List<LongStringPair> findAllJoinFetchSectors();

    @Query("select new com.africinvest.erp.dto.LongStringPair(company.id, d.firstInvestment.investmentEntity.name) from Company as company left join company.deals d")
    List<LongStringPair> findAllJoinFetchFunds();

    @Query("select new com.africinvest.erp.dto.LongStringPair(s.id, s.name) from Company as company left join company.sectors s where company.id = ?1")
    List<LongStringPair> findAllJoinFetchSectorsByCompanyId(Long companyId);

    List<Company> findAllByDynamicRoleBasedAccessConfigurationIsNull();

    @Query("select distinct company from Company as company left join company.contacts companyContact where companyContact.id = ?1")
    public List<Company> findCompaniesByMainContact(Long id);

    @Query(
            "select distinct new com.africinvest.erp.domain.company.Company(company.id, company.name, company.shortName, company.category) from Company as company "
                    +
                    "inner join company.deals as deal where deal.dynamicLifeCycle.workflowInstance.currentStatus in (select st from deal.dynamicLifeCycle.workflowDefinition.cashflowStatusList as st)"
                    +
                    " and company.shortName LIKE %?1% order by company.name")
    List<Company> findInPortfolioDealCompanies(String word);

    @Query(
            "select distinct company from Company as company "
                    +
                    "inner join company.deals as deal where deal.dynamicLifeCycle.workflowInstance.currentStatus in (select st from deal.dynamicLifeCycle.workflowDefinition.cashflowStatusList as st)"
                    +
                    " and company.shortName = ?1 order by company.name")
    List<Company> getInPortfolioDealCompanies(String word);


    @Modifying
    @Query("update Company c set c.auditors=null where c.auditors.id= ?1")
    void dissociateCompanyAuditors(Long id);

    @Modifying
    @Query("update Company c set c.parentGroup=null where c.parentGroup.id= ?1")
    void dissociateCompanyParentGroup(Long id);

    @Query("select distinct company from Company as company ,Investor as investor  where investor.investorEntity.id =company.id and  investor.id =?1")
    Company findByInvestor_Id(Long id);

    public List<Company> findByCategory(AfricinvestEntityCategoryEnum category);

    public List<Company> findByAddressIsNotNull();

    public List<Company> findByCountryIsNotNull();

    @Query("select distinct comp from Company as comp,Investor as inv where inv.company.id =comp.id and inv.id in ?1 and   comp.active=true")
    public List<Company> findByInvestorIdIn(List<Long> ids);

    Optional<Company> findByUniqueIdentifier(String uniqueIdentifier);

    @NativeQuery("SELECT * FROM company WHERE id IN (SELECT company_id FROM project WHERE promoter_id = ?1)")
    List<Company> findByPromoterId(Long promoterId);

    @Query("SELECT c FROM Company c JOIN c.auditorsList a WHERE a.id = :id")
    Set<AfricinvestEntity> findCompaniesByAuditorId(@Param("id") Long id);

    @Query("SELECT a from Company c JOIN c.auditorsList a where c.id = :id")
    Set<AfricinvestEntity> findAuditorsByCompanyId(@Param("id") Long id);

    Set<Company> findCompaniesByParentGroup_Id(Long parentGroupId);

    @Query("SELECT new com.africinvest.erp.dto.company.CompanyShortNameDto(c.id, c.name, c.shortName, c.dynamicCompanyStatus) FROM Company c WHERE c.category = ?1")
    List<CompanyShortNameDto> findCompanyShortNameDtoByCategory(AfricinvestEntityCategoryEnum category);

    @Query("SELECT COUNT(c.id) FROM Company c WHERE c.uniqueIdentifier = ?1")
    Long countByUniqueIdentifier(String companyId);

    List<Company> findCompaniesByHasGrantIsTrue();

    Optional<List<Company>> findByIdIn(List<Long> idList);

    List<Company> findAllByIdIn(List<Long> ids);

    List<Company> findByCategoryAndTypeIsNull(AfricinvestEntityCategoryEnum category);

    List<Company> findByCategoryNot(AfricinvestEntityCategoryEnum category);

    @Modifying
    @Query("UPDATE Company cls SET cls.auditField = CASE WHEN cls.auditField IS NULL THEN true WHEN cls.auditField = true THEN false ELSE true END WHERE cls.id = ?1")
    void toggleAuditField(Long id);

    @Query("SELECT c.submittedForm FROM Company c WHERE c.id IN :companiesIds")
    List<SubmittedForm> findSubmittedFormsByCompaniesIds(@Param("companiesIds") Set<Long> companiesIds);

    @Query("SELECT c FROM Company c WHERE c.submittedForm.id = :submittedFormId")
    List<Company> findBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Query("SELECT DISTINCT c FROM FollowUp f " +
            "JOIN f.documents d " +
            "JOIN f.relatedTo aes " +
            "JOIN Company c ON aes.id = c.id " +
            "WHERE d.id = :documentId")
    Set<Company> findCompaniesByFollowUpDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT c FROM Activity a " +
            "JOIN a.documents d " +
            "JOIN a.relatedTo aes " +
            "JOIN Company c ON aes.id = c.id " +
            "WHERE d.id = :documentId")
    Set<Company> findCompaniesByActivityDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT c FROM Company c JOIN c.metricConfigurations m")
    List<Company> findCompaniesWithMetrics();

    @Modifying(clearAutomatically = true, flushAutomatically = false)
    @Query(value = "DELETE FROM company WHERE id = ?1", nativeQuery = true)
    void deleteByIdNative(Long id);

    @Modifying
    @Query(value = "DELETE FROM company__company_owners WHERE company_id = ?1", nativeQuery = true)
    void deleteCompanyOwnersByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_OPERATION_COUNTRIES_PARTICIPATION WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesOperationCountriesParticipationByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_OPERATION_COUNTRIES WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesOperationCountriesByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_INDUSTRY WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesIndustryByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_SECTORS WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesSectorsByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_SECTORS_PARTICIPATION WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesSectorsParticipationByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANY_SECTORS WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompanySectorsByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_SUB_INDUSTRY WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesSubIndustryByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANIES_SUB_INDUSTRIES WHERE COMPANY_ID = ?1", nativeQuery = true)
    void deleteCompaniesSubIndustriesByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM COMPANY_AUDITORS WHERE Company_id = ?1", nativeQuery = true)
    void deleteCompanyAuditorsByCompanyId(Long companyId);

    @Modifying
    @Query(value = "DELETE FROM company__specific_metric_meta_list WHERE company_id = ?1", nativeQuery = true)
    void deleteCompanySpecificMetricMetaListByCompanyId(Long companyId);

    @Modifying
    @Query("update Company c set c.fullAddress = null where c.id = ?1")
    void detachFullAddress(Long companyId);
}