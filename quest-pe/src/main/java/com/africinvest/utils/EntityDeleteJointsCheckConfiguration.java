package com.africinvest.utils;

import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.document.Document;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.Fund;
import com.africinvest.erp.domain.fund.FundShareholding;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.workflow.CustomWorkflow;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Root;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

@Service
public class EntityDeleteJointsCheckConfiguration {

    static final String FUND_PATH = "com.africinvest.erp.domain.fund.Fund";
    static final String SHAREHOLDING_EVENT_PATH = "com.africinvest.erp.domain.shareholding.ShareholdingEvent";
    static final String DEAL_PATH = "com.africinvest.erp.domain.deal.Deal";
    static final String FUND_CONTACTS_PATH = "com.africinvest.erp.domain.fund.FundContacts";
    static final String COINVESTOR_PATH = "com.africinvest.erp.domain.company.CoInvestor";
    static final String CONTACT_PATH = "com.africinvest.erp.domain.crm.Contact";
    static final String INVESTOR_VEHICULE_PATH = "com.africinvest.erp.domain.investor.InvestorVehicle";
    /**
     * common dependencies
     **/
    static final EntityJointConfiguration committeMembershipConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.committee.CommitteMembership",
            "Committee Membership",
            Arrays.asList(
                    "select * from committe_membership where name_id = :entityID OR representing_id = :entityID"),
            "linked to a committee membership related to the company ", null);
    static final EntityJointConfiguration affiliateConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.company.Affiliate",
            "Affiliate",
            Arrays.asList("select * from affiliate where name_id = :entityID"),
            "linked to an affiliate related to the company ", null);
    static final EntityJointConfiguration benificialOwnerConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.investor.BenificialOwner",
            "Benificial Owner",
            Arrays.asList("select * from benificial_owner where name_id = :entityID"),
            "a beneficial Owner related to the investor ", "(investor)");
    static final EntityJointConfiguration shareholdingConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.shareholding.Shareholding",
            "Shareholding",
            Arrays.asList("select * from shareholding where shareholder_id = :entityID"),
            "a shareholder", null);
    static final EntityJointConfiguration shareholderConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.shareholding.Shareholder",
            "Shareholder",
            Arrays.asList("select * from shareholder where shareholderDetails_id = :entityID"),
            "linked to a Shareholder related to the company ", null);
    static final EntityJointConfiguration dealSourceConfig = new EntityJointConfiguration(DEAL_PATH, "Deal Source",
            List.of(
                    "select deal.* from deal, deal__deal_sources as ds, deal_source as dealSource " +
                            " where deal.id = ds.deal_id and ds.dealSources_id =  dealSource.id and dealSource.source_id = :entityID"),
            "related to Deal Source ", null);
    static final EntityJointConfiguration instrumentOptionConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.financialInstrument.InstrumentInfo", "Instrument",
            List.of(
                    "select actionInstrument.*, 0 AS clazz_ from instrument_option as instrumentOption, action_instrument as actionInstrument " +
                            " where instrumentOption.optionCounterParty_id = :entityID and instrumentOption.instrumentInfo_id = actionInstrument.id"),
            "related to Instrument ", null);
    static final EntityJointConfiguration stakeholderConfig = new EntityJointConfiguration(
            "com.africinvest.erp.domain.deal.Stakeholder",
            "Stakeholder",
            Arrays.asList("select * from stakeholder where stakeholderInfo_id = :entityID"),
            "a Stakeholder", null);
    static final EntityJointConfiguration contactEmployeeConfig = new EntityJointConfiguration(
            CONTACT_PATH, "Contact",
            Arrays.asList(
                    "select c.* from contact c where c.employerShortcut_id = :entityID OR c.employee_id = :entityID"),
            "Contact's employer related to the contact(s) ", "Contact's employer");
    @PersistenceContext
    private EntityManager entityManager;

    public EntityDeleteJointsCheckConfiguration() {
    }

    public HashMap<Class<?>, List<EntityJointConfiguration>> getJointsConfigurationByClass() {
        HashMap<Class<?>, List<EntityJointConfiguration>> entityJointConfigurationMap = new HashMap<>();

        entityJointConfigurationMap.put(Contact.class, getContactDependencies());
        entityJointConfigurationMap.put(Fund.class, getFundDependencies());
        entityJointConfigurationMap.put(Investor.class, getInvestorDependencies());
        entityJointConfigurationMap.put(SPV.class, getSpvDependencies());
        entityJointConfigurationMap.put(Loan.class, getLoanDependencies());
        entityJointConfigurationMap.put(Receivable.class, getReceivableDependencies());
        entityJointConfigurationMap.put(AIUser.class, getUserDependencies());
        entityJointConfigurationMap.put(Company.class, getCompanyDependencies());
        entityJointConfigurationMap.put(Deal.class, getDealDependencies());
        entityJointConfigurationMap.put(Document.class, getDocumentDependencies());
        entityJointConfigurationMap.put(InvestorVehicle.class, getInvestorVehicleDependencies());
        entityJointConfigurationMap.put(FundShareholding.class, getFundShareholdingDependencies());
        entityJointConfigurationMap.put(ComplianceRule.class, getComplianceRuleDependencies());
        entityJointConfigurationMap.put(InstrumentInfo.class, getInstrumentInfoDependencies());
        entityJointConfigurationMap.put(CustomWorkflow.class, getCustomWorkflowDependencies());
        return entityJointConfigurationMap;
        // return java.util.Map.of(Investor.class, getInvestorDependencies());
    }

    public List<EntityJointConfiguration> getCustomWorkflowDependencies() {
        List<EntityJointConfiguration> customWorkflowDependencies = new ArrayList<>();
        customWorkflowDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.ProcessDefinition", "Process",
                List.of(
                        "select * from process_definition where workflow_id = :entityID and active = true;"),
                "related to Process", null));
        customWorkflowDependencies.add(new EntityJointConfiguration(
                DEAL_PATH, "Deal",
                List.of(
                        "select d.* from deal d, dynamic_life_cycle dy, workflow_definition w " +
                                "where d.id = dy.DEAL_ID and dy.WORKFLOW_DEFINITION_ID = w.id " +
                                "and w.CUSTOM_WORKFLOW_ID = :entityID"),
                "related to Deal", null));

        customWorkflowDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.CustomWorkflow", "Follow On Workflow",
                List.of(
                        "select * from custom_workflow where id in ( select CUSTOM_WORKFLOW_ID from workflow_definition where followOnCustomWorkflow_id = :entityID);"),
                "Followed by other workflow ", null));
        return customWorkflowDependencies;
    }

    public List<EntityJointConfiguration> getContactDependencies() {
        List<EntityJointConfiguration> contactDependencies = new ArrayList<>();
        contactDependencies.add(committeMembershipConfig);
        // update
        contactDependencies.add(new EntityJointConfiguration(FUND_CONTACTS_PATH,
                "Fund Contacts",
                Arrays.asList(
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID  from FUNDCONTACTS_ACMEMBER where ACMEMBER_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_ADMINISTRATION where ADMINISTRATION_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_CAPITALCALLS where CAPITALCALLS_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_FUNDRAISING where FUNDRAISING_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_LEGAL where LEGAL_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_MONITORING where MONITORING_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_PROXYACMEMBER where PROXYACMEMBER_ID = :entityID)",
                        "select * from fund_contacts where id in (select FUNDCONTACTS_ID from FUNDCONTACTS_SIGNATORY where SIGNATORY_ID = :entityID)"),
                "linked to a Fund Contact related to the fund ", null));
        contactDependencies.add(new EntityJointConfiguration(FUND_PATH, "Fund",
                Arrays.asList(
                        "select * from fund where id in (select FUND_ID from FUND_ACCOMPOSITION where ACCOMPOSITION_ID = :entityID)",
                        "select * from fund where id in (select FUND_ID from FUND_ICCOMPOSITION where ICCOMPOSITION_ID = :entityID)"),
                "associated to a Fund's AcComposition, IcComposition related to the fund ",
                "AcComposition or IcComposition"));
        contactDependencies.add(new EntityJointConfiguration(FUND_PATH, "Fund",
                Arrays.asList(
                        "select * from fund where id in (select FUND_ID from FUND_KEYPERSON where KEYPERSON_ID = :entityID)",
                        "select * from fund where id in (select FUND_ID from FUND_LEGALREPRESENTATIVE where LEGALREPRESENTATIVE_ID = :entityID)"),
                "KeyPerson or Legal Representative related to the fund ",
                "KeyPerson or Legal Representative"));
        contactDependencies.add(affiliateConfig);

        contactDependencies.add(benificialOwnerConfig);
        contactDependencies.add(new EntityJointConfiguration(COINVESTOR_PATH,
                "Co-Investor",
                Arrays.asList("select * from co_investor where name_id = :entityID"),
                "linked to a coInvestor related to the company ", null));
        contactDependencies.add(shareholdingConfig);
        contactDependencies.add(
                new EntityJointConfiguration(
                        "com.africinvest.erp.domain.deal.SPV",
                        "SPV",
                        Arrays.asList(
                                "select * from spv where id in " +
                                        "(select SPV_ID from SPV_DIRECTORS where DIRECTOR_ID = :entityID)",
                                "select * from spv where id in " +
                                        "(select SPV_ID from SPV_AUTHORIZED_SIGNATORIES where AUTHORIZED_SIGNATORIES_ID = :entityID)",
                                "select * from spv where id in " +
                                        "(select SPV_ID from SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS where NAME_SIGNATORIES_ID = :entityID)",
                                "select * from spv where id in " +
                                        "(select spv_id from shareholding_spv where shareholder_id = :entityID)"
                        ),
                        "linked to a SPV as Director, Authorized Signatory, Bank Account Signatory or Shareholder ",
                        "Director, Authorized Signatory, Bank Account Signatory or Shareholder"
                )
        );
        contactDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fees.Fees", "Fees",
                        Arrays.asList(
                                "select * from fees where advisor_id =:entityID or provider_id = :entityID"),
                        "a fee's advisor or provider related to the deal ", "Advisor or Provider"));
        contactDependencies.add(
                new EntityJointConfiguration(
                        "com.africinvest.erp.domain.accessRights.SharingRule", "Sharing Rule",
                        Arrays.asList(
                                "select * from sharing_rule where id in " +
                                        "(select sharing_rule_id from sharing_rule__entity_set where entitySet_id = :entityID)"
                        ),
                        "linked to a Sharing Rule ",
                        null
                )
        );
        contactDependencies.add(shareholderConfig);
        contactDependencies.add(stakeholderConfig);
        contactDependencies.add(dealSourceConfig);
        contactDependencies.add(instrumentOptionConfig);
        return contactDependencies;
    }

    public List<EntityJointConfiguration> getFundShareholdingDependencies() {
        List<EntityJointConfiguration> fundShareholdingDependencies = new ArrayList<>();
        fundShareholdingDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.notice.Notice",
                "Notice",
                Arrays.asList("SELECT DISTINCT n.* FROM notice n " +
                        "JOIN drawdown d ON n.id = d.notice_id " +
                        "JOIN drawdown_distribution_stats stats ON d.id = stats.drawdown_id " +
                        "WHERE stats.investor_id = :entityID"),
                "linked to a notice: ", null));
        fundShareholdingDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.loan.Loan",
                        "Loan",
                        Arrays.asList("SELECT distinct l.* " +
                                "FROM loan l " +
                                "JOIN fund_shareholding s ON l.lender_id = s.investor_id " +
                                "WHERE s.investor_id = :entityID and l.beneficiary_id = s.fund_id"),
                        "linked to a loan ", null));

        // Receivable
        fundShareholdingDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                "Receivable",
                Arrays.asList("SELECT distinct r.* " +
                        "FROM receivable r " +
                        "JOIN fund_shareholding s ON r.payer_id = s.investor_id " +
                        "WHERE s.investor_id = :entityID and r.beneficiary_id = s.fund_id and payable = false"), "linked to a receivable ", null));

        // Payable
        fundShareholdingDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                "Receivable",
                Arrays.asList("SELECT distinct r.* " +
                        "FROM receivable r " +
                        "JOIN fund_shareholding s ON r.beneficiary_id = s.investor_id " +
                        "WHERE s.investor_id = :entityID and r.payer_id = s.fund_id and payable = true"), "linked to a payable ", null));

        return fundShareholdingDependencies;
    }

    public List<EntityJointConfiguration> getFundDependencies() {
        List<EntityJointConfiguration> fundDependencies = new ArrayList<>();
        fundDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundCashflow",
                        "Fund Cashflow",
                        Arrays.asList("select * from fund_cashflow where fund_id = :entityID"),
                        "linked to a cashflow's fund related to the deal ", null));
        fundDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundRaising",
                "Fund Raising",
                Arrays.asList("select * from fund_raising where fundName_id = :entityID"),
                "linked to a fundRaising: ", null));
        fundDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.loan.Loan", "Loan",
                        Arrays.asList("select * from loan where fund_id = :entityID or beneficiary_id = :entityID or lender_id = :entityID"), "a loan's fund: ",
                        null));

        fundDependencies.add(new EntityJointConfiguration(DEAL_PATH, "Deal",
                Arrays.asList(
                        "select * from deal where firstInvestment_id in (select inv1.id from investment_entity as inv1 where inv1.investmentEntity_id = :entityID) OR id in ( select deal_id from deal__co_investments where coInvestments_id in (select id from investment_entity where investmentEntity_id = :entityID))"),
                "a deal's investment entity related to the deal ", null));
        fundDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                        "Receivable",
                        Arrays.asList("select * from receivable where ((beneficiary_id = :entityID or payer_id = :entityID or fund_id = :entityID) and payable = false)"),
                        "a receivable's fund related to  ", null));
        fundDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                        "Payable",
                        Arrays.asList("select * from receivable where ((beneficiary_id = :entityID or payer_id = :entityID or fund_id = :entityID) and payable = true)"),
                        "a payable's fund related to  ", null));
        fundDependencies.add(benificialOwnerConfig);
        fundDependencies.add(shareholdingConfig);
        fundDependencies.add(dealSourceConfig);
        return fundDependencies;
    }

    public List<EntityJointConfiguration> getInvestorDependencies() {
        List<EntityJointConfiguration> investorDependencies = new ArrayList<>();
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.CapitalCallAndDist",
                        "CapitalCall And Distribution",
                        Arrays.asList("select * from capital_call_and_dist where investor_id = :entityID"),
                        "a capital call & distribution's investor related to the fund ", null));
        investorDependencies.add(new EntityJointConfiguration(FUND_CONTACTS_PATH,
                "Fund Contacts",
                Arrays.asList("select * from fund_contacts where vehicle_id is null and  investor_id = :entityID"),
                "a fund contact's investor related to the fund ", null));
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundRaising",
                        "Fund Raising",
                        Arrays.asList("select * from fund_raising where investorVehicle_id is null  and investor_id = :entityID"),
                        "a fundRaising's investor related to the fund ", null));
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundShareholding",
                        "Fund Shareholding",
                        Arrays.asList("select * from fund_shareholding where investor_id = :entityID"),
                        "a fundShareholding's investor related to the fund ", null));
        investorDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.userManagement.InvestorPortalUser",
                "Investor Portal User",
                Arrays.asList(
                        "SELECT ipu.* FROM investor_portal_user ipu INNER JOIN IPUSER_INVESTORS iu ON ipu.id = iu.IPUSER_ID WHERE iu.INVESTOR_ID = :entityID"),
                "a user's investor related to the user ",
                "investor portal"));
        investorDependencies.add(affiliateConfig);
        investorDependencies.add(new EntityJointConfiguration(COINVESTOR_PATH,
                "Co-Investor",
                Arrays.asList(
                        "select * from co_investor where name_id = :entityID"),
                "linked to a coInvestor related to the company ", null));

        investorDependencies.add(
                new EntityJointConfiguration(INVESTOR_VEHICULE_PATH,
                        "Investor Vehicle",
                        Arrays.asList("select * from investor_vehicle where parentInvestor_id = :entityID"),
                        "a Investor Vehicle's parent investor related to the investor ", null));

        investorDependencies.add(committeMembershipConfig);
        investorDependencies.add(contactEmployeeConfig);
        investorDependencies.add(shareholdingConfig);
        investorDependencies.add(stakeholderConfig);
        investorDependencies.add(dealSourceConfig);
        investorDependencies.add(instrumentOptionConfig);
        return investorDependencies;
    }

    public List<EntityJointConfiguration> getInvestorVehicleDependencies() {
        List<EntityJointConfiguration> investorDependencies = new ArrayList<>();
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.CapitalCallAndDist",
                        "CapitalCall And Distribution",
                        Arrays.asList("select * from capital_call_and_dist where investor_id = :entityID"),
                        "a capital call & distribution's vehicle related to the fund ", null));
        investorDependencies.add(new EntityJointConfiguration(FUND_CONTACTS_PATH,
                "Fund Contacts",
                Arrays.asList("select * from fund_contacts where vehicle_id = :entityID"),
                "a fund contact's investor vehicle related to the fund ", null));
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundRaising",
                        "Fund Raising",
                        Arrays.asList("select * from fund_raising where investorVehicle_id = :entityID"),
                        "a fundRaising's  investor vehicle related to the fund ", null));
        investorDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundShareholding",
                        "Fund Shareholding",
                        Arrays.asList("select * from fund_shareholding where investor_id = :entityID"),
                        "a fundShareholding's investor vehicle related to the fund ", null));
        investorDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.userManagement.InvestorPortalUser",
                "Investor Portal User",
                Arrays.asList(
                        "SELECT ipu.* FROM investor_portal_user ipu INNER JOIN IPUSER_INVESTORS iu ON ipu.id = iu.IPUSER_ID WHERE iu.INVESTOR_ID = :entityID"),
                "a user's investor vehicle related to the user ",
                "investor portal"));
        investorDependencies.add(affiliateConfig);
        investorDependencies.add(committeMembershipConfig);
        investorDependencies.add(contactEmployeeConfig);
        investorDependencies.add(shareholdingConfig);
        investorDependencies.add(stakeholderConfig);
        investorDependencies.add(dealSourceConfig);
        investorDependencies.add(instrumentOptionConfig);
        return investorDependencies;
    }

    public List<EntityJointConfiguration> getSpvDependencies() {
        List<EntityJointConfiguration> spvDependencies = new ArrayList<>();
        spvDependencies.add(new EntityJointConfiguration(DEAL_PATH, "Deal",
                Arrays.asList("select * from deal where spv_id = :entityID"), "linked to the Deal ",
                null));
        spvDependencies.add(shareholdingConfig);
        spvDependencies.add(shareholderConfig);
        spvDependencies.add(new EntityJointConfiguration(
                SHAREHOLDING_EVENT_PATH, "Capitalization Table",
                Arrays.asList(
                        "select * from shareholding_event event where event.header_id in (select id from shareholding_event_header where transferTo_id = :entityID  OR transferFrom_id = :entityID"
                                +
                                " OR id in( select header_id from  shareholding_simple_parameter where shareholderDetails_id= :entityID)"
                                +
                                " OR id in( select header_id from  shareholding_capital_increase_parameter where shareholderDetails_id= :entityID))"),
                "a Shareholding Event related to ", null));
        return spvDependencies;
    }

    public List<EntityJointConfiguration> getLoanDependencies() {
        List<EntityJointConfiguration> loanDependencies = new ArrayList<>();
        loanDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundCashflow",
                        "Fund Cashflow",
                        Arrays.asList("select * from fund_cashflow where loan_id = :entityID"),
                        "linked to cashflow's fund related to the deal ", null));
        loanDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.CapitalCallAndDist",
                        "CapitalCall And Distribution",
                        Arrays.asList(
                                "select * from capital_call_and_dist where (loan_id = :entityID or loanPortion_id in (select id from loan_portion where loan_portion.loan_id  = :entityID))"),
                        "linked to CapitalCall And Distribution's fund related to ", null));
        return loanDependencies;
    }

    public List<EntityJointConfiguration> getReceivableDependencies() {
        List<EntityJointConfiguration> receivableDependencies = new ArrayList<>();
        receivableDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.loan.LoanPortion",
                        "Loan Portion",
                        Arrays.asList("select * from loan_portion where receivable_id = :entityID"),
                        "linked to a loan portion related to the loan ", null));
        return receivableDependencies;
    }

    public List<EntityJointConfiguration> getUserDependencies() {
        List<EntityJointConfiguration> userDependencies = new ArrayList<>();
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.TeamMemberInstance",
                "Team Member",
                Arrays.asList(
                        "select * from team_member_instance where AI_USER_ID = :entityID and active=true and (DYNAMIC_DEAL_TEAM_ID is not null or DYNAMIC_FUND_TEAM_ID is not null)"),
                "", null));
        userDependencies.add(affiliateConfig);
        userDependencies.add(benificialOwnerConfig);
        addTaskRelatedDependencies(userDependencies);
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.parameter.EntityConfiguration",
                "Access right validation", Arrays.asList(
                "select * from entity_configuration where id in (select ACCESS_RIGHT_ID  from ACCESS_RIGHT_REFERRED_USERS where REFERRED_USER_ID = :entityID)"),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.parameter.EntityConfiguration", "Delete validation",
                Arrays.asList(
                        "select * from entity_configuration where id in (select DELETION_CONFIGURATION_ID  from ENTITY_CONFIGURATION_DELETION_REFERRED_USERS where REFERRED_USER_ID = :entityID)"),
                "", null));
        userDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.deal.SPV", "SPV",
                Arrays.asList(
                        "select * from spv where id in(select SPV_ID from SPV_DIRECTORS where DIRECTOR_ID =:entityID)",
                        "select * from spv where id in(select SPV_ID from SPV_AUTHORIZED_SIGNATORIES where AUTHORIZED_SIGNATORIES_ID = :entityID)",
                        "select * from spv where id in(select SPV_ID from SPV_NAMES_SIGNATORIES_ON_BANK_ACCOUNTS where NAME_SIGNATORIES_ID = :entityID)"),
                "linked to a SPV ", null));
        userDependencies.add(committeMembershipConfig);
        userDependencies.add(shareholderConfig);
        userDependencies.add(shareholdingConfig);
        addCommitteeRelatedDependencies(userDependencies);
        userDependencies.add(stakeholderConfig);
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.accessRights.SharingRule",
                        "Sharing Rule",
                        Arrays.asList(
                                "SELECT sr.* FROM sharing_rule sr INNER JOIN sharing_rule__user_set srUser ON sr.id = srUser.sharing_rule_id WHERE srUser.userSet_id = :entityID"),
                        "", null));
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.complianceRule.ComplianceRule",
                        "Compliance Rule",
                        Arrays.asList(
                                "SELECT * FROM compliance_rule where user_id = :entityID"),
                        "", null));
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.company.Alert",
                        "Alert",
                        Arrays.asList("SELECT alert.* FROM alert_assignee AS alertAssignee, alert, alert__assignees AS alert_AlertAssignee " +
                                "WHERE alert.id = alert_AlertAssignee.alert_id AND alert_AlertAssignee.assignees_id = alertAssignee.id AND alertAssignee.assignee_id = :entityID"
                        ),
                        "", null));
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.complianceAlert.ComplianceAlert",
                        "Compliance Alert",
                        Arrays.asList(
                                "SELECT  alertAssignee.id, complianceAlert.action, complianceAlert.active, complianceAlert.alertType, complianceAlert.description, complianceAlert.rule_id, complianceAlert.alertSeverity, complianceAlert.checkFrequency, complianceAlert.checkFrequencyUnit, complianceAlert.monitoringTargetingType,complianceAlert.name, complianceAlert.notificationEndTime, complianceAlert.notificationStartTime FROM alert_assignee as alertAssignee,compliance_alert as complianceAlert, compliance_alert__assignees as complianceAlert_AlertAssignee where "
                                        +
                                        "complianceAlert.id = complianceAlert_AlertAssignee.compliance_alert_id and complianceAlert_AlertAssignee.assignees_id = alertAssignee.id and alertAssignee.assignee_id = :entityID"),
                        "", null));
        userDependencies.add(dealSourceConfig);
        return userDependencies;
    }

    public void addUserOwnershipCriteriaDependencies(List<EntityJointConfiguration> jointsConfig, Long entityId) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        // Investor
        CriteriaQuery<Investor> investorCriteriaQuery = cb.createQuery(Investor.class);
        Root<Investor> investorRoot = investorCriteriaQuery.from(Investor.class);
        investorCriteriaQuery.select(investorRoot).where(cb.equal(investorRoot.join("investorOwners", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration investorConfig = new EntityJointConfiguration(
                "com.africinvest.erp.domain.investor.Investor", "Investor Owner", new ArrayList<>(List.of(investorCriteriaQuery))
        );
        jointsConfig.add(investorConfig);

        // Investor Vehicle
        CriteriaQuery<InvestorVehicle> investorVehicleCriteriaQuery = cb.createQuery(InvestorVehicle.class);
        Root<InvestorVehicle> investorVehicleRoot = investorVehicleCriteriaQuery.from(InvestorVehicle.class);
        investorVehicleCriteriaQuery.select(investorVehicleRoot)
                .where(cb.equal(investorVehicleRoot.join("owners", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration investorVehicleConfig = new EntityJointConfiguration(
                INVESTOR_VEHICULE_PATH, "Investor Vehicle Owner", new ArrayList<>(List.of(investorVehicleCriteriaQuery))
        );
        jointsConfig.add(investorVehicleConfig);

        // Deal
        CriteriaQuery<Deal> dealCriteriaQuery = cb.createQuery(Deal.class);
        Root<Deal> dealRoot = dealCriteriaQuery.from(Deal.class);
        dealCriteriaQuery.select(dealRoot).where(cb.equal(dealRoot.join("dealOwners", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration dealConfig = new EntityJointConfiguration(DEAL_PATH, "Deal Owner",
                new ArrayList<>(List.of(dealCriteriaQuery)));
        jointsConfig.add(dealConfig);

        // Company
        CriteriaQuery<Company> companyCriteriaQuery = cb.createQuery(Company.class);
        Root<Company> companyRoot = companyCriteriaQuery.from(Company.class);
        companyCriteriaQuery.select(companyRoot).where(cb.equal(companyRoot.join("companyOwners", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration companyConfig = new EntityJointConfiguration(
                "com.africinvest.erp.domain.company.Company", "Company Owner", new ArrayList<>(List.of(companyCriteriaQuery)));
        jointsConfig.add(companyConfig);

        // Contact
        CriteriaQuery<Contact> contactCriteriaQuery = cb.createQuery(Contact.class);
        Root<Contact> contactRoot = contactCriteriaQuery.from(Contact.class);
        contactCriteriaQuery.select(contactRoot).where(cb.equal(contactRoot.join("contactOwner", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration contactConfig = new EntityJointConfiguration(CONTACT_PATH, "Contact Owner",
                new ArrayList<>(List.of(contactCriteriaQuery)));
        jointsConfig.add(contactConfig);

        // Fund
        CriteriaQuery<Fund> fundCriteriaQuery = cb.createQuery(Fund.class);
        Root<Fund> fundRoot = fundCriteriaQuery.from(Fund.class);
        fundCriteriaQuery.select(fundRoot).where(cb.equal(fundRoot.join("fundOwners", JoinType.LEFT).get("id"), entityId));
        EntityJointConfiguration fundConfig = new EntityJointConfiguration(FUND_PATH, "Fund Owner",
                new ArrayList<>(List.of(fundCriteriaQuery)));
        jointsConfig.add(fundConfig);
    }

    private void addCommitteeRelatedDependencies(List<EntityJointConfiguration> userDependencies) {
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.committee.PresenceForm",
                        "Presence Form",
                        Arrays.asList(
                                "select * from presence_form where nonPermanentMember_id = :entityID "),
                        "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.committee.CommitteeParticipant",
                "Committee Participant",
                Arrays.asList(
                        "select * from committee_participant where user_id = :entityID AND committee_id IS NOT NULL"),
                "", null));
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.committee.ActionFollowUp",
                        "Action FollowUp",
                        Arrays.asList(
                                "select * from action_follow_up where id in (select ACTION_FOLLOW_UP_ID from ACTION_FOLLOW_UP_AIUSER where AIUSER_ID = :entityID) "),
                        "", null));

        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.committee.ConditionFollowUp",
                        "Condition FollowUp",
                        Arrays.asList(
                                "select * from cd_follow_up where id in (select CONDITION_FOLLOW_UP_ID from CONDITION_FOLLOW_UP_AIUSER where AIUSER_ID = :entityID) "),
                        "", null));
    }

    private void addTaskRelatedDependencies(List<EntityJointConfiguration> userDependencies) {
        userDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.task.ManualTask", "Task",
                        Arrays.asList(
                                "select * from manual_task where id in (select MANUALTASK_ID  from MANUALTASK_ASSIGNEES where ASSIGNEE_ID = :entityID) and status='NOT_ANSWERED'"),
                        "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.task.DeliverableTaskInstance", "Task", Arrays.asList(
                "select * from deliverable_task_instance where id in (select TASK_ID  from DeliverableTaskInstance_UserValidators where USER_ID = :entityID) and status='NOT_ANSWERED'"),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.task.DeliverableTaskDispatch", "Task", Arrays.asList(
                "select * from deliverable_task_dispatch where id in (select TASK_ID  from TaskDispatch_taskOwners where USER_ID = :entityID) and status='NOT_ANSWERED'"),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.DynamicMoreInformationRequest", "Task",
                Arrays.asList(
                        "select * from dynamic_more_information_request where concerned_id  = :entityID and answer is null "),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.DynamicMoreInformationRequest", "Task",
                Arrays.asList("SELECT moreInfoReq.* FROM dynamic_more_information_request AS moreInfoReq " +
                        "INNER JOIN dynamic_validation_request validationReq ON moreInfoReq.dynamicValidationRequest_id = validationReq.id " +
                        "WHERE moreInfoReq.createdBy_id = :entityID AND moreInfoReq.answer IS NULL " +
                        "AND moreInfoReq.currentMoreInformationRequest = true AND moreInfoReq.status = 'NOT_ANSWERED'"
                ),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.DynamicValidationRequest", "Task",
                Arrays.asList(
                        "select * from dynamic_validation_request where validator_id  = :entityID and status='NOT_ANSWERED' and hasMoreInformationRequest = false"),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.ValidationStepTask", "Task",
                Arrays.asList("SELECT v.* FROM validation_step_task v " +
                        "INNER JOIN process_instance_reached_step p ON v.processInstanceReachedStep_id = p.id " +
                        "INNER JOIN team_member_instance t ON v.validator_id = t.id " +
                        "WHERE p.state = 'PENDING' AND t.AI_USER_ID = :entityID AND t.active = true AND v.active = true AND v.status = 'NOT_ANSWERED'"
                ),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.ValidationArtifactTask", "Task",
                Arrays.asList("SELECT v.* FROM validation_artifact_task v " +
                        "INNER JOIN upload_artifact_task u ON v.uploadArtifactTask_id = u.id " +
                        "INNER JOIN process_instance_reached_artifact p ON p.id = u.processInstanceReachedArtifact_id " +
                        "INNER JOIN team_member_instance t ON v.concernedUser_id = t.id " +
                        "WHERE p.state = 'PENDING' AND t.AI_USER_ID = :entityID AND v.active = true AND v.status = 'NOT_ANSWERED'"
                ),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.UpdateDocumentRequest", "Task", Arrays.asList(
                "select * from update_document_request where id in (select REQUEST_ID  from UPDATE_DOCUMENT_REQUEST_VALIDATOR where AIUSER_ID = :entityID) and active=true and status='NOT_ANSWERED' and validated is null"),
                "", null));
        userDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.UploadArtifactTask", "Task", Arrays.asList("SELECT u.* FROM upload_artifact_task u " +
                "INNER JOIN process_instance_reached_artifact p ON p.id = u.processInstanceReachedArtifact_id " +
                "INNER JOIN team_member_instance t ON u.concernedUser_id = t.id " +
                "WHERE (t.AI_USER_ID = :entityID AND u.delegated = false OR u.delegated = true AND u.delegateUser_id = :entityID) " +
                "AND u.id NOT IN (SELECT v.uploadArtifactTask_id FROM validation_artifact_task v WHERE v.uploadArtifactTask_id IS NOT NULL) " +
                "AND u.processArtifactInstanceVersion_id IS NULL AND p.state = 'PENDING' AND u.active = true AND u.status = 'NOT_ANSWERED'"),
                "", null));
    }

    public List<EntityJointConfiguration> getCompanyDependencies() {
        List<EntityJointConfiguration> companyDependencies = new ArrayList<>();
        companyDependencies.add(new EntityJointConfiguration(DEAL_PATH, "Deal",
                Arrays.asList("select * from deal where company_id = :entityID"), "linked to Deal ",
                null));
        companyDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.deliverable.MetricConfiguration",
                "Metric Configuration",
                Arrays.asList("select * from metric_configuration where company_id = :entityID"),
                "a Metric configuration's company related to ", null));
        companyDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.financial.Financial",
                        "Financial",
                        Arrays.asList("select * from financial where company_id = :entityID"),
                        "linked to a Financial", null));
        // Receivable
        companyDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                "Receivable",
                Arrays.asList("select * from receivable where ((beneficiary_id = :entityID or payer_id = :entityID) and payable = false)"),
                "a receivables's company related to  ", null));

        // Payable
        companyDependencies.add(new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                "Payable",
                Arrays.asList("select * from receivable where ((beneficiary_id = :entityID or payer_id = :entityID) and payable = true)"),
                "a payable's company related to  ", null));

        companyDependencies.add(shareholdingConfig);
        companyDependencies.add(benificialOwnerConfig);
        companyDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.deliverable.MetricTemplateInstance", "Metric Template",
                Arrays.asList("select * from metric_template_instance where company_id = :entityID"),
                "related to a Metric Template Instance ", null));
        companyDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.loan.Loan", "Loan",
                        Arrays.asList("select * from loan where beneficiary_id = :entityID"),
                        "a Loan's company ",
                        null));
        //if we need to fix the loans's dependency check , uncomment this
