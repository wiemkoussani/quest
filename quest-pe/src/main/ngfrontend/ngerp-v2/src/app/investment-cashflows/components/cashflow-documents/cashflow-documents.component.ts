import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { saveAs } from 'file-saver';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { InvestmentCashflowsService } from '../../services/investment-cashflows.service';

@Component({
  selector: 'app-cashflow-documents',
  templateUrl: './cashflow-documents.component.html',
  styleUrls: ['./cashflow-documents.component.css'],
  providers: [InvestmentCashflowsService],
})
export class CashflowDocumentsComponent extends Window implements OnInit {
  documents: any[] = [];

  constructor(
    private cashflowsService: InvestmentCashflowsService,
    private globalMessageService: GlobalMessageService,
  ) {
    super();
  }

  ngOnInit() {
    this.documents = [...this.data.documents];
  }

  downloadDocument(doc) {
    this.cashflowsService.downloadFile(doc.id).subscribe((res) => {
      const data = new Blob([res], { type: 'application/octet-stream' });
      saveAs(data, doc.name);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        '`Document had been downloaded`',
        'Success',
      );
    });
  }
}
