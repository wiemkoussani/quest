package com.africinvest.utils;

import com.africinvest.erp.domain.accessRights.SharingRule;
import com.africinvest.erp.domain.committee.*;
import com.africinvest.erp.domain.company.Affiliate;
import com.africinvest.erp.domain.company.Alert;
import com.africinvest.erp.domain.company.CoInvestor;
import com.africinvest.erp.domain.company.Company;
import com.africinvest.erp.domain.complianceAlert.ComplianceAlert;
import com.africinvest.erp.domain.complianceRule.ComplianceRule;
import com.africinvest.erp.domain.crm.Contact;
import com.africinvest.erp.domain.deal.Deal;
import com.africinvest.erp.domain.deal.DynamicDealTeam;
import com.africinvest.erp.domain.deal.SPV;
import com.africinvest.erp.domain.deal.Stakeholder;
import com.africinvest.erp.domain.deliverable.MetricConfiguration;
import com.africinvest.erp.domain.deliverable.MetricTemplateInstance;
import com.africinvest.erp.domain.fees.Fees;
import com.africinvest.erp.domain.financial.Financial;
import com.africinvest.erp.domain.financialInstrument.InstrumentInfo;
import com.africinvest.erp.domain.fund.*;
import com.africinvest.erp.domain.investor.BenificialOwner;
import com.africinvest.erp.domain.investor.Investor;
import com.africinvest.erp.domain.investor.InvestorVehicle;
import com.africinvest.erp.domain.loan.Loan;
import com.africinvest.erp.domain.loan.LoanPortion;
import com.africinvest.erp.domain.notice.Notice;
import com.africinvest.erp.domain.parameter.EntityConfiguration;
import com.africinvest.erp.domain.receivable.Receivable;
import com.africinvest.erp.domain.shareholding.Shareholder;
import com.africinvest.erp.domain.shareholding.Shareholding;
import com.africinvest.erp.domain.shareholding.ShareholdingEvent;
import com.africinvest.erp.domain.shareholding.ShareholdingEventHeader;
import com.africinvest.erp.domain.task.Task;
import com.africinvest.erp.domain.userManagement.AIUser;
import com.africinvest.erp.domain.userManagement.CompanyPortalUser;
import com.africinvest.erp.domain.userManagement.InvestorPortalUser;
import com.africinvest.erp.domain.workflow.*;
import com.africinvest.erp.dto.configuration.ConflictedJointEntityDetailsDto;
import com.africinvest.utils.constants.DateFormatConstants;

import java.text.SimpleDateFormat;
import java.util.List;

public class ConflictedJointEntityDetailsDtoUtils {

    private static SimpleDateFormat format = new SimpleDateFormat(DateFormatConstants.DAY_MONTH_YEAR_SLASHED);


    public static ConflictedJointEntityDetailsDto getConvertedResult(Object entity,
                                                                     String className) {
        ConflictedJointEntityDetailsDto result = null;

        result = getUserOwnedEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getInvestorConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getComplianceConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getUserConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getCommitteeConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }
        if (isCommitteeClassName(className)) {
            return getCommitteeConflictedJointEntityDetailsDto(className, entity);
        }

        result = getDealConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getCompanyConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getFundConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getTaskConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        result = getSPVConflictedJointEntityDetailsDto(className, entity);
        if (result != null) {
            return result;
        }

