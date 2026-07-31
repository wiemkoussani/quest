import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import {
  CompanyKeyDate,
  OverviewFieldsConfigurationsMap,
  OverviewMainterms,
  EntityEnum,
  NotificationTypeEnum,
  NotificationStatusEnum,
} from 'models-lib';
import { CompanySize } from '../../../../../models/overview/company-size';
import { DealInfo } from '../../../../../models/overview/deal-info';
import { Multiples } from '../../../../../models/overview/multiples';
import { OverviewFieldsState } from '../../../../../models/overview-fields-state';
import { CashInOut } from '../../../../../models/overview/cash-in-out';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../../../../../utils/services/feature-toggle.service';
import { OverviewService } from '../../../../../services/overview.service';
import { MainInformations } from '../../../../../models/overview/main-informations';
import { CompanyProfile } from '../../../../../models/overview/company-profile';
import { noop } from 'rxjs';
import { OverviewParameters } from '../../../../../models/overview-parameters';
import { DealCompanyOverviewService } from '../../../../../services/deal-company-overview.service';
import { isNumeric } from 'jquery';
import { CONFIG } from '../../../../../../../environments/overviewFieldsConfig';
import { GlobalMessageService } from '../../../../../../utils/services/global-message.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { Util } from 'window-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-overview-fields-util',
  templateUrl: './overview-fields-util.component.html',
  styleUrls: ['./overview-fields-util.component.css'],
})
export class OverviewFieldsUtilComponent extends AuditComponent implements OnInit {
  overviewMainTerms: OverviewMainterms = new OverviewMainterms();
  invalidOverviewMainTermsSave: boolean = false;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  isCoInvestedDeal: boolean;
  companySize: CompanySize = new CompanySize();
  dealInfo: DealInfo = new DealInfo();
  multiples: Multiples = new Multiples();
  invalidMultiplesSave: boolean = false;
  invalidDealInfoSave: boolean = false;

  isCompanyProfile: boolean = false;
  isMainInformtions: boolean = false;
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  submitted: boolean;
  dealId: number;
  companyId: number;
  regex = new RegExp(' ', 'g');
  enabledFieldsMap = new Map([
    ['interestedLPs', 'EDIT_DEAL_COMPANY_OVERVIEW.INTERESTED_LPS'],
    ['sourceType', 'EDIT_DEAL_COMPANY_OVERVIEW.SOURCE_TYPE'],
  ]);
  cashInOut: CashInOut = new CashInOut();
  mainInformations: MainInformations = new MainInformations();
  companyProfile: CompanyProfile = new CompanyProfile();
  companyLogo: any[] = [];
  invalidCompanyProfileSave: any = {
    invalidFRCompanyDescription: false,
    validSectorsPer: true,
    isDuplicateShortName: false,
  };
  companyKeyDates: CompanyKeyDate[] = [];

  parameters: OverviewParameters = new OverviewParameters();
  overviewFieldsKeysConfiguration: Map<string, string>;
  configurableKeyDatesFieldsMap = new Map<String, any>();
  companyProfileKeys: any = {};

