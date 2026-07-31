import { ChecklistItem } from './checklist-item';

export class ComplianceChecklist {
  alterable: boolean = false;
  id: number = null;

  /**** conflicts Of Interests ****/
  conflictsOfInterestsWithOtherFundsUnderManagement: ChecklistItem;
  conflictsOfInterestsWithOtherInvesteeCompanies: ChecklistItem;
  conflictsOfInterestsWithMembersOfTheStaff: ChecklistItem;
  conflictsOfInterestsWithLPsOfFundsUnderManagement: ChecklistItem;
  conflictsOfInterestsWithOther: ChecklistItem;
  /****** Compliance / Risk assessment *****/
  kycRisk: string = null;
  wasAnInternetResearchMade: ChecklistItem;
  wasWorldComplianceResearchMade: ChecklistItem;
  complianceRiskAssessmentWithReputationOfSponsors: ChecklistItem;
  complianceRiskAssessmentWithReputationOfManagers: ChecklistItem;
  complianceRiskAssessmentWithProperIdentification: ChecklistItem;
  complianceRiskAssessmentWithExistenceOfPEP: ChecklistItem;
  complianceRiskAssessmentWithOther: ChecklistItem;
  /**** Conflict of interests management *********/
  elaborateOnNatureOfPotentialConflictsOfInterest: string = null;
  proposedWaysToDealWithPotentialConflictOfInterests: string = null;
  /****** Compliance Issues ****/
  nameOfUBOsOwningMoreThan10PercentOfCapital: string = null;
  findingsAboutCompany: string = null;
  findingsAboutPromoterAndUBOs: string = null;
  findingsAboutAffiliatedParties: string = null;
  reputationalKYCIssues: string = null;
  pepIssues: string = null;
  complianceIssuesMustBeAddressedBeforeTheFinalClearance: string = null;
  complianceIssuesClearance: string = null;
  complianceIssuesDate: number = null;
  foudingPartnerName: string = null;
  shouldBeSubmittedToComplianceOfficer: string = null;
  /***** Fund Limits *****/
  whatAreTheFundCountryLimits: string = null;
  whatIsTheFundSectorLimit: string = null;
  whatAreTheFundMinimumAndMaximumTickets: string = null;
  maximumAllowedPercentForSingleInvestmentPerTotalFundsSize: string = null;
  whatAreTheRulesForCoCrossInvestmentForTheFund: string = null;
  doesInvestmentImplyDirectlyOrIndirectlyAnyProhibitedActivity: string = null;
  environmentalClassification: string = null;
  governanceClassification: string = null;
  /****** Clearance ******/
  foundingPartnerName: string = null;
  hasComplianceDeptBeenNotified: boolean = false;
  isClearanceFromComplianceOfficerNeeded: boolean = false;
  clearanceMustBeAddressedBeforeTheFinalClearance: string = null;
  clearanceDate: number = null;
  complianceOfficerName: string = null;
  clearance: string = null;
  investmentOfficerName: string = null;
  /**** */
  documents: any[];

  constructor() {
    this.conflictsOfInterestsWithOtherFundsUnderManagement = new ChecklistItem();
    this.conflictsOfInterestsWithOtherInvesteeCompanies = new ChecklistItem();
    this.conflictsOfInterestsWithMembersOfTheStaff = new ChecklistItem();
    this.conflictsOfInterestsWithLPsOfFundsUnderManagement = new ChecklistItem();
    this.conflictsOfInterestsWithOther = new ChecklistItem();
    /****** Compliance / Risk assessment *****/

    this.wasAnInternetResearchMade = new ChecklistItem();
    this.wasWorldComplianceResearchMade = new ChecklistItem();
    this.complianceRiskAssessmentWithReputationOfSponsors = new ChecklistItem();
    this.complianceRiskAssessmentWithReputationOfManagers = new ChecklistItem();
    this.complianceRiskAssessmentWithProperIdentification = new ChecklistItem();
    this.complianceRiskAssessmentWithExistenceOfPEP = new ChecklistItem();
    this.complianceRiskAssessmentWithOther = new ChecklistItem();
    /** */
    this.documents = [];
  }
}