        switch (className) {
            case "Deal Opportunity" -> {
                Deal deal = (Deal) entity;
                return new ConflictedJointEntityDetailsDto(deal.getId(), "Deal Opportunity: " + deal.getDealName(), "DEAL_OPPORTUNITY", null);
            }
            case "Contact" -> {
                Contact contact = (Contact) entity;
                return new ConflictedJointEntityDetailsDto(contact.getId(), contact.getFirstName() + " " + contact.getLastName(), "CONTACT", null);
            }

            case "Team Member" -> {
                return createTeamMemberInstanceConflictedJointEntityDetailsDto((TeamMemberInstance) entity);
            }

            case "Instrument" -> {
                InstrumentInfo instrumentInfo = (InstrumentInfo) entity;
                return new ConflictedJointEntityDetailsDto(instrumentInfo.getId(), instrumentInfo.getName(), "INSTRUMENT", null);
            }
            case "Alert" -> {
                Alert alert = (Alert) entity;
                return new ConflictedJointEntityDetailsDto(alert.getAssignees().get(0).getId(), alert.getType().getValue(), "ALERT", null);
            }

            case "Follow On Workflow" -> {
                CustomWorkflow customWorkflow = (CustomWorkflow) entity;
                return new ConflictedJointEntityDetailsDto(customWorkflow.getId(), customWorkflow.getName(), "CUSTOM_WORKFLOW", null);
            }
            case "Process" -> {
                ProcessDefinition processDefinition = (ProcessDefinition) entity;
                return new ConflictedJointEntityDetailsDto(processDefinition.getId(), processDefinition.getName(), "PROCESS", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getUserOwnedEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Contact Owner" -> {
                Contact contact = (Contact) entity;
                return new ConflictedJointEntityDetailsDto(contact.getId(), contact.getFirstName() + " " + contact.getLastName(), "CONTACT_OWNER",
                        null);
            }
            case "Fund Owner" -> {
                Fund fund = (Fund) entity;
                return new ConflictedJointEntityDetailsDto(fund.getId(), fund.getName(), "FUND_OWNER", null);
            }
            case "Company Owner" -> {
                Company company = (Company) entity;
                return new ConflictedJointEntityDetailsDto(company.getId(), company.getName(), "COMPANY_OWNER", null);
            }
            case "Deal Owner" -> {
                Deal deal = (Deal) entity;
                return new ConflictedJointEntityDetailsDto(deal.getId(), deal.getDealName(), "DEAL_OWNER", null);
            }
            case "Investor Owner" -> {
                Investor investor = (Investor) entity;
                return new ConflictedJointEntityDetailsDto(investor.getId(), investor.getSummary().getName(), "INVESTOR_OWNER", null);
            }
            case "Investor Vehicle Owner" -> {
                InvestorVehicle investorVehicle = (InvestorVehicle) entity;
                String investorName = investorVehicle.getSummary().getName();
                return new ConflictedJointEntityDetailsDto(investorVehicle.getId(), investorName, "INVESTOR_VEHICLE_OWNER", null);
            }
            default -> {
                System.out.println("Unsupported className: " + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getDealConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Fees" -> {
                Fees fees = (Fees) entity;
                return new ConflictedJointEntityDetailsDto(fees.getDeal().getId(),
                        fees.getDeal().getDealName(), "DEAL",
                        null);
            }
            case "Deal", "Deal Source" -> {
                Deal deal = (Deal) entity;
                return new ConflictedJointEntityDetailsDto(deal.getId(), deal.getDealName(), "DEAL",
                        null);
            }
            case "Document Validation" -> {
                UploadArtifactTask process = (UploadArtifactTask) entity;
                Deal relatedDeal = process.getProcessInstanceReachedArtifact()
                        .getProcessInstanceReachedStep()
                        .getProcessInstance().getDeal();
                return new ConflictedJointEntityDetailsDto(relatedDeal.getId(), relatedDeal.getDealName()
                        , "DEAL", null);
            }
            case "Stakeholder" -> {
                Stakeholder stakeholder = (Stakeholder) entity;
                return new ConflictedJointEntityDetailsDto(stakeholder.getDeal().getId(),
                        stakeholder.getDeal().getDealName(), "DEAL",
                        null);
            }
            case "Committee Membership" -> {
                CommitteMembership committeeMembership = (CommitteMembership) entity;
                return createDealConflictedJointEntityDetailsDto(committeeMembership.getCompany());
            }
            case "Co-Investor" -> {
                CoInvestor coInvestor = (CoInvestor) entity;
                return createDealConflictedJointEntityDetailsDto(coInvestor.getCompany());

            }
            case "Shareholding" -> {
                Shareholding shareholding = (Shareholding) entity;
                return createDealConflictedJointEntityDetailsDto(shareholding.getCompany());
            }
            case "Affiliate" -> {
                Affiliate affiliate = (Affiliate) entity;
                return createDealConflictedJointEntityDetailsDto(affiliate.getCompany());
            }
            default -> {
                System.out.println("Unsupported className: " + className);
            }

        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getFundConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {

            case "Fund" -> {
                Fund fund = (Fund) entity;
                return new ConflictedJointEntityDetailsDto(fund.getId(), fund.getShortName(), "FUND",
                        null);
            }
            case "Fund Contacts" -> {
                FundContacts fundContacts = (FundContacts) entity;
                String investorName = fundContacts.getInvestor().getSummary().getName();
                return new ConflictedJointEntityDetailsDto(fundContacts.getFund().getId(),
                        fundContacts.getFund().getShortName(), "FUND",
                        investorName);
            }
            case "Notice" -> {
                Notice notice = (Notice) entity;
                return new ConflictedJointEntityDetailsDto(notice.getFund().getId(),
                        notice.getFund().getName() + "->" + notice.getSubject(), "FUND", null);
            }
            case "CapitalCall And Distribution" -> {
                CapitalCallAndDist capitalCallAndDist = (CapitalCallAndDist) entity;
                return new ConflictedJointEntityDetailsDto(capitalCallAndDist.getFund().getId(),
                        capitalCallAndDist.getFund().getName(), "FUND", null);
            }
            case "Fund Shareholding" -> {
                FundShareholding fundShareholding = (FundShareholding) entity;
                return new ConflictedJointEntityDetailsDto(fundShareholding.getFund().getId(),
                        fundShareholding.getFund().getName(), "FUND", null);
            }

            case "Fund Cashflow" -> {
                FundCashflow fundCashflow = (FundCashflow) entity;
                return new ConflictedJointEntityDetailsDto(fundCashflow.getId(),
                        fundCashflow.getCompany().getName() + "_" + fundCashflow.getFund().getName(),
                        "FUNDCASHFLOW", null);
            }
            case "Fund Raising" -> {
                FundRaising fundRaising = (FundRaising) entity;

                String investorName = fundRaising.getInvestor().getSummary().getName();
                return new ConflictedJointEntityDetailsDto(fundRaising.getId(),
                        fundRaising.getFundName().getName() + "_" + investorName,
                        "FUNDRAISING",
                        null);
            }
            case "Loan" -> {
                Loan loan = (Loan) entity;
                return new ConflictedJointEntityDetailsDto(loan.getId(), loan.getName(), "LOAN", null);
            }
            case "Loan Portion" -> {
                LoanPortion loanPortion = (LoanPortion) entity;
                return new ConflictedJointEntityDetailsDto(loanPortion.getLoan().getId(),
                        loanPortion.getLoan().getName(),
                        "LOAN", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }

        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getCompanyConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Metric Configuration" -> {
                MetricConfiguration metricConfiguration = (MetricConfiguration) entity;
                return new ConflictedJointEntityDetailsDto(metricConfiguration.getCompany().getId(),
                        metricConfiguration.getCompany().getName(), "COMPANY", null);
            }
            case "Financial" -> {
                Financial financial = (Financial) entity;
                return new ConflictedJointEntityDetailsDto(financial.getCompany().getId(),
                        financial.getCompany().getName(), "COMPANY", null);
            }
            case "Capitalization Table" -> {
                ShareholdingEvent shareholdingEvent = (ShareholdingEvent) entity;
                return new ConflictedJointEntityDetailsDto(
                        shareholdingEvent.getCapTable().getCapitalization().getCompany().getId(),
                        shareholdingEvent.getLabel() + "_" + format.format(shareholdingEvent.getDate()),
                        "COMPANY", null);
            }
            case "Metric Template" -> {
                MetricTemplateInstance metricTemplateInstance = (MetricTemplateInstance) entity;
                return new ConflictedJointEntityDetailsDto(metricTemplateInstance.getCompany().getId(),
                        metricTemplateInstance.getCompany().getName(), "COMPANY", null);
            }
            case "Company" -> {
                Company company = (Company) entity;
                return new ConflictedJointEntityDetailsDto(company.getId(), company.getName(), "COMPANY",
                        null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getCommitteeConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {

            case "Presence Form" -> {
                PresenceForm presenceForm = (PresenceForm) entity;
                return new ConflictedJointEntityDetailsDto(presenceForm.getCommittee().getId(),
                        presenceForm.getCommittee().getCommitteeMemberType().getValue() + "_" + format.format(
                                presenceForm.getCommittee().getDate())
                        , "COMMITTEE", null);
            }
            case "Signature" -> {
                Signature signature = (Signature) entity;
                return new ConflictedJointEntityDetailsDto(signature.getCommittee().getId(),
                        signature.getCommittee().getCommitteeMemberType().getValue() + "_" + format.format(
                                signature.getCommittee().getDate())
                        , "COMMITTEE", null);
            }
            case "Action FollowUp" -> {
                ActionFollowUp actionFollowUp = (ActionFollowUp) entity;
                if (actionFollowUp.getCommitteeTopic() == null) {
                    return null;  // filtered out — won't appear in dependency window
                }
                List<CommitteeFollowUp> followUps = actionFollowUp.getCommitteeTopic().getCommitteeFollowUps();
                if (followUps == null || followUps.isEmpty()) {
                    return null;
                }
                CommitteeFollowUp followup = followUps.get(0);
                if (followup.getCommittee() == null) {
                    return null;
                }
                return new ConflictedJointEntityDetailsDto(followup.getCommittee().getId(),
                        actionFollowUp.getAction(), "COMMITTEE", null);
            }
            case "Condition FollowUp" -> {
                ConditionFollowUp conditionFollowUp = (ConditionFollowUp) entity;
                if (conditionFollowUp.getCommitteeTopic() == null) {
                    return null;
                }
                List<CommitteeFollowUp> followUps = conditionFollowUp.getCommitteeTopic().getCommitteeFollowUps();
                if (followUps == null || followUps.isEmpty()) {
                    return null;
                }
                CommitteeFollowUp followup = followUps.get(0);
                if (followup.getCommittee() == null) {
                    return null;
                }
                return new ConflictedJointEntityDetailsDto(followup.getCommittee().getId(),
                        conditionFollowUp.getConditionName(), "COMMITTEE", null);
            }
            case "Committee Participant" -> {
                CommitteeParticipant committeeParticipant = (CommitteeParticipant) entity;
                if (committeeParticipant.getCommittee() == null) {
                    return null;  // filtered out cleanly
                }
                return new ConflictedJointEntityDetailsDto(
                        committeeParticipant.getCommittee().getId(),
                        committeeParticipant.getCommittee().getCommitteeMemberType().getValue() + "_"
                                + format.format(committeeParticipant.getCommittee().getDate()),
                        "COMMITTEE", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getTaskConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Task" -> {
                Task task = (Task) entity;
                return new ConflictedJointEntityDetailsDto(task.getId(), task.getSubject()
                        , "TASK", task.getSpecificType().toString());
            }
            case "Update Document Request" -> {
                UpdateDocumentRequest updateDocumentRequest = (UpdateDocumentRequest) entity;
                return new ConflictedJointEntityDetailsDto(updateDocumentRequest.getId(),
                        updateDocumentRequest.getToBeObsolete().getName()
                        , "TASK", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getInvestorConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Benificial Owner" -> {
                BenificialOwner benificialOwner = (BenificialOwner) entity;
                String investorName = benificialOwner.getKycInvestor().getInvestor().getSummary().getName();
                return new ConflictedJointEntityDetailsDto(
                        benificialOwner.getKycInvestor().getInvestor().getId(),
                        investorName, "INVESTOR", null);
            }
            case "Investor" -> {
                Investor investor = (Investor) entity;
                String investorName = investor.getSummary().getName();
                return new ConflictedJointEntityDetailsDto(investor.getId(), investorName,
                        "INVESTOR", null);
            }
            case "Investor Vehicle" -> {
                InvestorVehicle investorVehicle = (InvestorVehicle) entity;
                String investorName = investorVehicle.getSummary().getName();
                return new ConflictedJointEntityDetailsDto(investorVehicle.getId(), investorName,
                        "INVESTOR_VEHICLE", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getUserConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {

            case "User" -> {
                AIUser user = (AIUser) entity;
                return new ConflictedJointEntityDetailsDto(user.getId(), user.getUsername(), "USER",
                        null);
            }
            case "Investor Portal User" -> {
                InvestorPortalUser investorPortalUser = (InvestorPortalUser) entity;
                return new ConflictedJointEntityDetailsDto(investorPortalUser.getId(),
                        investorPortalUser.getUsername(),
                        "INVESTORPORTAL", null);
            }
            case "Company Portal User" -> {
                CompanyPortalUser companyPortalUser = (CompanyPortalUser) entity;
                return new ConflictedJointEntityDetailsDto(companyPortalUser.getId(),
                        companyPortalUser.getUsername(),
                        "COMPANYPORTAL", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getComplianceConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "Access right validation", "Delete validation" -> {
                EntityConfiguration accessValidation = (EntityConfiguration) entity;
                return new ConflictedJointEntityDetailsDto(accessValidation.getId(),
                        accessValidation.getRelatedEntityType().name()
                        , "BEHAVIORAL_CONFIG", null);
            }
            case "Sharing Rule" -> {
                SharingRule sharingRule = (SharingRule) entity;
                return new ConflictedJointEntityDetailsDto(sharingRule.getId(), sharingRule.getName(), "SHARING_RULE", null);
            }
            case "Compliance Rule" -> {
                ComplianceRule complianceRule = (ComplianceRule) entity;
                return new ConflictedJointEntityDetailsDto(complianceRule.getId(), complianceRule.getLabel(), "COMPLIANCE_RULE", null);
            }
            case "Compliance Alert" -> {
                ComplianceAlert alert = (ComplianceAlert) entity;
                return new ConflictedJointEntityDetailsDto(alert.getId(), alert.getName(), "COMPLIANCE_ALERT", null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }

    private static ConflictedJointEntityDetailsDto getSPVConflictedJointEntityDetailsDto(String className, Object entity) {
        switch (className) {
            case "SPV" -> {
                SPV spv = (SPV) entity;
                return new ConflictedJointEntityDetailsDto(spv.getId(), spv.getShortName(), "SPV", null);
            }

            case "Shareholding Event Header" -> {// a verifier
                ShareholdingEventHeader shareholdingEventHeader = (ShareholdingEventHeader) entity;
                return new ConflictedJointEntityDetailsDto(shareholdingEventHeader.getId(), "", "ShareholdingEventHeader", null);
            }
            case "Shareholder" -> {
                return createShareholderConflictedJointEntityDetailsDto((Shareholder) entity);
            }
            case "Receivable", "Payable" -> {
                Receivable receivable = (Receivable) entity;
                return new ConflictedJointEntityDetailsDto(receivable.getBeneficiary().getSummary().getId(),
                        receivable.getBeneficiary().getSummary().getName(), receivable.getBeneficiary().getSummary().getType().toString(), null);
            }
            default -> {
                System.out.println("Unsupported className :" + className);
            }
        }
        return null;
    }


    private static ConflictedJointEntityDetailsDto createTeamMemberInstanceConflictedJointEntityDetailsDto(TeamMemberInstance entity) {
        TeamMemberInstance teamMemberInstance = entity;
        boolean isDealTeam = teamMemberInstance.getDynamicDealTeam() != null ? true : false;
        if (isDealTeam) {
            DynamicDealTeam dynamicDealTeam = teamMemberInstance.getDynamicDealTeam();
            Deal dealT = dynamicDealTeam.getDeal();
            return new ConflictedJointEntityDetailsDto(dealT.getId(), dealT.getDealName(), "DEAL",
                    null);

        } else {
            Fund fundT = teamMemberInstance.getDynamicFundTeam().getFund();
            return new ConflictedJointEntityDetailsDto(fundT.getId(), fundT.getName(), "FUND",
                    null);
        }
    }


    private static ConflictedJointEntityDetailsDto createDealConflictedJointEntityDetailsDto(Company company2) {
        List<Deal> relatedDeals = company2.getDeals();
        if (!relatedDeals.isEmpty()) {
            return new ConflictedJointEntityDetailsDto(relatedDeals.get(0).getId(),
                    relatedDeals.get(0).getDealName(), "DEAL", null);
        } else {
            return new ConflictedJointEntityDetailsDto(company2.getId(),
                    company2.getName(), "COMPANY", null);
        }
    }

    private static ConflictedJointEntityDetailsDto createShareholderConflictedJointEntityDetailsDto(Shareholder entity) {
        Shareholder shareholder = entity;
        if (shareholder.getCapTable() != null) {
            return new ConflictedJointEntityDetailsDto(
                    shareholder.getCapTable().getCapitalization().getCompany().getId(),
                    shareholder.getCapTable().getCapitalization().getCompany().getName(), "COMPANY",
                    null);
        } else {
            return new ConflictedJointEntityDetailsDto(shareholder.getSpv().getId(),
                    shareholder.getSpv().getShortName(), "SPV", null);
        }
    }

    private static boolean isCommitteeClassName(String className) {
        return switch (className) {
            case "Presence Form", "Signature", "Action FollowUp",
                 "Condition FollowUp", "Committee Participant" -> true;
            default -> false;
        };
    }
}
