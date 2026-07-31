import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { SelectItem } from 'primeng/api';
import { NOTICE_TYPES } from '../../notices-config';
import { isNil } from 'lodash';
import { NoticesService } from '../../services/notices.service';
import { InvestorName } from 'src/app/investors/models/investor-name';
import { NoticePDFInfoDto } from '../../models/notice-pdf-info-dto';

@Component({
  selector: 'app-notice-pdf-data',
  templateUrl: './notice-pdf-data.component.html',
  styleUrls: ['./notice-pdf-data.component.css'],
})
export class NoticePdfDataComponent extends Window implements OnInit {
  submitted: boolean;
  type: string;
  noticeTypes: SelectItem[] = NOTICE_TYPES;
  investors: InvestorName[] = [];
  selectedInvestor: InvestorName;

  constructor(private noticeService: NoticesService) {
    super();
  }

  ngOnInit() {
    console.log(this.data);
    this.getInvestors();
  }

  getInvestors() {
    var infoDto: NoticePDFInfoDto = new NoticePDFInfoDto();
    infoDto.noticeId = this.data.notice.id;
    infoDto.issueDate = this.data.notice.issueDate;
    this.noticeService.getInvestorsByFund(this.data.fund.id, infoDto).subscribe((res) => {
      console.log(res);
      res.map((inv) => {
        this.investors.push({ ...inv.investor, totalCommitments: inv.stats.totalCommitment });
      });
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.submitted = true;
    if (isNil(this.type) || this.type.length == 0 || isNil(this.selectedInvestor)) return;
    this.dataChangeEvent.emit({ type: this.type, investor: this.selectedInvestor });
    this.closeEvent.emit();
  }
}
