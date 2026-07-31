import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { isNil } from 'lodash';
import { DealShortcut } from 'src/app/pipeline/models/deal-shortcut';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { DealCheckDto } from 'models-lib';
import { AboutTheCompanyService } from '../../../../services/about-the-company.service';
import { noop } from 'rxjs';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { DealLifeCycleService } from 'src/app/pipeline/services/deal-life-cycle.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { ActiveFundsService } from 'src/app/fund/services/active-funds.service';

@Component({
  selector: 'app-deal-overview-indicators-dialog',
  templateUrl: './deal-overview-indicators-dialog.component.html',
  styleUrls: ['./deal-overview-indicators-dialog.component.css'],
})
export class DealOverviewIndicatorsDialogComponent extends AuditComponent implements OnInit {
  dealShortcut: DealShortcut = new DealShortcut();
  parameters: OverviewParameters = new OverviewParameters();
  @Input() submitted: boolean;
  @Input() data;
  isDuplicateCombination: boolean = false;
  dealCheckDto: DealCheckDto = new DealCheckDto();
  firstInvId: number;
  secondInvId: number;
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  delegations: any[] = [];
  governorates: any[] = [];
  requiredFund: boolean = false;
  investmentEntitiesEqual: boolean = false;
  fundList: any[];

  constructor(
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private overviewService: DealCompanyOverviewService,
    private aboutCompanyService: AboutTheCompanyService,
    public featureToggleService: FeatureToggleService,
    private dealLifeCycleService: DealLifeCycleService,
    private parameterStorageService: ParameterStorageService,
    private fundService: ActiveFundsService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.dealShortcut = Object.assign(new DealShortcut(), this.data.deal);
    this.getParameters();
    this.getDealData();
    this.verifyIfFundIsRequired();
    this.getFundList();
  }

  getFundList() {
    this.fundService.getFundList().subscribe((res) => {
      this.fundList = res;
    });
  }

  getDealData() {
    !isNil(this.data.deal.firstInvestmentEntity) && !isNil(this.data.deal.firstInvestmentEntity.investmentEntity)
      ? (this.firstInvId = this.data.deal.firstInvestmentEntity?.investmentEntity?.id)
      : noop();
    !isNil(this.data.deal.secondInvestmentEntity) && !isNil(this.data.deal.secondInvestmentEntity.investmentEntity)
      ? (this.secondInvId = this.data.deal.secondInvestmentEntity?.investmentEntity?.id)
      : noop();
    this.overviewFieldsState = this.data.config;
  }

  isCoInvestedDeal() {
    return this.data.deal?.coInvestmentEntities?.length > 0;
  }

  getParameters() {
    let res = this.parameterStorageService.dealOverviewParameters;
    this.parameters.africinvestSectors = res['africinvestSectors'];
    this.parameters.countryHQ = this.getCountryHQ(res['countries']);
    this.parameters.investmentEntities = res.funds;
    this.parameters.subStatus = res['subStatus'];
    this.parameters.hotDeal = res['hotDeal'];
    this.parameters.investmentTypesEkuity = res['investmentTypeEkuity'];
    this.parameters.sectors = res['sectors'];
  }

