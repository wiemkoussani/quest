package com.africinvest.erp.repository.deal;

import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DealProjection;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.parameter.Parameter;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.Status;
import com.africinvest.erp.domain.workflow.WorkflowDefinition;
import com.africinvest.erp.enumerations.DealStatusEnum;
import com.africinvest.erp.repository.base.GenericDeleteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.history.RevisionRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Set;

@Repository
public interface DealRepository
        extends GenericDeleteRepository<Deal, Long>, JpaSpecificationExecutor<Deal>,
        RevisionRepository<Deal, Long, Integer>, DealAuditRepository, DealRepositoryCustom, DealReportingRepository {

    @Query("select deal  from Deal as deal left join deal.hotDeal temp where (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:pipelineList)) AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user))) ORDER BY creationDate DESC")
    public List<Deal> findByOrderByCreationDateDesc(
            @Param("pipelineList") List<Status> pipelineStatusList,
            @Param("user") AIUser user);

    @Query("select deal from Deal as deal where (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList)) AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user))) ORDER BY creationDate DESC")
    public List<Deal> findPortfolio(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("user") AIUser user);

    @Query("select deal.process.currentStatus.name from Deal as deal where deal.company.id = ?1")
    public List<Object> findAllCompanyDealStatus(Long id);


    @Query("select deal  from Deal as deal left join deal.hotDeal temp where (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:pipelineList)) AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user))) ORDER BY deal.hotDeal.rank DESC")
    public List<Deal> findActiveDeals(@Param("pipelineList") List<Status> pipelineStatusList,
                                      @Param("user") AIUser user);

    @Query(
            "select distinct deal from Deal as deal inner join deal.company as company where deal.investmentTypeParameter.investmentType != com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV  AND company.shortName LIKE %:word% AND (deal.disabled = false)"
                    + "AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user))) ORDER BY creationDate DESC")
    public List<Deal> findPartialByWordSearch(@Param("user") AIUser user, @Param("word") String word,
                                              Pageable pageable);

    @Query("select distinct deal from Deal as deal inner join deal.company as company left join deal.firstInvestment.investmentEntity as fund left join deal.coInvestments as coInvestment where  (fund.id = ?1 or coInvestment.investmentEntity.id = ?1)and company.id = ?2 and deal.investmentTypeParameter.investmentType <> com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ")
    public Deal findDealByFundIdAndCompanyId(Long fundId, Long companyId);

    @Query("select distinct deal from Deal as deal inner join deal.company as company left join deal.firstInvestment.investmentEntity as fund left join deal.coInvestments as coInvestment where  (fund.id = ?1 or coInvestment.investmentEntity.id = ?1)and company.id = ?2 and deal.investmentTypeParameter.investmentType <> com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ")
    public Deal findDealByFundIdAndCompanyIdCombination(Long fundId, Long companyId);


    @Query(
            "select distinct deal from Deal as deal inner join deal.company as company where deal.firstInvestment.investmentEntity.id = ?1 and company.shortName = ?2 AND company.active=true "
                    + "AND deal.dynamicLifeCycle.workflowInstance.currentStatus.label != 'Dead'")
    public List<Deal> findDealByFundIdAndCompanyShortName(Long fundId, String shortName);

    @Query("select count(deal) from Deal as deal inner join deal.company as company inner join deal.firstInvestment.investmentEntity as fund where fund.id = ?1 AND company.name = ?2")
    public Long countDealByFundIdAndCompanyName(Long fundId, String name);

    @Query(
            "select count(deal) from Deal as deal inner join deal.company as company inner join deal.firstInvestment.investmentEntity as fund where fund.id = ?1 AND company.shortName = ?2 AND company.active=true "
                    + "AND deal.dynamicLifeCycle.workflowInstance.currentStatus.label != 'Dead'")
    public Long countDealByFundIdAndCompanyShortName(Long fundId, String shortName);

    @Query(
            "select count(deal) from Deal as deal inner join deal.company as company inner join deal.firstInvestment.investmentEntity as fund where fund.id = ?1 AND company.uniqueIdentifier = ?2 AND company.active=true "
                    + "AND deal.dynamicLifeCycle.workflowInstance.currentStatus.label != 'Dead'")
    Long countDealByFundIdAndCompanyUniqueIdentifier(Long fundId, String uniqueIdentifier);

    @Query(
            "select count(deal) from Deal as deal inner join deal.company as company inner join deal.secondInvestment.investmentEntity as fund where fund.id = ?1 AND company.shortName = ?2 AND company.active=true "
                    + "AND deal.dynamicLifeCycle.workflowInstance.currentStatus.label != 'Dead'")
    public Long countDealByScdFundIdAndCompanyShortName(Long fundId, String shortName);

    @Query(
            "select count(deal) from Deal as deal inner join deal.company as company inner join deal.secondInvestment.investmentEntity as fund where fund.id = ?1 AND company.uniqueIdentifier = ?2 AND company.active=true "
                    + "AND deal.dynamicLifeCycle.workflowInstance.currentStatus.label != 'Dead'")
    public Long countDealByScdFundIdAndCompanyUniqueIdentifier(Long fundId, String uniqueIdentifier);

    @Query(
            "select deal from Deal as deal where (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList)) AND"
                    + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND deal.firstInvestment.investmentEntity.id = :fundId"
                    + " AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user))) ORDER BY creationDate DESC")
    public List<Deal> findPortfolioByFundId(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("fundId") Long fundId, @Param("user") AIUser user);

    @Query(
            "select deal from Deal as deal where (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList)) AND"
                    + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND deal.firstInvestment.investmentEntity.id = :fundId AND (deal.id in "
                    + "(select pub.id from Deal as pub where pub.confidential = false) OR deal.id IN "
                    + "(select pr.id from Deal as pr where (pr.confidential = true))) ORDER BY deal.company.name ASC,creationDate DESC")
    public List<Deal> findPublicPortfolioByFundId(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("fundId") Long fundId,
            Pageable pageable);

    @Query(
            "select distinct deal from Deal as deal where (deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList)) AND"
                    + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND deal.firstInvestment.investmentEntity.id = :fundId")
    public List<Deal> findPortfolioByFundId(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("fundId") Long fundId);

    @Query(
            "select  deal.id from Deal as deal where ((deal.firstInvestment.investmentEntity.id = ?1) OR (deal.coInvestedFund.id = ?1))")
    public List<Long> findByFundId(Long fundId);

    @Query(
            "select  deal.id from Deal as deal where (deal.firstInvestment.investmentEntity.id = ?1)")
    public List<Long> findByFundInChargeId(Long fundId);

    @Query("select distinct deal from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList))"
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public Page<Deal> findPortfolioByInvestor(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("investorId") Long investorId, Pageable pageable);

    @Query("select distinct count(deal) from Deal as deal where (deal.disabled = false) AND"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList))"
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public Long countPortfolioByInvestor(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("investorId") Long investorId);

    @NativeQuery(
            "select (CASE WHEN ((select count(id) from dynamic_life_cycle, workflow_instance where dynamic_life_cycle.WORKFLOW_INSTANCE_ID = workflow_instance.id and  workflow_instance.STATUS_ID IN (select id from status where label= 'Identified')) > 0) "
                    + "THEN '1' else '0' END) AND ((CASE WHEN ((select count(id) from alert where deal_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from checklist_data, workflow_instance, dynamic_life_cycle where dynamic_life_cycle.DEAL_ID = ?1 and workflow_instance.id = dynamic_life_cycle.WORKFLOW_INSTANCE_ID and checklist_data.WORKFLOW_INSTANCE_ID = workflow_instance.id) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from deal where currentFollowOnDeal_id = ?1 OR parentDeal_id = ?1) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(documents_id) from deal__documents where deal_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from exit_outlook where deal_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from receivable where deal_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END) OR (CASE WHEN ((select count(id) from dynamic_status_modification_request where deal_id = ?1 ) > 0) "
                    + "THEN '1' else '0' END))")
    public String dealExistence(Long id);

    @Query("select deal from Deal deal where deal.company.id in (select c.id from Company c where c.dynamicCompanyStatus = com.africinvest.erp.enumerations.CompanyDynamicStatusEnum.PIPELINE) order by deal.creationDate desc")
    public List<Deal> findDealLastPipelineChanges(Pageable page);

    @Query("select distinct deal from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioList)) "
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public List<Deal> findAllPortfoliosByInvestor(
            @Param("portfolioList") List<Status> portfolioStatusList,
            @Param("investorId") Long investorId);

    @Query("select count(distinct deal)  from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioList)) "
            + "AND deal.firstInvestment.investmentEntity.id= :fundId")
    Long countPortfolioByFund(
            @Param("portfolioList") List<Status> portfolioStatusList,
            @Param("fundId") Long fundId);

    @Query("select distinct deal from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList))"
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public List<Deal> findPortfolioByInvestor(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("investorId") Long investorId);

    @Query("select distinct deal from Deal as deal where  company.shortName LIKE %:word% AND"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioList)) AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC ")
    public List<Deal> findByWordSearchByInvestor(
            @Param("portfolioList") List<Status> portfolioStatusList,
            @Param("investorId") Long investorId, @Param("word") String word);

    @Query("select distinct deal from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND (deal.firstInvestment.investmentEntity.id = :fundId) AND"
            + "(deal.company.shortName like :searchTerm) AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList))"
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public List<Deal> findPortfolioByInvestorAndFund(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("investorId") Long investorId, @Param("fundId") Long fundId,
            @Param("searchTerm") String searchTerm);

    @Query("select distinct count(deal) from Deal as deal where"
            + "(deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ) AND deal.firstInvestment.investmentEntity.id = :fundId AND"
            + "(deal.dynamicLifeCycle.workflowInstance.currentStatus in (:portfolioAndExitedList))"
            + "AND deal.firstInvestment.investmentEntity.id in (select fund.id from Fund as fund inner join fund.shareholders as shareholders where shareholders.investor.id= :investorId) ORDER BY creationDate DESC")
    public Long countPortfolioByInvestorAndFund(
            @Param("portfolioAndExitedList") List<Status> portfolioAndExitedStatusList,
            @Param("investorId") Long investorId, @Param("fundId") Long fundId);

    @Query("select deal  from Deal as deal where (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV )")
    public List<Deal> findAllDeals();

    @Query("select deal  from Deal as deal where (deal.disabled = false) AND (deal.company is not null )")
    public List<Deal> findDeals();

    public List<Deal> findAll();


    @Query(
            "select deal  from Deal as deal where (deal.dynamicLifeCycle.workflowDefinition.id = :workflowDefinitionId) AND (deal.dynamicLifeCycle.workflowInstance.currentStatus.label = :status) AND"
                    + "(deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV )"
                    + " AND (deal.id in (select pub.id from Deal as pub left join pub.dynamicDealTeam.teamMembers as teamMemberInstance where (pub.confidential is false) or (pub.confidential is true and teamMemberInstance.concreteUser = :user)))")
    public Page<Deal> findDealsByStatusAndWorkflowDefinition(Pageable pageRequest,
                                                             @Param("status") String statusLabel,
                                                             @Param("workflowDefinitionId") Long workflowDefinitionId, @Param("user") AIUser user);

    boolean existsDealByDynamicLifeCycle_WorkflowDefinitionAndDynamicLifeCycle_WorkflowInstance_CurrentStatusIn(
            WorkflowDefinition workflowDefinition, List<Status> status);

    @Modifying
    @NativeQuery("""
            update workflow_instance inner join dynamic_life_cycle DLC on workflow_instance.id = DLC.WORKFLOW_INSTANCE_ID
            set STATUS_ID = ?2 where STATUS_ID = ?1 and WORKFLOW_DEFINITION_ID = ?3""")
    public void updateCurrentStatus(Long retrievedStatusId, Long newStatusId,
                                    Long workflowDefinitionId);

    /**
     * affinity updates
     **/

    @Modifying
    @Query("update Deal d set d.kpis=?2 where d.id= ?1")
    void updateKpis(Long id, String value);

    @Modifying
    @Query("update Deal d set d.operationType=?2 where d.id= ?1")
    void updateOperationType(Long id, Parameter value);

    @Modifying
    @Query("update Deal d set d.sourceName=?2 where d.id= ?1")
    void updateSourceName(Long id, String value);

    @Modifying
    @NativeQuery("update investment_entity invEntity inner join  deal on deal.firstInvestment_id=invEntity.id  set initialTicket=?2 where deal.id=?1")
    void updateTotalTransaction(Long id, Double value);

    @Modifying
    @NativeQuery("update investment_entity invEntity inner join  deal on deal.firstInvestment_id=invEntity.id  set investmentSize=?2 where deal.id=?1")
    void updateInvestmentSize(Long id, Double value);

    @Modifying
    @Query("update Deal d set d.sales=?2 where d.id= ?1")
    void updateSales(Long id, Double value);

    @Modifying
    @NativeQuery("insert into DEALS_INTERESTEDLPS (DEAL_ID,INTERESTEDLPS_ID) values (:dealId, :investorId)")
    void updateInterestedLps(@Param("dealId") Long id, @Param("investorId") Investor invId);

    @Modifying
    @NativeQuery("delete from DEALS_INTERESTEDLPS where DEAL_ID=?1 and INTERESTEDLPS_ID=?2")
    void deleteInterestedLps(Long id, Investor invId);

    @NativeQuery("select count(*) from DEALS_INTERESTEDLPS as dealInv where DEAL_ID=?1 AND INTERESTEDLPS_ID=?2")
    Long countDealsInterestedLps(Long id, Long invId);

    List<Deal> findByCompanyId(Long companyId);


    @Query("SELECT deal.firstInvestment.investmentEntity FROM Deal as deal where deal.company.id = ?1 ")
    List<Fund> findAllDealFirstInvestmentByCompanyId(Long comppanyId);

    @Query("SELECT deal.firstInvestment.investmentEntity.id FROM Deal as deal where deal.company.id = ?1 ")
    List<Long> findAllDealFirstInvestmentIdsByCompanyId(Long companyId);

    @Query(value = "select count (deal) from Deal as deal where (deal.dynamicLifeCycle.workflowInstance.currentStatus.label = ?2) and (deal in (?1))")
    Long countDealsByStatusLabel(List<Deal> deals, String status);

    @Query("select deal from Deal as deal where deal.firstInvestment.investmentEntity.id = :fundId AND (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV )")
    List<Deal> findDealByInvestmentEntityId(@Param("fundId") Long fundId);

    @Query("select deal from Deal as deal where deal.secondInvestment.investmentEntity.id = :fundId AND (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV )")
    List<Deal> findDealBySecondInvestmentEntityId(@Param("fundId") Long fundId);

    @Query("select deal from Deal as deal inner join deal.company as company "
            + "where company.id = ?1 AND (deal.disabled = false) AND (deal.investmentTypeParameter.investmentType!= com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV )")
    List<Deal> findDealByCompanyId(Long companyId);


    @Query("select count(deal) from Deal as deal inner join deal.company as company where company.id = ?1 and deal.investmentTypeParameter.investmentType != com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV ")
    public Long countDealByCompanyId(Long companyId);

    @Query("SELECT d from Deal d JOIN d.dealSources ds WHERE ds.source.id = ?1")
    Set<Deal> findDealsByDealSourceId(Long sourceId);


    @EntityGraph(attributePaths = {"firstInvestment.investmentEntity.currency", "secondInvestment.investmentEntity.currency",
            "heldHistories"})
    @Query("SELECT d from Deal d WHERE d.dynamicLifeCycle.workflowInstance.currentStatus.relatedConcreteStatus = ?1")
    List<Deal> findAllInPortfolioEager(DealStatusEnum status);

    @Query("SELECT DISTINCT d FROM Deal d LEFT JOIN d.investmentTypeParameter itp"
            + " WHERE d.dynamicLifeCycle.workflowInstance.currentStatus.label IN (:statusLabels)"
            + " AND d.disabled = false"
            + " AND (itp IS NULL OR itp.investmentType != com.africinvest.erp.enumerations.DealTypeEnum.FOLLOWONINV)"
            + " AND d.firstInvestment.investmentEntity IS NOT NULL")
    List<Deal> findAllInPortfolioEagerByStatuses(@Param("statusLabels") List<String> statusLabels);


    @NativeQuery("select d.* from deal d where d.dynamicDealTeam_id = ?1")
    List<Deal> findByDynamicDealTeam_id(Long dynamicDealTeamId);

    @Query(value =
            "select d.id as id ,d.company.id as companyId,d.firstInvestment.investmentEntity.id as fundId , dealCurrency.name as currency "
                    + ", fundCurr.name as fundCurrency "
                    + "from Deal d left join d.currency dealCurrency left join d.firstInvestment.investmentEntity.currency fundCurr "
                    + "where d.id in ?1")
    List<DealProjection> findDealProjections(List<Long> dealIds);

    @Modifying
    @Query("UPDATE Deal cls SET cls.auditField = CASE WHEN cls.auditField IS NULL THEN true WHEN cls.auditField = true THEN false ELSE true END WHERE cls.id = ?1")
    void toggleAuditField(Long id);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "WHERE EXISTS (" +
            "  SELECT 1 FROM FollowUp fu " +
            "  JOIN fu.documents doc " +
            "  JOIN fu.relatedTo aes " +
            "  WHERE doc.id = :documentId AND aes.id = d.company.id" +
            ")")
    List<Deal> findDealsByFollowUpsDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT  d FROM Post p " +
            "JOIN p.document doc " +
            "JOIN p.deal d " +
            "WHERE doc.id = :documentId")
    List<Deal> findFundsByPostDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT  d FROM Fees f " +
            "JOIN f.documents doc " +
            "JOIN f.deal d " +
            "WHERE doc.id = :documentId")
    List<Deal> findFundsByFeesDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT  d FROM MetricTemplateInstance mti " +
            "JOIN mti.document doc " +
            "JOIN mti.company c " +
            "JOIN c.deals d " +
            "WHERE doc.id = :documentId")
    List<Deal> findFundsByMetricsDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT d FROM Deal d WHERE d.submittedForm.id = :submittedFormId")
    List<Deal> findBySubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Query("SELECT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.meetings m " +
            "JOIN m.attachments a " +
            "WHERE a.id = :documentId")
    List<Deal> findDealsByMeetingDocumentId(@Param("documentId") Long documentId);


    @Query("SELECT DISTINCT d FROM Deal d " +
            "WHERE EXISTS (" +
            "  SELECT 1 FROM Activity ac " +
            "  JOIN ac.documents doc " +
            "  JOIN ac.relatedTo aes " +
            "  WHERE doc.id = :documentId AND aes.id = d.company.id" +
            ")")
    List<Deal> findDealsByActivityDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.ficheESG f " +
            "WHERE f.submittedForm.id = :submittedFormId")
    List<Deal> findDealsByFicheEsgSubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.shareholdings sh " +
            "JOIN sh.documents doc " +
            "WHERE doc.id = :documentId")
    List<Deal> findDealsByShareholdingDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.affiliateDocuments doc " +
            "WHERE doc.id = :documentId")
    List<Deal> findDealsByAffiliateDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.capitalization cap " +
            "JOIN cap.documents doc " +
            "WHERE doc.id = :documentId")
    List<Deal> findDealsByCapitalizationDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.shareholdings sh " +
            "WHERE sh.submittedForm.id = :submittedFormId")
    List<Deal> findDealsByShareholdingSubmittedFormId(@Param("submittedFormId") Long submittedFormId);


    @Query("SELECT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.shareholdingDocuments sc " +
            "WHERE sc.id = :documentId")
    List<Deal> findDealsByShareholdingDocumentHistoryDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN FundCashflow fc ON fc.company = c " +
            "JOIN fc.workings doc " +
            "LEFT JOIN d.firstInvestment fi " +
            "LEFT JOIN d.secondInvestment si " +
            "LEFT JOIN fi.investmentEntity fiFund " +
            "LEFT JOIN si.investmentEntity siFund " +
            "WHERE doc.id = :documentId " +
            "AND (fiFund = fc.fund OR siFund = fc.fund)")
    List<Deal> findDealsByValuationDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.company c " +
            "JOIN c.esgDocuments doc " +
            "WHERE doc.id = :documentId")
    List<Deal> findDealsByEsgDocumentId(@Param("documentId") Long documentId);

    @Query("SELECT DISTINCT d FROM Deal d " +
            "JOIN d.stakeholders s " +
            "JOIN s.submittedForm sf " +
            "WHERE sf.id = :submittedFormId")
    List<Deal> findDealsByEsgStakeholderSubmittedFormId(@Param("submittedFormId") Long submittedFormId);

    @Query("""
            SELECT DISTINCT d FROM Deal d
            LEFT JOIN d.firstInvestment fi
            LEFT JOIN d.secondInvestment si
            LEFT JOIN fi.investmentEntity fie
            LEFT JOIN si.investmentEntity sie
            WHERE EXISTS (
                SELECT 1 FROM FundCashflow fc
                INNER JOIN fc.workings w
                INNER JOIN fc.company c
                INNER JOIN fc.fund f
                WHERE w.id = :documentId
                AND c = d.company
                AND (fie = f OR sie = f)
            )
            """)
    List<Deal> findDealsByCashflowDocumentId(@Param("documentId") Long documentId);

    @Query("""
            SELECT DISTINCT d FROM Deal d
            LEFT JOIN d.firstInvestment fi
            LEFT JOIN d.secondInvestment si
            LEFT JOIN fi.investmentEntity fie
            LEFT JOIN si.investmentEntity sie
            WHERE EXISTS (
                SELECT 1 FROM FundCashflow fc
                INNER JOIN fc.cashflowFieldValues cfv
                INNER JOIN fc.company c
                INNER JOIN fc.fund f
                WHERE cfv.id = :cashflowFieldValueId
                AND c = d.company
                AND (fie = f OR sie = f)
            )
            """)
    List<Deal> findDealsByCashflowFieldValueId(@Param("cashflowFieldValueId") Long cashflowFieldValueId);


    @Modifying
    @NativeQuery("""
            delete from deal__deal_sources
            where deal_id = :dealId
        """)
    void deleteDealSourcesAssociation(@Param("dealId") Long dealId);


}
