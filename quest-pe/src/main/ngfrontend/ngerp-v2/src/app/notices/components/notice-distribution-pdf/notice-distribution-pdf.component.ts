import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { MONTH_BY_ORDER } from '../../notices-config';
import { NoticePDFData } from '../../models/notice-pdf-data';
import { DrawdownSubTypeRecord } from '../../models/drawdown-sub-type-record';
import { Notice } from '../../models/notice';
import { investorContribution } from '../../models/investor-contribution';
import { NoticePDFInfoDto } from '../../models/notice-pdf-info-dto';
import { NoticesService } from '../../services/notices.service';
import { saveAs } from 'file-saver';
import { NumberFormatPipe } from 'utils-lib';

@Component({
  selector: 'app-notice-distribution-pdf',
  templateUrl: './notice-distribution-pdf.component.html',
  styleUrls: ['./notice-distribution-pdf.component.css'],
})
export class NoticeDistributionPdfComponent extends Window implements OnInit {
  pdfData: NoticePDFData = new NoticePDFData();
  monthByOrder: Map<number, string> = MONTH_BY_ORDER;
  infoSet: boolean;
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
    this.pdfData.distributions.label = 'Total Distribution';
    this.pdfData.afterPurpose =
      'The proceeds of the Capital Contribution requested under this Drawdown Notice are not in reimbursement of, or to be used for, expenditures in the territories of any country which is not a member of the World Bank or for goods produced in or services supplied from any such country.';
    this.pdfData.purpose = this.data.notice.purpose;
    this.pdfData.issueDate = this.data.notice.issueDate;
    await this.initializeRcords().then(() => {
      this.extractContributionsFromNotice(this.data.notice);
    });
    this.getBreakDownCapitalCallStats();
    this.setConfigRelatedSections();
  }

  async initializeRcords() {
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
      .filter((dist) => dist.type == 'DISTRIBUTION')
      .map((distribution) => {
        distribution.drawdownSubTypeList.map((subType) => {
          var row: investorContribution = new investorContribution();
          row.label = subType.label;
          row.totalAmount = Math.abs(subType.amount);
          row.shareInEuro = Math.abs(subType.recordByInvestor.get(String(this.data.preData.investor.id)).amount);
          row.sharePercentage = subType.recordByInvestor.get(String(this.data.preData.investor.id)).amountPercentage;
          this.pdfData.distributions.subContributions.push(row);
          this.pdfData.distributions.totalAmount += row.totalAmount;
          this.pdfData.distributions.shareInEuro += row.shareInEuro;
        });
      });
    this.pdfData.distributions.sharePercentage =
      this.pdfData.distributions.totalAmount != 0
        ? (this.pdfData.distributions.shareInEuro * 100) / this.pdfData.distributions.totalAmount
        : 0;
    this.pdfData.purposeOpening = `Total amount to be distributed is ${this.numberFormatPipe.transform(
      this.pdfData.distributions.shareInEuro,
    )} for the purpose of:`;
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
      this.pdfData.investorsCommitmentAsPercentageOfAggregateFundCommitments = res.commitmentPercentage;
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
      this.infoSet = true;
    });
  }

  save() {
    this.printNoticeDocument(this.pdfData);
  }

  printNoticeDocument(data) {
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
