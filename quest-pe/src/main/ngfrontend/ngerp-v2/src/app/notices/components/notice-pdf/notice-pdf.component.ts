import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { NoticePDFData } from '../../models/notice-pdf-data';
import { MONTH_BY_ORDER } from '../../notices-config';
import { Notice } from '../../models/notice';
import { isNil } from 'lodash';
import { DrawdownSubTypeRecord } from '../../models/drawdown-sub-type-record';
import { investorContribution } from '../../models/investor-contribution';
import { NoticePDFInfoDto } from '../../models/notice-pdf-info-dto';
import { NoticesService } from '../../services/notices.service';
import { saveAs } from 'file-saver';
import { NumberFormatPipe } from 'utils-lib';

@Component({
  selector: 'app-notice-pdf',
  templateUrl: './notice-pdf.component.html',
  styleUrls: ['./notice-pdf.component.css'],
})
export class NoticePdfComponent extends Window implements OnInit {
  pdfData: NoticePDFData = new NoticePDFData();
  monthByOrder: Map<number, string> = MONTH_BY_ORDER;
  representationSet: boolean;
  capitallCallPurposeSet: boolean;
  signaturesIssuedBy: string;
  statsSet: boolean;

  constructor(private noticeService: NoticesService, private numberFormatPipe: NumberFormatPipe) {
    super();
  }

  async ngOnInit() {
    this.pdfData.fund = { ...this.data.fund };
    this.pdfData.investor = { ...this.data.preData.investor };
    this.pdfData.type = this.data.preData.type.value;
    this.signaturesIssuedBy = `Issued this ${this.monthByOrder.get(
      this.data.notice.issueDate.getMonth(),
    )} ${this.data.notice.issueDate.getDate()}, ${this.data.notice.issueDate.getFullYear()} by :`;
    this.pdfData.contacts = `<p>Please provide email or telephone confirmation to:</p><br>`;
    this.pdfData.dateOfNoticeDate = `This Drawdown Notice is issued on ${this.monthByOrder.get(
      this.data.notice.issueDate.getMonth(),
    )} ${this.data.notice.issueDate.getDate()}, ${this.data.notice.issueDate.getFullYear()}.`;
    this.pdfData.dateOfCallDeadlineDate = `The deadline for payment of the Capital Contribution requested under this Drawdown Notice (the Deadline Date) is ${this.monthByOrder.get(
      this.data.notice.dueDate.getMonth(),
    )} ${this.data.notice.dueDate.getDate()}, ${this.data.notice.dueDate.getFullYear()}.`;
    this.pdfData.investmentContributions.label = 'A. Breakdown of Investments';
    this.pdfData.expensesContributions.label = 'B. Breakdown of expenses';
    this.pdfData.managementFeesContributions.label = 'C. Management Fee';
    this.pdfData.distributions.label =
      'D. Detailed breakdown of distributions received and offset against the Capital Contribution requested under this Drawdown Notice';
    this.pdfData.capitalContribution.label = 'E. Capital Contribution';
    this.pdfData.afterPurpose =
      'The proceeds of the Capital Contribution requested under this Drawdown Notice are not in reimbursement of, or to be used for, expenditures in the territories of any country which is not a member of the World Bank or for goods produced in or services supplied from any such country.';
    this.pdfData.purpose = this.data.notice.purpose;
    this.pdfData.issueDate = this.data.notice.issueDate;
    await this.initializeRecords().then(() => {
      this.extractContributionsFromNotice(this.data.notice);
    });
    this.getBreakDownCapitalCallStats();
    this.setConfigRelatedSections();
    this.setBankAccount();
  }

  async initializeRecords() {
    await this.noticeService
      .getDrawdownsByNoticeId(this.data.notice.id)
      .toPromise()
      .then(async (res) => {
        this.data.notice.drawdownList = [...res];
        await Promise.all(
          this.data.notice.drawdownList.map((drawdown) => {
            drawdown.drawdownSubTypeList.map((drawdownSubType) => {
              let recordByInvestor = new Map<string, DrawdownSubTypeRecord>();
              recordByInvestor = new Map(Object.entries(drawdownSubType.recordByInvestor));
              drawdownSubType.recordByInvestor = recordByInvestor;
            });
          }),
        );
      });
  }

