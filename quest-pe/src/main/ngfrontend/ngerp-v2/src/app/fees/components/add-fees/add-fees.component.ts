import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { FeesDto } from '../../models/fees-dto';
import { FeesService } from '../../services/fees.service';
import { SearchService } from '../../../utils/services/search.service';
import { FeesParameter } from '../../models/feesParamter';
import { isNil } from 'lodash';
import { INTRO_CONFIG_COMPANY, INTRO_CONFIG_PIPELINE, WindowConfigService, WindowService } from 'window-lib';
import { FeesHistoryComponent } from '../fees-history/fees-history.component';
import { ADD_COMPANY_CONFIG } from '../../../utils/components/add-company/company.config';
import { AfricinvestEntity, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ADD_FEES_CONFIG, ADD_FEES_HISTORY_CONFIG } from '../../fees-config';
import { FeesState } from '../../models/fees-state';
import { TranslateService } from '@ngx-translate/core';
import { AuditComponent, CustomSearchEntityEnum } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { PipelineService } from 'src/app/pipeline/services/pipeline.service';
import { PaymentDetail } from '../../models/payment-detail';

@Component({
  selector: 'app-add-fees',
  templateUrl: './add-fees.component.html',
  styleUrls: ['./add-fees.component.css'],
})
export class AddFeesComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  deal: any;
  fees: FeesDto;
  feesParameter: FeesParameter;
  feesState: FeesState;
  componentName: any;
  searchableEntities: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.COMPANY];
  amount: number;
  sum = 0;
  dealsList: any[] = [];
  fundSuggestions: any[] = [];
  dealFunds: any[] = [];

  constructor(
    sharedService: SharedAuditService,
    private feesService: FeesService,
    public searchService: SearchService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private featureToggleService: FeatureToggleService,
    private pipelineService: PipelineService,
  ) {
    super(sharedService);
    this.fees = new FeesDto();
    this.feesParameter = new FeesParameter();
    this.feesState = new FeesState();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    if (!isNil(this.data.fees)) {
      this.fees = this.data.fees;
    }
    if (this.fees.paymentDetails.length == 0)
      this.fees.paymentDetails[this.fees.paymentDetails.length] = new PaymentDetail();
    this.calculatePaymentDetailsAmounts();
    this.setCompanyAndDeal();
    this.getParameters();
  }

  getParameters() {
    this.feesService.getFeesParameters().subscribe({
      next: (response) => {
        this.feesParameter = response;

        if (!this.data.fees) {
          this.feesParameter.classifications.forEach((classification) => {
            if (classification.defaultValue) {
              this.fees.classification = classification;
            }
          });

          this.feesParameter.subTypes.forEach((subType) => {
            if (subType.defaultValue) {
              this.fees.subType = subType;
            }
          });
        }
      },
      error: (err) => {
        console.error('Failed to fetch fees parameters:', err);
      },
    });
  }

  setCompanyAndDeal() {
    if (this.data.deal) {
      if (this.fees.fund == null) {
        this.fees.fund = this.data.deal.fund;
      }
      this.fees.company = this.data.deal.company;
      this.dealFunds.push(this.data.deal.fund);
      if (this.data.deal.cofunds != null) {
        this.dealFunds.push(...this.data.deal.cofunds);
      }
    }
  }
  searchDealFunds(event) {
    let filtered: any[] = [];
    let query = event.query;
    for (let i = 0; i < this.dealFunds.length; i++) {
      let fund = this.dealFunds[i];
      if (fund.name.toLowerCase().indexOf(query.toLowerCase()) >= 0) {
        filtered.push(fund);
      }
    }
    this.fundSuggestions = filtered;
  }

  save(invalidForm: boolean) {
    this.feesState.submitted = true;
    if (!this.validSave(invalidForm)) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.fees.paymentDetails = this.fees.paymentDetails.filter((paymentDetail) => paymentDetail.provider.name !== '');
    if (this.data.isGlobal && this.feesState.CFExist) {
      this.feesService.saveFees(this.fees).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else {
      this.feesService.saveFeesByDeal(this.data.deal.id, this.fees).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  validSave(invalidForm: boolean): boolean {
    let currencyIsValid: boolean = this.featureToggleService.isVisible('FEES.CURRENCY')
      ? !isNil(this.fees.currency)
      : true; //In case currency is not visible, then it is always valid

    let isValid = !isNil(this.fees.classification) && currencyIsValid;

    if (isValid && invalidForm) {
      isValid = false;
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
    }
    return isValid;
  }

  register() {
    let data: any = { feesId: this.fees.id, histories: this.fees.history };
    let windowConf = { ...ADD_FEES_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addFeeHistoryList;
    this.windowService
      .openWindowDeprecated(
        FeesHistoryComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_FEES_HISTORY),
      )
      .then((feesHistoryWindow) => {
        feesHistoryWindow.onDataChange.subscribe((res) => {
          this.fees.history = [];
          this.fees.history = res;
        });
      });
  }

  checkCFExistence() {
    if (!isNil(this.fees.fund) && !isNil(this.fees.company)) {
      this.feesService.checkCompanyFundExistence(this.fees.fund.id, this.fees.company.id).subscribe((res) => {
        this.feesState.CFExist = res['result'];
      });
    }
  }

  addOtherCompany() {
    let windowConf = { ...ADD_COMPANY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_COMPANY.addcompany;
    this.windowService
      .openWindowDeprecated(
        AddCompanySummaryComponent,
        {
          category: { category: 'OTHER', value: 'Other' },
          isQuickAddOtherCompany: true,
        },
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
      )
      .then((otherCompanyWindow) => {
        otherCompanyWindow.onDataChange.subscribe((company) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company had been saved successfully',
            'Success',
          );
          let entry: any = {};
          entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
          this.fees.advisor = entry;
        });
      });
  }

  cancel() {
    this.closeEvent.emit();
  }

  isVisbleFeesProvider() {
    return (
      !isNil(this.fees.amountToBeReInvoiced) &&
      (this.fees.amountToBeReInvoiced == 'YES' || this.fees.amountToBeReInvoiced == 'PARTIALLY')
    );
  }

  calculatePaymentDetailsAmounts() {
    this.sum = 0.0;
    this.fees.paymentDetails.forEach((paymentDetail) => {
      this.sum += paymentDetail.amount;
    });
  }

  addPaymentDetail() {
    this.fees.paymentDetails[this.fees.paymentDetails.length] = new PaymentDetail();
  }
  uploadFinishedEvent($event) {
    this.fees.documents.forEach((file) => {
      file.relatedTo = [];
      if (!isNil(this.data) && !isNil(this.data.relatedToEntity)) {
        if (Array.isArray(this.data.relatedToEntity)) {
          file.relatedTo = [...this.data.relatedToEntity];
        } else {
          file.relatedTo.push(this.data.relatedToEntity);
        }
      }
      if (this.data && this.data.documentSource) {
        file.documentSource = this.data.documentSource;
      }
    });
  }
}
