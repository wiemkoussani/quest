package com.africinvest.erp.dto.notice;

import com.africinvest.erp.dto.fund.FundNameDto;
import com.africinvest.erp.dto.investor.BankAccountDto;
import com.africinvest.erp.dto.investor.InvestorContributionDto;
import com.africinvest.erp.dto.investor.InvestorNameDto;
import com.africinvest.erp.enumerations.NoticeSubTypeEnum;
import java.util.Date;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class NoticePdfDataDto {

  private NoticeSubTypeEnum type;
  private String presentation;
  private String dateOfNoticeDate;
  private String dateOfCallDeadlineDate;
  private String opening;
  private String purpose;
  private String purposeTableTitle;
  private String purposeOpening;
  private String afterPurpose;
  private String purposeOfDistribution;
  private InvestorContributionDto investmentContributions;
  private InvestorContributionDto expensesContributions;
  private InvestorContributionDto managementFeesContributions;
  private InvestorContributionDto distributions;
  private InvestorContributionDto capitalContribution;
  private FundNameDto fund;
  private InvestorNameDto investor;
  private InvestorNameDto nameOfLimitedPartner;
  private Double aggregateFundCommitmentsAsOfToday;
  private Double aggregateUndrawnCommitmentsAsOfToday;
  private Double aggregateUndrawnCommitmentsFollowingNotice;
  private Double limitedPartnersCommitment;
  private Double undrawnCommitmentOfLP;
  private Double undrawnCommitmentFollowingTheLastDrawdown;
  private Double capitalContributionRequestedUnderThisDrawdown;
  private Double netDisbursementRequestedUnderThisDrawdown;
  private Double aggregateCapitalContributionsFollowingThisDrawdown;
  private Double capitalContributionrequested;
  private Double netDisbursementRequested;
  private Double aggregateCapitalContributionsOfLP;
  private Double remainingUndrawnCommitmentOfLP;
  private Double remainingUndrawnComitmentFollowingThisDrawdown;
  private Double netDisbursementToBePaid;
  private Date deadlineDate;
  private String accountName;
  private String accountNumber;
  private String dbsBankSwiftCode;
  private String beneficiaryBankName;
  private String beneficiaryBankAddress;
  private String correspondentBank;
  private String correspondentBankAddress;
  private String swiftCodeCorrespondentBank;
  private Date issueDate;
  private String representation;
  private List<String> signatures;
  private String contacts;
  private Double totalCommitmentsAsOfToday;
  private Double investorsCommitmentAsPercentageOfAggregateFundCommitments;
  private BankAccountDto bankAccount;

  public NoticePdfDataDto() {
  }
}