  fieldSetsWithRelatedFields: any = {};

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public overviewService: OverviewService,
    public dealOverviewService: DealCompanyOverviewService,
    public parameterStorageService: ParameterStorageService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
  ) {
    super(sharedService);
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  ngOnInit(): void {}

  extractData() {
    this.cashInOut = Util.copy(this.data.cashInOut);
    this.dealId = this.data.dealId;
    this.companyId = this.data.companyId;
    this.overviewFieldsState = this.data.overviewFieldsState;
    this.dealInfo = Util.copy(this.data.dealInfo);
    this.companySize = Util.copy(this.data.companySize);
    this.multiples = Util.copy(this.data.multiples);
    this.mainInformations = Util.copy(this.data.mainInformations);
    this.isCoInvestedDeal = this.data.isCoInvestedDeal;
    this.overviewMainTerms = Util.copy(this.data.overviewMainTerms);
    this.companyProfile = Util.copy(this.data.companyProfile);
    this.companyProfile?.companyLogo != null ? this.companyLogo.push(this.companyProfile.companyLogo) : noop();
  }
  getDealInfoParameters() {
    this.dealOverviewService
      .getDealInfoParameters()
      .toPromise()
      .then((res) => {
        this.parameters.sourceTypes = res['sourceTypes'];
        this.parameters.users = res['aiUsers'];
        this.parameters.operationTypes = res['operationTypes'];
        this.parameters.spvs = res['spvs'];
        console.log(this.parameters);
      });
  }
  getParameters() {
    let res = this.parameterStorageService.dealOverviewParameters;
    this.parameters.currencies = res['currencies'];
    this.parameters.users = res['aiUsers'];
    this.parameters.investmentRange = res['investmentRange'];
    this.parameters.OfficesInCharge = res['offices'];
    this.parameters.businessModelType = res['businessModelType'];
    this.parameters.legalForms = res['legalForms'];
    this.parameters.financialSectors = res['investmefinancialSectorsntRange'];
    this.parameters.monitoringCategories = res['monitoringCategories'];
    this.parameters.countryHQ = this.getCountryHQ(res['countries']);
    this.parameters.sectors = res['sectors'];
    this.parameters.OfficesInCharge = res['offices'];
    this.updateSector();
    this.getDealInfoParameters();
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
                    cntryHq.push(country);
                  }
                });
              }
            }
          });
        }
      }
    });
    return cntryHq;
  }
  updateSector() {
    let sector: any[] = [];
    let groupIndustry: any[] = [];
    let industry: any[] = [];
    let subIndustry: any[] = [];
    this.parameters.sectors.forEach((element) => {
      if (this.companyProfile.sector.find((el) => el.id == element.id)) {
        sector.push(element);
        if (element.groupIdustries != undefined) {
          element.groupIdustries.forEach((child) => {
            if (this.companyProfile.groupIndustry.find((el) => el.id == child.id)) {
              groupIndustry.push(child);
            }
            child.industries.forEach((indus) => {
              if (this.companyProfile.industry.find((el) => el.id == indus.id)) {
                industry.push(indus);
              }
              indus.subIdustries.forEach((subIndusty) => {
                if (this.companyProfile.subIndustry.find((el) => el.id == subIndusty.id)) {
                  subIndustry.push(subIndusty);
                }
              });
            });
          });
        }
      }
    });
    this.companyProfile.sector = sector;
    this.companyProfile.groupIndustry = groupIndustry;
    this.companyProfile.industry = industry;
    this.companyProfile.subIndustry = subIndustry;
  }
  updateOverviewMainTerms(event) {
    this.overviewMainTerms = event;
  }
  updateCompanySize(event) {
    this.companySize = event;
  }

  updateMultiples(event) {
    this.multiples = event;
  }

  updateDealInfo(event) {
    this.dealInfo = event;
  }
  updateCashInOut(event) {
    this.cashInOut = event;
  }
  updateMainInformations(event) {
    this.mainInformations = event;
  }
  updateCompanyProfile(event) {
    this.companyProfile = event;
  }
  isMandatoryField(field: string): boolean {
    let isVisible: any;
    if (this.overviewFieldsState[field] != undefined && this.overviewFieldsState[field].visibilityKey == null) {
      isVisible = true;
    } else {
      isVisible =
        this.overviewFieldsState[field] == undefined
          ? false
          : this.featureToggleService.isVisible(this.overviewFieldsState[field].visibilityKey);
    }
    return isVisible && this.overviewFieldsState[field].displayed && this.overviewFieldsState[field].mandatory;
  }

  saveDealOverview() {
    if (!this.validateAllSections()) return;
    this.saveAllSections();
  }
  /********** Deal Other Info**************/

  validateDealInfo = () => {
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    let isValid: boolean = true;
    let singleFieldsProperty = ['operationType', 'spv'];
    let multiplesfieldsProperty = ['sellers', 'interestedLPs', 'dealSources'];
    singleFieldsProperty.map((field) => {
      if (
        (this.enabledFieldsMap.has(field) && this.featureToggleService.isVisible(this.enabledFieldsMap.get(field))) ||
        !this.enabledFieldsMap.has(field)
      ) {
        if (
          this.overviewFieldsState[field].displayed &&
          this.overviewFieldsState[field].mandatory &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValid = isValid && !(this.dealInfo[field] === null || this.dealInfo[field] === undefined);
        }
      }
    });
    console.log(isValid);
    multiplesfieldsProperty.map((field) => {
      console.log(field);
      console.log(this.overviewFieldsKeysConfiguration);
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      )
        isValid = isValid && this.dealInfo[field].length > 0;
    });
    console.log(this.data.keys);
    if (
      this.overviewFieldsState.allocationCriteria.mandatory &&
      keys['allocationCriteria'] &&
      (this.dealInfo.allocationCriteria == null || this.dealInfo.allocationCriteria == '')
    )
      isValid = false;
    if (
      this.overviewFieldsState.singleOrMultiCountryInvestment.mandatory &&
      keys['singleInvestment'] &&
      this.dealInfo.singleCountryInvest == null
    )
      isValid = false;
    console.log('deal info ', isValid);
    return isValid;
  };
  /***** Company size******/

  validateCompanySize() {
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    console.log(this.companySize);
    let isValid: boolean = true;
    Object.getOwnPropertyNames(this.companySize).map((field) => {
      let property = field;
      if (['asOfYear', 'asOfDate'].includes(field))
        property = this.featureToggleService.isVisible('EDIT_DEAL_COMPANY_OVERVIEW.AS_OF_DATE')
          ? 'asOfDate'
          : 'asOfYear';
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValid = isValid && this.companySize[property] != null;
        console.log('company size ', JSON.stringify({ isvalid: isValid }));
      }
    });
    console.log('company size ', isValid);

    return isValid;
  }
  /**** save main terms  ****/

  validateForm(): boolean {
    return this.data.isSummaryLegalTerms ? this.validateSummaryLegalTerms() : this.validateMainTerms();
  }

  validateSummaryLegalTerms() {
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    let isValid: boolean = true;
    let fieldsProperty = ['shareholdersAgr', 'loanAgr'];
    fieldsProperty.map((field) => {
      if (
        this.isMainTermsMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      )
        isValid = isValid && !isNil(this.overviewMainTerms[field]) && this.overviewMainTerms[field].length > 0;
    });
    console.log('summary legal terms ', isValid);

    return isValid;
  }

  validateMainTerms() {
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    let isValid: boolean = true;
    let fieldsProperty = [
      'businessDescription',
      'soughtTransaction',
      'descriptionApprovedTransaction',
      'investmentThesis',
      'impactThesis',
      'sourcingContext',
      'useOfFunds',
      'identifiedRisk',
      'shareholdingText',
      'kpis',
      'keyStakeholders',
    ];
    fieldsProperty.map((field) => {
      if (
        this.isMainTermsMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      )
        isValid = isValid && !isNil(this.overviewMainTerms[field]) && this.overviewMainTerms[field].length > 0;
    });
    // if(this.isManTermsWindow)
    // isValid = isValid && this.validateDynamicMainTerms();
    console.log('main terms ', isValid);

    return isValid;
  }

  private isMainTermsMandatoryField(field: string) {
    let isVisible =
      this.overviewFieldsState[field] != undefined && this.overviewFieldsState[field].visibilityKey == null
        ? true
        : this.featureToggleService.isVisible(this.overviewFieldsState[field].visibilityKey);
    return isVisible && this.overviewFieldsState[field].displayed && this.overviewFieldsState[field].mandatory;
  }

  validateDynamicMainTerms() {
    let isValid: boolean = true;
    this.overviewMainTerms.mainTerms.map((mainTerm) => {
      if (
        mainTerm.mainTermParameter.active &&
        this.isMainTermsMandatoryField(mainTerm.mainTermParameter.value.replace(this.regex, ''))
      )
        isValid = isValid && !isNil(mainTerm.value) && mainTerm.value.length > 0;
    });
    return isValid;
  }
  /*** Multiples method ***********/
  validateMultiplesSave() {
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    let isValid: boolean = true;
    Object?.getOwnPropertyNames(this.multiples).map((field) => {
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValid = isValid && this.multiples[field] != null && this.checkTextPropertyMultiples(field);
      }
    });
    return isValid;
  }
  checkTextPropertyMultiples(field) {
    return this.multiples[field].length != undefined ? this.multiples[field].length > 0 : true;
  }
  /*********Cash in out methods ********/
  validCashInOutSave() {
    let isValid: boolean = true;
    let overviewFieldToProperty: Map<string, string> = new Map<string, string>([
      ['cashIn', 'cashInAmount'],
      ['cashOut', 'cashOutAmount'],
    ]);
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    Object.getOwnPropertyNames(this.cashInOut).map((field) => {
      let property = overviewFieldToProperty.get(field) != null ? overviewFieldToProperty.get(field) : field;
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValid = isValid && this.cashInOut[property] != null && this.checkTextPropertyCashInOut(property);
      }
    });
    console.log('cash in out ', isValid);
    return isValid;
  }
  checkTextPropertyCashInOut(field) {
    return this.cashInOut[field].length != undefined ? this.cashInOut[field].length > 0 : true;
  }

  /********** Main Information  **********/
  validateIndicatorsBox() {
    let isValid: boolean = true;
    let keys = this.data.keys ? this.data.keys : this.companyProfileKeys;
    let fieldsProperty = ['currency', 'dealOwners', 'office', 'investmentRange', 'exchangeRate'];
    let coFiedsProperty = [
      'investmentSize',
      'initialTicket',
      'initialTicketLcy',
      'potentialFollowOnInvestment',
      'investmentSizeLcy',
      'investmentSize',
    ];
    fieldsProperty.map((field) => {
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValid = isValid && this.mainInformations[field] != null;
      }
    });
    isValid =
      this.isMandatoryField('office') && (keys['office'] || this.isMainInformtions)
        ? isValid && this.mainInformations['office'] != null
        : isValid;
    coFiedsProperty.map((field) => {
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValid = isValid && this.isValidNumber(this.mainInformations.firstInvestmentEntity[field]);
        if (this.isCoInvestedDeal)
          isValid = isValid && this.isValidNumber(this.mainInformations.secondInvestmentEntity[field]);
      }
    });
    console.log('indicators box ', isValid);

    return isValid;
  }
  isValidNumber(value: Number) {
    return value != null && value != undefined;
  }

  /*********Company profile************/

  validateAllSections() {
    let result = true;
    this.submitted = true;
    if (
      this.invalidDealInfoSave ||
      this.invalidOverviewMainTermsSave ||
      this.invalidMultiplesSave ||
      this.invalidCompanyProfileSave.invalidFRCompanyDescription
    ) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      result = false;
    }
    if (
      !this.validateCompanyProfile() ||
      !this.validateIndicatorsBox() ||
      !this.validateDealInfo() ||
      !this.validateCompanySize() ||
      !this.validateForm() ||
      !this.validateMultiplesSave() ||
      !this.validCashInOutSave()
    ) {
      result = false;
    }
    return result;
  }
  validateCompanyProfile = (): boolean => {
    let isValid: boolean = true;
    let isValidTextfields: boolean = true;
    let isValidrequiredfields: boolean = true;
    let isValidrequiredMultiplesfields: boolean = true;
    let isValidNumberFields: boolean = true;
    let keys = this.isCompanyProfile ? this.companyProfileKeys : this.data.keys;
    console.log(keys);
    let fieldsProperty = [
      'parentGroup',
      'monitoringCategory',
      'financialESGSector',
      'legalForm',
      'femaleLed',
      'youthLed',
      'businessModelType',
      'closingDate',
    ];
    let multiplesfieldsProperty = ['industry', 'subIndustry', 'countriesOfOperations', 'tags']; //"sectors","groupIndustry",
    let textFieldsProperty = [
      'name',
      'shortName',
      'alias',
      'dropboxLink',
      'address',
      'companyDescription',
      'website',
      'uniqueIdentifier',
      'phone',
    ];
    let numberFieldsProperty = ['rib'];

    fieldsProperty.map((field) => {
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValidrequiredfields = isValidrequiredfields && !isNil(this.companyProfile[field]);
      }
    });
    multiplesfieldsProperty.map((field) => {
      console.log(field);
      console.log(this.overviewFieldsKeysConfiguration.get(field));
      console.log(keys[this.overviewFieldsKeysConfiguration.get(field)]);
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      )
        isValidrequiredMultiplesfields =
          isValidrequiredMultiplesfields && !isNil(this.companyProfile[field]) && this.companyProfile[field].length > 0;
    });
    if (
      this.featureToggleService.isApplicable('SECTORS_MODE.PRIMARY_SECONDARY_SECTOR') &&
      this.isMandatoryField('sector') &&
      keys[this.overviewFieldsKeysConfiguration.get('sector')]
    )
      isValidrequiredfields =
        isValidrequiredfields &&
        !isNil(this.companyProfile['groupIndustry']) &&
        this.companyProfile['groupIndustry'].length > 0 &&
        !isNil(this.companyProfile['sector']) &&
        this.companyProfile['sector'].length > 0;
    if (
      this.featureToggleService.isApplicable('SECTORS_MODE.GICS_SECTOR') &&
      this.isMandatoryField('sectors') &&
      keys[this.overviewFieldsKeysConfiguration.get('sectors')]
    )
      isValidrequiredfields =
        isValidrequiredfields && !isNil(this.companyProfile['sectors']) && this.companyProfile['sectors'].length > 0;
    textFieldsProperty.map((field) => {
      if (field == 'address') {
        if (this.isMandatoryField('address') && keys[this.overviewFieldsKeysConfiguration.get('address')])
          isValidTextfields =
            isValidTextfields &&
            !isNil(this.companyProfile.fullAddress.address) &&
            this.companyProfile.fullAddress.address.length > 0;
      } else if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValidTextfields =
          isValidTextfields && !isNil(this.companyProfile[field]) && this.companyProfile[field].length > 0;
      }
    });

    numberFieldsProperty.map((field) => {
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValidNumberFields = isValidNumberFields && !isNil(this.companyProfile[field]);
      }
    });
    if (this.isMandatoryField('countryRegion') && keys[this.overviewFieldsKeysConfiguration.get('country')])
      isValidrequiredfields =
        isValidrequiredfields &&
        !isNil(this.companyProfile.fullAddress) &&
        !isNil(this.companyProfile.fullAddress.country);
    console.log(keys['logo']);
    if (this.isMandatoryField('companyLogo') && keys['logo'])
      isValid = isValid && !isNil(this.companyProfile.companyLogo);

    isValid =
      isValid &&
      isValidrequiredMultiplesfields &&
      isValidTextfields &&
      isValidNumberFields &&
      isValidrequiredfields &&
      this.companyProfile.name.length > 0 &&
      this.companyProfile.shortName.length > 0 &&
      (this.overviewFieldsState['sectors'].displayed ? this.invalidCompanyProfileSave.validSectorsPer : true) &&
      !this.invalidCompanyProfileSave.isDuplicateShortName;

    if (
      keys[this.overviewFieldsKeysConfiguration.get('mainContacts')] &&
      ((this.isMandatoryField('mainContacts') && this.companyProfile.contacts.length == 0) ||
        (this.overviewFieldsState['city'].mandatory &&
          this.submitted &&
          (this.companyProfile.fullAddress.city == null || this.companyProfile.fullAddress.city == '')) ||
        (this.overviewFieldsState['countryRegion'].mandatory &&
          this.submitted &&
          (this.companyProfile.fullAddress.country == null ||
            this.companyProfile.fullAddress.country.id == undefined)) ||
        (this.overviewFieldsState['state'].mandatory &&
          this.submitted &&
          (this.companyProfile.fullAddress.state == null || this.companyProfile.fullAddress.state == '')) ||
        (this.overviewFieldsState['zip'].mandatory &&
          this.submitted &&
          (this.companyProfile.fullAddress.zip == null || this.companyProfile.fullAddress.zip == '')))
    ) {
      isValid = false;
    }
    console.log('company profile ', isValid);
    isValid = isValid && this.validateKeyDates();
    return isValid;
  };

  validateKeyDates() {
    let result = true;
    if (this.isCompanyProfile) {
      this.companyKeyDates.forEach((keyDate) => {
        if (
          this.configurableKeyDatesFieldsMap.get(keyDate.companyKeyParameter.value)?.displayed &&
          this.configurableKeyDatesFieldsMap.get(keyDate.companyKeyParameter.value)?.mandatory &&
          isNil(keyDate.date)
        )
          result = false;
      });
    }
    return result;
  }
  extractCompanyKeyDates() {
    this.companyProfile.companyKeys = [];
    this.companyKeyDates.map((keyDate) => {
      if (keyDate.date != null) {
        if (keyDate.companyKeyParameter && keyDate.companyKeyParameter.yearDate) {
          let clonedKeyDate = JSON.parse(JSON.stringify(keyDate));
          clonedKeyDate.date = new Date(clonedKeyDate.date, 1, 1);
          this.companyProfile.companyKeys.push(clonedKeyDate);
        } else {
          this.companyProfile.companyKeys.push(keyDate);
        }
      }
    });
    this.companyProfile.companyKeys.map((elt) => {
      if (isNumeric(elt.date)) elt.date = new Date(elt.date, 0, 1);
    });
  }

  getCompanyClosingDate() {
    this.companyProfile.closingDate = new Date(this.companyProfile.closingDate);
  }

  getCompanyKeyDate() {
    this.dealOverviewService.getCompanykeyDateParameters().subscribe((res) => {
      this.companyKeyDates = [];
      this.parameters.companyKeyDate = [...res];
      this.parameters.companyKeyDate.map((keyDate) => {
        if (
          this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
          this.configurableKeyDatesFieldsMap.get(keyDate.value).displayed
        ) {
          let companyKeys = this.companyProfile.companyKeys.filter((elt) => elt.companyKeyParameter.id == keyDate.id);
          if (companyKeys.length == 0) {
            let companyKeyDate = new CompanyKeyDate();
            companyKeyDate.companyKeyParameter = keyDate;
            companyKeyDate.companyKeyParameter.mandatory =
              this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
              this.configurableKeyDatesFieldsMap.get(keyDate.value).mandatory;
            this.companyKeyDates.push(companyKeyDate);
          } else {
            if (!isNil(companyKeys[0].date))
              companyKeys[0].date = companyKeys[0].companyKeyParameter.yearDate
                ? new Date(companyKeys[0].date).getFullYear()
                : new Date(companyKeys[0].date);
            this.companyKeyDates.push(companyKeys[0]);
          }
        }
      });
    });
  }

  getCompanyProfileFields() {
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.overviewFieldsKeysConfiguration.forEach((key, value) => {
      if (
        (!isNil(this.data.regionKeys) && this.data.regionKeys[key]) ||
        (!isNil(this.data.otherInformations) && this.data.otherInformations[key]) ||
        (!isNil(this.data.activity) && this.data.activity[key]) ||
        (!isNil(this.data.mainInformationsKeys) && this.data.mainInformationsKeys[key])
      ) {
        this.companyProfileKeys[key] = true;
      }
    });
  }
  async saveAllSectionsWithoutEmitting() {
    this.multiples.valuationAtEntry = [];
    if (isNil(this.multiples.valuationAtEntry)) this.multiples.valuationAtEntry = [];
    this.extractCompanyKeyDates();
    const dealInfoRes = await this.overviewService.saveDealInfo(this.companyId, this.dealId, this.dealInfo).toPromise();
    const companySizeRes = await this.overviewService.saveCompanySize(this.dealId, this.companySize).toPromise();
    const overviewMainTermsRes = await this.overviewService
      .saveOverviewMainTerms(this.companyId, this.dealId, this.overviewMainTerms)
      .toPromise();
    const multiplesRes = await this.overviewService.saveOverviewMultiples(this.dealId, this.multiples).toPromise();
    const cashInOutRes = await this.overviewService.saveOverviewCashIn(this.dealId, this.cashInOut).toPromise();
    const mainInformationsRes = await this.overviewService
      .saveOverviewMainInformation(this.dealId, this.mainInformations)
      .toPromise();
    const companyProfileRes = await this.overviewService
      .saveOverviewCompanyProfile(this.dealId, this.companyProfile)
      .toPromise();
    let res = {
      dealInfo: dealInfoRes,
      companySize: companySizeRes,
      overviewMainTerms: overviewMainTermsRes,
      multiples: multiplesRes,
      cashInOut: cashInOutRes,
      mainInformations: mainInformationsRes,
      companyProfile: companyProfileRes,
    };
    return res;
  }

  async saveAllSections() {
    let res = await this.saveAllSectionsWithoutEmitting();
    this.dataChangeEvent.emit(res);
    this.globalMessageService.NotificationPopupGenerator(
      NotificationStatusEnum.Success,
      NotificationTypeEnum.Save,
      EntityEnum.SECTION,
    );
    this.closeEvent.emit();
  }
}
