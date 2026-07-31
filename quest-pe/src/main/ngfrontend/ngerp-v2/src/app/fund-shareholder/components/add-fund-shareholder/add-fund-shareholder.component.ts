import { Component, OnInit, Input, Output, EventEmitter, ElementRef, Renderer2 } from '@angular/core';
import { FundShareholding } from '../../models/fund-shareholding';
import { FundShareholderService } from '../../services/fund-shareholder.service';
import { isNil } from 'lodash';
import { InvestorParameters } from '../../models/investor-parameters';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { ConfirmationDialogService } from 'window-lib';
import { FundShareholdingTypeEnum } from '../../enumerations/FundShareholdingTypeEnum';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-add-fund-shareholder',
  templateUrl: './add-fund-shareholder.component.html',
  styleUrls: ['./add-fund-shareholder.component.css'],
})
export class AddFundShareholderComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  shareholder: FundShareholding;
  investorParameters: InvestorParameters;
  investorVehicleParameters: any[];

  submitted: boolean;
  emptyCommitment: boolean = false;
  maxDate: Date | undefined;
  fundShareholdingOptions = [];

  fundShareholdingType: any;
  translateItems: any;
  constructor(
    private confirmationDialogService: ConfirmationDialogService,
    private shareholderService: FundShareholderService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
    this.investorParameters = new InvestorParameters();
    this.shareholder = new FundShareholding();
  }

  initFundShareholdingOptions() {
    this.fundShareholdingOptions = [
      {
        value: FundShareholdingTypeEnum.EQUITY,
        label: this.translateItems.FUND.SHAREHOLDER.TYPE.EQUITY,
      },
      {
        value: FundShareholdingTypeEnum.DEBT,
        label: this.translateItems.FUND.SHAREHOLDER.TYPE.DEBT,
      },
    ];
  }

  ngOnInit() {
    this.translateService
      .get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL', 'REQUIRED'])
      .subscribe((res) => {
        this.translateItems = res;
      });
    this.initFundShareholdingOptions();
    this.initializeFundShareholder();
    this.initializeMaxSubscriptionDate();
    this.getParameters();
  }
  initializeMaxSubscriptionDate() {
    this.maxDate = new Date();
  }
  initializeFundShareholder() {
    if (!isNil(this.data.shareholding)) {
      this.shareholder = this.data.shareholding;
    } else {
      this.shareholder = isNil(this.data.shareholder) ? new FundShareholding() : this.data.shareholder;
      if (!isNil(this.data.shareholder) && !isNil(this.data.shareholder.fundShareholdingType)) {
        if (this.data.shareholder.fundShareholdingType === 'DEBT') {
          this.fundShareholdingType = {
            value: FundShareholdingTypeEnum.DEBT,
            label: this.translateItems.FUND.SHAREHOLDER.TYPE.DEBT,
          };
        } else {
          this.fundShareholdingType = {
            value: FundShareholdingTypeEnum.EQUITY,
            label: this.translateItems.FUND.SHAREHOLDER.TYPE.EQUITY,
          };
        }
      }
    }
    this.shareholder.fund = this.data.fund;
  }

  getParameters() {
    this.shareholderService.getParameters().subscribe((res) => {
      this.investorParameters.investors = res['investors'];
      // this.investorParameters.investors.map(inv => {
      //   this.investorParameters.investorList.push(inv.investor);
      // });
      this.investorParameters.closingTypes = res['closingType'];
      this.selectDefaultValues();
      if (!isNil(this.shareholder.id)) {
        // this.setInvestorAndVehicle();
        this.shareholder.commitment = this.shareholder.commitment != null ? this.shareholder.commitment : 0;
      }
    });
  }

  selectDefaultValues() {
    if (isNil(this.shareholder.id)) {
      this.investorParameters.closingTypes.forEach((closingType: any) => {
        if (closingType.defaultValue) {
          this.shareholder.closingType = closingType;
        }
      });
    }
  }

  onClear(field: string) {
    switch (field) {
      case 'Investor': {
        this.shareholder.investorEntity = null;
        this.investorParameters.vehicles = [];
        break;
      }
      case 'ClosingType': {
        this.shareholder.closingType = null;
        break;
      }
      case 'Vehicle': {
        this.shareholder.investorEntity = null;
        break;
      }
      case 'fundShareholdingType': {
        this.shareholder.fundShareholdingType = null;
        break;
      }
    }
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  validSave(): boolean {
    return (
      !isNil(this.shareholder.closingDate) &&
      !isNil(this.shareholder.closingType) &&
      !isNil(this.shareholder.investorEntity) &&
      !isNil(this.shareholder.commitment) &&
      this.isfundShareholdingRequiredFti()
    );
  }
  isfundShareholdingRequiredFti() {
    return (
      (this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES') && !isNil(this.shareholder.fundShareholdingType)) ||
      this.featureToggleService.isApplicable('GRANTS_ACTIVE.NO')
    );
  }
  onSelect(event: any) {
    if (event.value === FundShareholdingTypeEnum.DEBT) {
      this.shareholder.fundShareholdingType = FundShareholdingTypeEnum.DEBT;
    } else {
      this.shareholder.fundShareholdingType = FundShareholdingTypeEnum.EQUITY;
    }
  }
  saveShareholder() {
    this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES') ? (this.submitted = true) : (this.submitted = false);
    if (!this.validSave()) {
      return;
    }
    if (this.shareholder.commitment > 0) {
      this.shareholderService.saveShareholder(this.shareholder).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    } else this.confirmationDialogService.displayAlertModal('Shareholder commitment should be different than 0');
  }

  cancel() {
    this.closeEvent.emit();
  }
}
