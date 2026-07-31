import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { Window } from 'window-lib';
import { NoticePDFData } from 'src/app/notices/models/notice-pdf-data';
import { MONTH_BY_ORDER } from 'src/app/notices/notices-config';
import { NoticesService } from 'src/app/notices/services/notices.service';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { saveAs } from 'file-saver';
import { CategorySums } from 'src/app/mission-request/models/Mission';
import { CurrencyConversionRates } from 'src/app/mission-request/models/Budget';

@Component({
  selector: 'app-mission-report-pdf',
  templateUrl: './mission-report-pdf.component.html',
  styleUrls: ['./mission-report-pdf.component.css'],
})
export class MissionReportPdfComponent extends Window implements OnInit {
  @ViewChild('content', { static: false }) el!: ElementRef;
  pdfData: NoticePDFData = new NoticePDFData();
  monthByOrder: Map<number, string> = MONTH_BY_ORDER;
  infoSet: boolean;
  capitallCallPurposeSet: boolean;
  signaturesIssuedBy: string;
  statsSet: boolean;
  expenses: any;
  budget: any;
  categorySums: CategorySums = {};
  categories: any[];

  constructor(private noticeService: NoticesService, private missionService: MissionService) {
    super();
  }

  async ngOnInit() {
    this.getGroupedExpenses();
    this.expenses = this.data.expensesDto;
    this.budget = this.data.budget;
  }
  calculateSumExpensesInEuro() {
    let sumInEuro = 0;
    let acceptedExpenses = this.expenses.filter((exp) => exp.status == 'ACCEPTED');
    for (const expense of acceptedExpenses) {
      const currency = expense.currency.name;
      const conversionRate = CurrencyConversionRates[currency];

      if (conversionRate) {
        sumInEuro += expense.cost * conversionRate;
      } else {
        console.warn(`Conversion rate for currency ${currency} not found.`);
      }
    }

    return parseFloat(sumInEuro.toFixed(3));
  }
  calculateSumBudgetInEuro() {
    let sumInEuro = 0;
    for (const budget of this.budget) {
      const currency = budget.currency.name;
      const conversionRate = CurrencyConversionRates[currency];

      if (conversionRate) {
        sumInEuro += budget.value * conversionRate;
      } else {
        console.warn(`Conversion rate for currency ${currency} not found.`);
      }
    }

    return parseFloat(sumInEuro.toFixed(3));
  }
  getGroupedExpenses() {
    this.missionService.getGroupedExpenseByMissionId(this.data.id).subscribe(
      (data) => {
        this.categories = data;
        console.log(this.categories);
      },
      (error) => {
        console.error('Error fetching expenses:', error);
      },
    );
  }
  calculateTotal(): number {
    let total = 0;

    for (const category in this.categorySums) {
      if (this.categorySums.hasOwnProperty(category)) {
        total += this.categorySums[category];
      }
    }

    return total;
  }

  cancel() {
    this.closeEvent.emit();
  }
  printMissionDocument() {
    this.missionService.printMissionDocument(this.data.id).subscribe((doc) => {
      this.missionService.downloadDocument(doc['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, doc.name);
      });
    });
  }
}
