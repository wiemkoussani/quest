import { Component, OnInit, Input, EventEmitter, Output } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { isUndefined, isNil } from 'lodash';
import { Financial } from 'src/app/financials/models/financial';
import { FinancialInsurance } from 'src/app/financials/models/financial-insurance';
import { FinancialService } from 'src/app/financials/services/financial.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-insurance-financial-sector',
  templateUrl: './insurance-financial-sector.component.html',
  styleUrls: ['./insurance-financial-sector.component.css'],
})
export class InsuranceFinancialSectorComponent implements OnInit {
  @Input() financial: any;
  @Input() finalValue: number;
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  data: Financial;
  banking: boolean = false;
  classic: boolean = false;
  insurance: boolean = false;

  @Input() close: EventEmitter<any>;

  currencys: SelectItem[];
  selectedCurency: String;
  financialStatus: SelectItem[];
  selectedfinancialStatus: String;
  financialTypes: SelectItem[];
  financialType: String;
  financialSector: SelectItem[];
  financials: FinancialInsurance;
  constructor(private financialService: FinancialService, private globalMessageService: GlobalMessageService) {}

  ngOnInit() {
    this.data = this.financial;
    if (this.financial.id) {
      this.financialService.getInsuranceFinacialByInsuranceId(this.financial.id).subscribe((data) => {
        this.financials = data;
      });
    } else {
      this.financials = new FinancialInsurance();
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  public saveFinancialInsurance(dealId: number, companyId: number, generalInformations: any) {
    this.setFinancialFields(generalInformations);
    if (isUndefined(generalInformations.financialId)) {
      this.checkExistenceAndSave(dealId, companyId, generalInformations);
    } else {
      this.saveFinancial(dealId, companyId);
    }
  }
  saveFinancial(dealId, companyId) {
    if (!isNil(dealId)) {
      this.financialService.saveFinancialInsuranceByDeal(dealId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
    }
    if (!isNil(companyId)) {
      this.financialService.saveFinancialInsuranceByCompany(companyId, this.financials).subscribe((res) => {
        this.financialService.sendMessage(res);
        this.close.emit();
        this.dataChangeEvent.emit();
      });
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
            this.financialService.saveFinancialInsuranceByDeal(dealId, this.financials).subscribe((res) => {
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
            this.financialService.saveFinancialInsuranceByCompany(companyId, this.financials).subscribe((res) => {
              this.financialService.sendMessage(res);
              this.close.emit();
              this.dataChangeEvent.emit();
            });
          }
        });
    }
  }
  setFinancialFields(generalInformations) {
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
}