  getCountryHQ(countries: any): any[] {
    let cntryHq: any[] = [];
    countries.map((region) => {
      if (region.active) {
        if (region.subRegions.length != 0) {
          region.subRegions.map((subRegion) => {
            if (subRegion.active) {
              if (subRegion.countries.length != 0) {
                subRegion.countries.map((country) => {
                  if (country.active) {
                    if (!isNil(this.data.deal.country) && this.dealShortcut.country['id'] == country.id)
                      this.getGovernorate(country);
                    cntryHq.push(country);
                  }
                });
              }
              let subCopy: any = { ...subRegion };
              delete subCopy.countries;
              cntryHq.push(subCopy);
            }
          });
        }
        let aux: any = { ...region };
        delete aux.subRegions;
        cntryHq.push(aux);
      }
    });
    cntryHq = this.sortByPropertyName(cntryHq, 'name');
    return cntryHq;
  }

  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.trim().localeCompare(bValue.trim());
      }

      return 0;
    });
  }

  getGovernorate(country) {
    console.log(country);
    this.governorates = country.governorates;
  }

  getDelegation(governorate) {
    console.log(governorate.delegations);
    this.delegations = governorate.delegations;
  }
  validSave(): boolean {
    let isValid: boolean = true;
    if (this.overviewFieldsState['investmentEntity'].mandatory) {
      if (!this.isCoInvestedDeal()) {
        isValid = this.dealShortcut.firstInvestmentEntity.investmentEntity != null;
      } else {
        isValid = this.dealShortcut.firstInvestmentEntity.investmentEntity != null;
      }
    }
    if (this.isCoInvestedDeal()) isValid = isValid && !this.investmentEntitiesEqual;
    isValid = isValid && !this.isDuplicateCombination;
    let fieldsProperty = ['hotDeal', 'subStatus', 'country', 'africinvestSector'];
    fieldsProperty.map((field) => {
      if (this.overviewFieldsState[field].displayed && this.overviewFieldsState[field].mandatory) {
        isValid = isValid && !isNil(this.dealShortcut[field]);
      }
    });
    // if (this.overviewFieldsState['countryRegion'].displayed && this.overviewFieldsState['countryRegion'].mandatory)
    //   isValid = isValid && !isNil(this.dealShortcut.country);
    if (
      this.overviewFieldsState['screeningMemoLink'].displayed &&
      this.overviewFieldsState['screeningMemoLink'].mandatory
    )
      isValid = isValid && this.dealShortcut['screeningMemoLink'].length > 0;
    return isValid && !this.requiredFund;
  }

  async getOverview() {
    await this.verifyNameExistence();
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (await this.verifyRequiredFund()) {
      return;
    }
    this.dealShortcut.screeningMemoLink =
      this.dealShortcut.screeningMemoLink != null && this.dealShortcut.screeningMemoLink.length != 0
        ? this.dealShortcut.screeningMemoLink.startsWith('http://') ||
          this.dealShortcut.screeningMemoLink.startsWith('https://')
          ? this.dealShortcut.screeningMemoLink
          : `http://${this.dealShortcut.screeningMemoLink}`
        : null;

    return this.dealShortcut;
    /*this.overviewService.saveOverviewIndicators().subscribe(
      (res) => {
        this.dataChangeEvent.emit(this.dealShortcut);
        this.closeEvent.emit();
      }
    );*/
  }

  cancel() {
    this.closeEvent.emit();
  }

  async verifyRequiredFund(): Promise<boolean> {
    this.requiredFund = await this.dealLifeCycleService.checkDealFundNeed(this.dealShortcut.id).toPromise();
    return (
      !this.isCoInvestedDeal() && this.requiredFund && this.dealShortcut.firstInvestmentEntity.investmentEntity == null
    );
  }

  async verifyNameExistence() {
    this.requiredFund = false;
    this.investmentEntitiesEqual = this.isCoInvestedDeal()
      ? this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id ===
        this.data.deal.secondInvestmentEntity?.investmentEntity?.id
      : false;
    this.isCoInvestedDeal() ? await this.checkCoInvDealExistence() : await this.checkInitInvDealExistence();
  }

  async checkCoInvDealExistence() {
    this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id === this.firstInvId &&
    this.data.deal.secondInvestmentEntity?.investmentEntity?.id == this.secondInvId
      ? (this.isDuplicateCombination = false)
      : await this.checkDuplicateCoInvDeal();
  }

  async checkInitInvDealExistence() {
    this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id === this.firstInvId
      ? (this.isDuplicateCombination = false)
      : await this.checkDuplicateDeal();
  }

  async checkDuplicateCoInvDeal() {
    this.dealCheckDto.name = this.data.company.name;
    this.dealCheckDto.shortName = this.data.company.shortName;
    this.dealCheckDto.firstInvestmentId =
      this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id == this.firstInvId
        ? null
        : this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id;
    this.dealCheckDto.coInvestmentIds = this.dealShortcut.coInvestmentEntities.map(
      (investment) => investment.investmentEntity.id,
    );
    this.dealCheckDto.isCoInvestment = this.isCoInvestedDeal();
    let res = await this.aboutCompanyService.checkDealNameExistence(this.dealCheckDto).toPromise();
    this.isDuplicateCombination = res['result'];
    /*this.aboutCompanyService.checkDealNameExistence(this.dealCheckDto).subscribe(res => {
      this.isDuplicateCombination = res['result'];
    });*/
  }

  async checkDuplicateDeal() {
    this.dealCheckDto.name = this.data.company.name;
    this.dealCheckDto.shortName = this.data.company.shortName;
    this.dealCheckDto.firstInvestmentId = this.dealShortcut.firstInvestmentEntity?.investmentEntity?.id;
    this.dealCheckDto.coInvestmentIds = this.dealShortcut.coInvestmentEntities.map(
      (investment) => investment.investmentEntity.id,
    );
    this.dealCheckDto.isCoInvestment = this.isCoInvestedDeal();
    let res = await this.aboutCompanyService.checkDealNameExistence(this.dealCheckDto).toPromise();
    this.isDuplicateCombination = res['result'];
    /*this.aboutCompanyService.checkDealNameExistence(this.dealCheckDto).subscribe(res => {
      this.isDuplicateCombination = res['result'];
    });*/
  }

  invEntityHasRequiredAttribute(): boolean {
    return (
      this.dealShortcut.investmentType != null &&
      ['COINV', 'FOLLOWONINV'].includes(this.dealShortcut.investmentType.investmentType)
    );
  }

  verifyIfFundIsRequired() {
    this.dealLifeCycleService.checkDealFundNeed(this.dealShortcut.id).subscribe((res) => {
      this.requiredFund = res;
    });
  }
}