  extractContributionsFromNotice(notice: Notice) {
    notice.drawdownList
      .filter((drwdown) => drwdown.type == 'DRAWDOWN')
      .map((drawdown) => {
        drawdown.drawdownSubTypeList
          .filter(
            (entry) =>
              !isNil(entry.investorCashflowType) && !isNil(entry.investorCashflowType.category),
          )
          .map((subType) => {
            var row: investorContribution = new investorContribution();
            row.label = subType.label;
            row.totalAmount = subType.amount;
            row.shareInEuro = subType.recordByInvestor.get(String(this.data.preData.investor.id)).amount;
            row.sharePercentage = row.totalAmount != 0 ? (row.shareInEuro * 100) / row.totalAmount : 0;
            if (subType.investorCashflowType.category == 'INVESTMENT') {
              this.pdfData.investmentContributions.subContributions.push(row);
              this.pdfData.investmentContributions.totalAmount += subType.amount;
              this.pdfData.investmentContributions.shareInEuro += row.shareInEuro;
            } else if (subType.investorCashflowType.category == 'MANAGEMENT_FEES') {
              this.pdfData.managementFeesContributions.subContributions.push(row);
              this.pdfData.managementFeesContributions.totalAmount += subType.amount;
              this.pdfData.managementFeesContributions.shareInEuro += row.shareInEuro;
            } else if (['ORG_EXP', 'VEHICLE_EXPENSES', 'OP_EXP'].includes(subType.investorCashflowType.category)) {
              this.pdfData.expensesContributions.subContributions.push(row);
              this.pdfData.expensesContributions.totalAmount += subType.amount;
              this.pdfData.expensesContributions.shareInEuro += row.shareInEuro;
            }
          });
      });
    this.pdfData.investmentContributions.sharePercentage =
      this.pdfData.investmentContributions.totalAmount != 0
        ? (this.pdfData.investmentContributions.shareInEuro * 100) / this.pdfData.investmentContributions.totalAmount
        : 0;
    this.pdfData.managementFeesContributions.sharePercentage =
      this.pdfData.managementFeesContributions.totalAmount != 0
        ? (this.pdfData.managementFeesContributions.shareInEuro * 100) /
          this.pdfData.managementFeesContributions.totalAmount
        : 0;
    this.pdfData.expensesContributions.sharePercentage =
      this.pdfData.expensesContributions.totalAmount != 0
        ? (this.pdfData.expensesContributions.shareInEuro * 100) / this.pdfData.expensesContributions.totalAmount
        : 0;
    notice.drawdownList
      .filter((dist) => dist.type == 'DISTRIBUTION')
      .map((distribution) => {
        distribution.drawdownSubTypeList.map((subType) => {
          var row: investorContribution = new investorContribution();
          row.label = subType.label;
          row.totalAmount = subType.amount;
          row.shareInEuro = subType.recordByInvestor.get(String(this.data.preData.investor.id)).amount;
          row.sharePercentage = subType.recordByInvestor.get(String(this.data.preData.investor.id)).amountPercentage;
          this.pdfData.distributions.subContributions.push(row);
          this.pdfData.distributions.totalAmount += subType.amount;
          this.pdfData.distributions.shareInEuro += row.shareInEuro;
        });
      });
    this.pdfData.capitalContribution.totalAmount = Math.abs(
      this.pdfData.managementFeesContributions.totalAmount +
        this.pdfData.expensesContributions.totalAmount +
        this.pdfData.investmentContributions.totalAmount -
        Math.abs(this.pdfData.distributions.totalAmount),
    );
    this.pdfData.capitalContribution.shareInEuro = Math.abs(
      this.pdfData.managementFeesContributions.shareInEuro +
        this.pdfData.expensesContributions.shareInEuro +
        this.pdfData.investmentContributions.shareInEuro -
        Math.abs(this.pdfData.distributions.shareInEuro),
    );
    this.pdfData.capitalContribution.sharePercentage =
      this.pdfData.capitalContribution.totalAmount != 0
        ? (this.pdfData.capitalContribution.shareInEuro * 100) / this.pdfData.capitalContribution.totalAmount
        : 0;
    this.pdfData.distributions.sharePercentage =
      this.pdfData.distributions.totalAmount != 0
        ? (this.pdfData.distributions.shareInEuro * 100) / this.pdfData.distributions.totalAmount
        : 0;
    this.capitallCallPurposeSet = true;
  }

