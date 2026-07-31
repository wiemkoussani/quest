import { Component, OnInit, Input, Output, EventEmitter } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { isUndefined, isNil } from 'lodash';
import { Financial } from 'src/app/financials/models/financial';
import { FinancialClassic } from 'src/app/financials/models/financial-classic';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-reduced-classic-financial-sector',
  templateUrl: './reduced-classic-financial-sector.component.html',
  styleUrls: ['./reduced-classic-financial-sector.component.css'],
})
export class ReducedClassicFinancialSectorComponent implements OnInit {
  @Input() financial: any;
  @Input() finalValue: number;
  @Input() close: EventEmitter<any>;
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: Financial;
  banking: boolean = false;
  classic: boolean = false;
  insurance: boolean = false;

  currencys: SelectItem[];
  selectedCurency: String;
  financialStatus: SelectItem[];
  selectedfinancialStatus: String;
  financialTypes: SelectItem[];
  financialType: String;
  financialSector: SelectItem[];
  financials: FinancialClassic;
  finalNumber: number;
  constructor(private financialService: FinancialService, private globalMessageService: GlobalMessageService) {}

  ngOnInit() {
    this.data = this.financial;

    if (this.financial.id) {
      this.financialService.getClassicFinacialByClassicId(this.financial.id).subscribe((data) => {
        this.financials = data;
      });
    } else {
      this.financials = new FinancialClassic();
    }
  }

  public sum(...args: number[]) {
    let res = 0;
    args.forEach((element) => {
      res += Number(element);
    });
    return res;
  }
  public div(a: number, b: number) {
    if (!isNaN(b) && !isNaN(a) && b != 0) return a / b;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  public saveFinancialClassic(dealId: number, companyId: number, generalInformations: any) {
    this.setFinancialFields(generalInformations);
    if (isUndefined(generalInformations.financialId)) {
      this.checkExistenceAndSave(dealId, companyId, generalInformations);
    } else {
      this.saveFinancial(dealId, companyId);
    }
  }

  checkExistenceAndSave(dealId, companyId, generalInformations) {
    if (!isNil(dealId)) {
      this.financialService
        .checkFinancialExistence(dealId, generalInformations.financialType.id, generalInformations.year.value)
        .subscribe((res) => {
          if (res['result'] == true) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Financial already exists',
              'Error',
            );
          } else {
            this.financialService.saveFinancialClassicByDeal(dealId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    } else {
      this.financialService
        .checkFinancialExistenceByCompany(
          companyId,
          generalInformations.financialType.id,
          generalInformations.year.value,
        )
        .subscribe((res) => {
          if (res['result'] == true) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Error,
              'Financial already exists',
              'Error',
            );
          } else {
            this.financialService.saveFinancialClassicByCompany(companyId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    }
  }

  setFinancialFields(generalInformations: any) {
    this.financials.id = generalInformations.financialId;
    this.financials.financialSector = generalInformations.financialSector;
    this.financials.company = this.data.company;
    this.financials.consolidated = generalInformations.consolidated;
    this.financials.currency = generalInformations.currency;
    this.financials.entryOrExit = generalInformations.entryOrExit;
    this.financials.financialStatus = generalInformations.financialStatus;
    this.financials.financialType = generalInformations.financialType;
    this.financials.year = generalInformations.year.value;
    this.financials.comment = generalInformations.comment;
    this.financials.documents = generalInformations.documents;
  }

  saveFinancial(dealId, companyId) {
    if (!isNil(dealId)) {
      this.financialService.saveFinancialClassicByDeal(dealId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
    if (!isNil(companyId)) {
      this.financialService.saveFinancialClassicByCompany(companyId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
  }
}
