import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { Window } from 'window-lib';
import { NoticePDFData } from 'src/app/notices/models/notice-pdf-data';
import { MONTH_BY_ORDER } from 'src/app/notices/notices-config';
import { MissionService } from 'src/app/mission-request/services/mission.service';
import { saveAs } from 'file-saver';
import { CategorySums } from 'src/app/mission-request/models/Mission';
import { CurrencyConversionRates } from 'src/app/mission-request/models/Budget';
import { DatePipe } from '@angular/common';

@Component({
  selector: 'app-notice-distribution-pdf',
  templateUrl: './mission-expense-report.component.html',
  styleUrls: ['./mission-expense-report.component.css'],
})
export class MissionExpenseReportComponent extends Window implements OnInit {
  @ViewChild('content', { static: false }) el!: ElementRef;
  pdfData: NoticePDFData = new NoticePDFData();
  monthByOrder: Map<number, string> = MONTH_BY_ORDER;
  infoSet: boolean;
  capitallCallPurposeSet: boolean;
  signaturesIssuedBy: string;
  statsSet: boolean;
  expenses: any;
  categorySums: CategorySums = {};
  categories: any[];
  currentDate: string;

  constructor(private missionService: MissionService, private datePipe: DatePipe) {
    super();
    this.currentDate = this.datePipe.transform(new Date(), 'dd/MM/yyyy');
  }

  async ngOnInit() {
    this.getGroupedExpenses();
    this.expenses = this.data.expensesDto.filter((expense) => expense.status == 'ACCEPTED');
  }
  getGroupedExpenses() {
    this.missionService.getGroupedExpenseByMissionId(this.data.id).subscribe(
      (data) => {
        this.categories = data;
      },
      (error) => {
        console.error('Error fetching expenses:', error);
      },
    );
  }
  sumByCategory(category, values) {
    let sum = 0;
    for (const value of values) {
      const currency = value.currency.name;
      const conversionRate = CurrencyConversionRates[currency];
      sum += value.cost * conversionRate;
    }
    this.categorySums[category] = Number(sum.toFixed(2));
    const roundedSum = Number(sum.toFixed(2)); // 2 decimal places

    return roundedSum;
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
    this.missionService.printMissionExpensesDocument(this.data.id).subscribe((doc) => {
      this.missionService.downloadDocument(doc['id']).subscribe((res) => {
        const data = new Blob([res], { type: 'application/octet-stream' });
        saveAs(data, doc.name);
      });
    });
  }
}