  getBreakDownCapitalCallStats() {
    var infoDto: NoticePDFInfoDto = new NoticePDFInfoDto();
    infoDto.investorId = this.data.preData.investor.id;
    infoDto.totalCommitments = this.data.preData.investor.totalCommitments;
    infoDto.issueDate = this.data.notice.issueDate;
    infoDto.noticeId = this.data.notice.id;
    infoDto.fundId = this.data.fund.id;
    infoDto['type'] = this.data.preData['type'].value;
    this.noticeService.getPDFBreakDownStats(infoDto).subscribe((res) => {
      this.pdfData.aggregateFundCommitmentsAsOfToday = res.aggregateFundCommitmentsAsOfToday;
      this.pdfData.aggregateUndrawnCommitmentsAsOfToday = Math.abs(res.aggregateUndrawnCommitmentsAsOfToday);
      this.pdfData.aggregateUndrawnCommitmentsFollowingNotice = Math.abs(
        res.aggregateUndrawnCommitmentsFollowingNotice,
      );
      this.pdfData.investorsCommitmentAsPercentageOfAggregateFundCommitments = res.commitmentPercentage;
      this.pdfData.undrawnCommitmentFollowingTheLastDrawdown = Math.abs(res.aggregateUndrawnCommitmentsAsOfToday);
      this.pdfData.capitalContributionRequestedUnderThisDrawdown = this.pdfData.capitalContribution.shareInEuro;
      this.pdfData.netDisbursementRequestedUnderThisDrawdown = this.pdfData.capitalContribution.shareInEuro;
      this.pdfData.remainingUndrawnComitmentFollowingThisDrawdown = Math.abs(
        res.aggregateUndrawnCommitmentsFollowingNotice,
      );
      this.pdfData.purposeOpening = `Total amount to be drawn is ${this.numberFormatPipe.transform(
        this.pdfData.netDisbursementRequestedUnderThisDrawdown,
      )} for the purpose of:`;
      this.pdfData.aggregateCapitalContributionsFollowingThisDrawdown =
        this.pdfData.aggregateFundCommitmentsAsOfToday - this.pdfData.aggregateUndrawnCommitmentsFollowingNotice;
      this.statsSet = true;
    });
  }

  setConfigRelatedSections() {
    this.noticeService.getNoticeReportConfigById(this.data.fund.id).subscribe((res) => {
      this.pdfData.opening = res.opening;
      this.pdfData.representation = res.representation;
      res.signatures.map((signature) => {
        this.pdfData.signatures.push(`<p>${signature.fullName}</p><br><p>${signature.position}</p><br>`);
      });
      res.contacts.map((contact) => {
        this.pdfData.contacts += `<p>${contact.fullName} at ${contact.phoneNumbers}. email: ${contact.emails}</p><br>`;
      });
      this.representationSet = true;
    });
  }

  save() {
    this.printNoticeDocument(this.pdfData);
  }

  setBankAccount() {
    this.noticeService.getBankAccountByFund(this.data.fund.id).subscribe((res) => {
      this.pdfData.bankAccount = res;
    });
  }

  printNoticeDocument(data) {
    console.log('###', data);
    this.noticeService.printNoticeDocument(data).subscribe((doc) => {
      this.noticeService.downloadDocument(doc['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, doc.name);
      });
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