//        companyDependencies.add(
//                new EntityJointConfiguration(
//                        "com.africinvest.erp.domain.loan.Loan",
//                        "Loan",
//                        Arrays.asList(
//                                "select * from loan where beneficiary_id = :entityID or company_id = :entityID"
//                        ),
//                        "a Loan related to the company ",
//                        "Company or Beneficiary"
//                )
//        );
        companyDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.userManagement.CompanyPortalUser",
                "Company Portal User",
                Arrays.asList("select * from company_portal_user where company_id = :entityID"),
                "a user's company", "company portal"));
        companyDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fees.Fees", "Fees",
                        Arrays.asList("select * from fees where advisor_id = :entityID "),
                        "a Fee's advisor ",
                        "Advisor"));
        companyDependencies.add(contactEmployeeConfig);
        companyDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.shareholding.ShareholdingEventHeader",
                "Capitalization Table",
                Arrays.asList(
                        "select * from shareholding_event_header where transferTo_id = :entityID  OR transferFrom_id = :entityID"),
                "a Shareholding Event related to ", null));
        companyDependencies.add(contactEmployeeConfig);
        companyDependencies.add(new EntityJointConfiguration(
                SHAREHOLDING_EVENT_PATH, "Capitalization Table",
                Arrays.asList(
                        "select * from shareholding_event event where event.header_id in (select id from shareholding_event_header where id in( select header_id from  shareholding_simple_parameter where shareholderDetails_id= :entityID))"),
                "a Shareholding Event related to ", null));
        companyDependencies.add(committeMembershipConfig);
        companyDependencies.add(stakeholderConfig);
        companyDependencies.add(
                new EntityJointConfiguration(
                        COINVESTOR_PATH,
                        "Co-Investor",
                        Arrays.asList(
                                "select * from co_investor where name_id = :entityID or company_id = :entityID"
                        ),
                        "linked to a Co-Investor related to the company ",
                        "Name or Company"
                )
        );
        companyDependencies.add(affiliateConfig);
        companyDependencies.add(dealSourceConfig);
        companyDependencies.add(instrumentOptionConfig);
        return companyDependencies;
    }

    public List<EntityJointConfiguration> getDealDependencies() {
        List<EntityJointConfiguration> dealDependencies = new ArrayList<>();
        dealDependencies.add(new EntityJointConfiguration(DEAL_PATH, "Deal",
                Arrays.asList(
                        "select * from deal where currentFollowOnDeal_id = :entityID OR parentDeal_id = :entityID"),
                "a FollowOn or Parent Deal of ", null));

        dealDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.receivable.Receivable",
                        "Receivable",
                        Arrays.asList("select * from receivable where deal_id = :entityID"),
                        "related to a Receivable ", null));

        dealDependencies.add(new EntityJointConfiguration(DEAL_PATH, "Deal Opportunity",
                Arrays.asList(
                        "select deal.* from deal, deal_opportunity as opportunity where opportunity.validateDeal_id = deal.id and deal.id  = :entityID"),
                "a Deal Opportunity ", "Vous ne pouvez pas supprimer les opportunités d'investissement reçues via le portail des Sicars"));
        dealDependencies.add(
                new EntityJointConfiguration("com.africinvest.erp.domain.fund.FundCashflow",
                        "Fund Cashflow",
                        Arrays.asList("select * from fund_cashflow where deal_id = :entityID"),
                        "linked to a cashflow's", null));
        return dealDependencies;
    }

    public List<EntityJointConfiguration> getDocumentDependencies() {
        List<EntityJointConfiguration> documentsDependencies = new ArrayList<>();
        documentsDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.workflow.UploadArtifactTask", "Document Validation",
                Arrays.asList(
                        "select * from upload_artifact_task where processArtifactInstanceVersion_id in (select process_artifact_instance_version_id  from process_artifact_instance_version__document_list where documentList_id = :entityID)"),
                "a FollowOn or Parent Deal of ", null));
        return documentsDependencies;
    }

    public List<EntityJointConfiguration> getComplianceRuleDependencies() {
        List<EntityJointConfiguration> complianceRuleDependencies = new ArrayList<>();
        complianceRuleDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.accessRights.SharingRule", "Sharing Rule",
                Arrays.asList(
                        "select * from sharing_rule where user_rule_id = :entityID or entity_rule_id = :entityID"),
                "an access rights's sharing rule is related to compliance rule", null));

        return complianceRuleDependencies;
    }

    public List<EntityJointConfiguration> getInstrumentInfoDependencies() {
        List<EntityJointConfiguration> instrumentInfoDependencies = new ArrayList<>();
        instrumentInfoDependencies.add(new EntityJointConfiguration(
                "com.africinvest.erp.domain.fund.FundCashflow", "Fund Cashflow",
                List.of(
                        "select * from fund_cashflow where instrument_id = :entityID"),
                "linked to a cashflow's fund related to the deal", null));

        return instrumentInfoDependencies;
    }

}
