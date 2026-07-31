import { Component, EventEmitter, Inject, Input, OnInit, Optional, Output, ViewChild } from '@angular/core';
import {
  NotificationStatusEnum,
  AfricinvestEntity,
  CompanyState,
  CompanySummary,
  Parameter,
  WindowDisplayConfiguration,
} from 'models-lib';
import { AutoComplete } from 'primeng/autocomplete';
import { isNil } from 'lodash';

import { CustomSearchEntityEnum } from 'utils-lib';
import { WindowConfig, WindowConfigService, WindowService } from 'window-lib';

import { AddNewDealComponent } from '../../../deal/components/add-new-deal/add-new-deal.component';
import { InvestorsServiceInterface } from '../../../interfaces/investors-service.interface';
import { SearchServiceInterface } from '../../../interfaces/search-service.interface';
import { NotificationServiceInterface } from '../../../interfaces/notification-service.interface';
import { CompanyServiceInterface } from '../../../interfaces/company-service.interface';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-add-company-summary',
  templateUrl: './add-company-summary.component.html',
  styleUrls: ['./add-company-summary.component.css'],
})
export class AddCompanySummaryComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  isEditable: boolean = true;
  company: CompanySummary = new CompanySummary();
  oldName: string;
  oldCompanyShortName: string = '';
  oldCompanyName: string = '';
  websiteLink: string;
  companyState: CompanyState = new CompanyState();
  typeParameter: TypeParameters = new TypeParameters();
  countries: any = [];
  officesInCharge: any[] = [];
  categories: any[] = [];
  companyCategory: any;
  componentName: any;
  addedFromDeal: boolean;
  tagParam: TagParameters = new TagParameters();
  addedTags: number;
  @ViewChild('autoComplete') autoComplete: AutoComplete;
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  saveButtonLabel: string = 'save';
  userSearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  ContactSearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT];
  isDuplicatedCompanyId: boolean = false;

  constructor(
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    @Inject('CompanyService') public companyService: CompanyServiceInterface,
    @Inject('SearchService') public searchService: SearchServiceInterface,
    public windowService: WindowService,
    public windowConfigService: WindowConfigService,
    @Inject('TranslateService') public translateService: any,
    @Optional() @Inject('InvestorsService') private investorService: InvestorsServiceInterface,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Optional() @Inject('NotificationService') private notificationService: NotificationServiceInterface,
    @Inject('ParameterStorageService') private parameterStorageService: any,
  ) {}

  ngOnInit(): void {
    this.initializeData();
    this.getParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    if (this.notificationService != null) this.company.companyOwners = [{ ...this.notificationService.user }];
    if (!isNil(this.company.companyOwners))
      this.company.companyOwners.forEach((owner) => {
        owner.name = `${owner.firstName} ${owner.lastName}`;
      });
  }

  initializeData() {
    if (this.data != null) {
      this.companyCategory = this.data.category;
      this.companyState.disabledCategory = true;
      this.addedFromDeal = this.data.addedFromDeal;
      this.saveButtonLabel = this.data.displayProceedToDealBtn ? 'Proceed to create deal' : 'save';
      if (this.data.isQuickAddOtherCompany || this.data.isQuickAddDealCompany) {
        this.companyState.displayType = true;
      }
    }

    this.getParameters();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  getParameters() {
    let res = this.parameterStorageService.companySummaryParameters;
    this.countries = this.getCountryHQ(res['countries']);
    this.officesInCharge = res['offices'];
    this.typeParameter.otherTypes = res['otherTypes'].filter((other) => other.value != 'Unspecified Type');
    this.typeParameter.dealTypes = res['dealTypes'];
    if (this.data && this.data.isQuickAddOtherCompany) {
      this.typeParameter.companyTypes = [...this.typeParameter.otherTypes];
    }
    if (this.data && this.data.isQuickAddDealCompany) {
      this.typeParameter.companyTypes = [...this.typeParameter.dealTypes];
    }
    this.typeParameter.investorTypes = res['investorTypes'];
    this.categories = [
      { category: 'DEAL', value: 'Deal' },
      { category: 'OTHER', value: 'Other' },
      { category: 'INVESTOR', value: 'Investor' },
    ];
    if (this.companyCategory != null && this.companyCategory.category == 'INVESTOR') {
      this.typeParameter.companyTypes = [...this.typeParameter.investorTypes];
    }
  }

  categoryChanged(event) {
    this.company.companyType = null;
    if (event.category == 'DEAL') {
      this.companyState.displayProceedToDealBtn = true;
      this.saveButtonLabel = 'Proceed to create deal';
    } else {
      this.companyState.displayProceedToDealBtn = false;
      this.saveButtonLabel = 'save';
    }
    this.companyState.displayType = true;
    if (event.category == 'OTHER') this.typeParameter.companyTypes = [...this.typeParameter.otherTypes];
    else if (event.category == 'DEAL') this.typeParameter.companyTypes = [...this.typeParameter.dealTypes];
    else this.typeParameter.companyTypes = [...this.typeParameter.investorTypes];
    this.categoryChangedToOther();
  }

  categoryChangedToOther() {
    this.typeParameter.companyTypes.forEach((companyType) => {
      if (companyType.defaultValue) {
        this.company.companyType = companyType;
      }
    });
  }

  nameChanged(event) {
    if (isNil(this.company.shortName) || this.company.shortName == this.oldName) this.company.shortName = event;
    this.oldName = this.company.name;

    if (event != '') {
      this.companyService.checkCompanyNameExistence(this.company.name).subscribe((res) => {
        this.companyState.isDuplicatedName = res.result;
      });
    }
  }
  updateCompanyShortName() {
    if (isNil(this.company.shortName) || this.company.shortName == this.oldName)
      this.company.shortName = this.company.name;
    else {
      const position: number = this.company.name.indexOf('-');

      if (position !== -1) {
        const index: number = this.company.shortName.indexOf('-');
        if (index !== -1)
          this.company.shortName = this.company.shortName.substring(0, index) + this.company.name.substring(position);
        else this.company.shortName = this.company.shortName + this.company.name.substring(position);
      } else {
        const index: number = this.company.shortName.indexOf('-');
        if (index !== -1) this.company.shortName = this.company.shortName.substring(0, index);
      }
    }
  }
  updateCompanyName() {
    const position: number = this.company.shortName.indexOf('-');

    if (position !== -1) {
      const index: number = this.company.name.indexOf('-');
      if (index !== -1)
        this.company.name = this.company.name.substring(0, index) + this.company.shortName.substring(position);
      else this.company.name = this.company.name + this.company.shortName.substring(position);
    } else {
      const index: number = this.company.name.indexOf('-');
      if (index !== -1) this.company.name = this.company.name.substring(0, index);
    }
  }
  updateCompanyUniqueIdentifier() {
    const position: number = this.company.name.indexOf('-');

    if (position !== -1) this.company.uniqueIdentifier = this.company.name.substring(position + 1);
    else this.company.uniqueIdentifier = null;
    this.companyIdChanged(this.company.uniqueIdentifier);
  }

  validateShortNameExistence() {
    if (!isNil(this.company.shortName))
      this.companyService.checkCompanyShortNameExistence(this.company.shortName).subscribe((res) => {
        this.companyState.isDuplicatedShortName = res.result;
      });
  }

  validateExistence(isName: boolean) {
    if (
      isName
        ? !isNil(this.company.name) && this.company.name != ''
        : !isNil(this.company.shortName) && this.company.shortName != ''
    ) {
      (isName
        ? this.companyService.checkCompanyNameExistence(this.company.name)
        : this.companyService.checkCompanyShortNameExistence(this.company.shortName)
      ).subscribe((res) => {
        console.log(res);

        isName
          ? (this.companyState.isDuplicatedName = res.result)
          : (this.companyState.isDuplicatedShortName = res.result);
      });
    }
  }

  validSave(): boolean {
    let isValid: boolean;
    let validType = !isNil(this.company.companyType);
    let validName = !isNil(this.company.name) && this.company.name.length > 0 && !this.companyState.isDuplicatedName;
    let validShortName =
      !isNil(this.company.shortName) &&
      this.company.shortName.length > 0 &&
      !this.companyState.isDuplicatedShortName &&
      (this.company.office != null || !this.featureToggleService.isVisible('DEAL.OFFICE_IN_CHARGE')) &&
      (this.company.office != undefined || !this.featureToggleService.isVisible('DEAL.OFFICE_IN_CHARGE'));
    let validCompanyOwner = this.featureToggleService.isEnabledFields('CompanySummary.companyOwner')
      ? !isNil(this.company.companyOwners) && this.company.companyOwners.length != 0
      : true;
    let validCountry =
      this.featureToggleService.isApplicable('ADD_COMPANY_REQUIRED_COUNTRY.NO') ||
      (this.company.fullAddress.country != null && this.company.fullAddress.country != undefined);
    isValid =
      validName &&
      validShortName &&
      validType &&
      validCompanyOwner &&
      validCountry &&
      !isNil(this.company.companyOwners) &&
      this.company.companyOwners.length != 0;
    !isNil(this.companyCategory) && !this.isDuplicatedCompanyId;
    return isValid;
  }

  saveCompany() {
    this.companyState.submitted = true;
    this.company.category = this.companyCategory.category;

    this.companyService
      .checkCompanyNameOrShortNameExistence({
        name: this.oldCompanyName.toLowerCase() == this.company.name.toLowerCase() ? null : this.company.name,
        shortName:
          this.oldCompanyShortName.toLowerCase() == this.company.shortName.toLowerCase()
            ? null
            : this.company.shortName,
      })
      .subscribe((res) => {
        this.companyState.isDuplicatedName = res.isDuplicatedName;
        this.companyState.isDuplicatedShortName = res.isDuplicatedShortName;
        if (!this.validSave()) return;

        if (this.company.category == 'INVESTOR') {
          this.saveInvestorCompany();
        } else if (this.company.category == 'DEAL' && !this.addedFromDeal) {
          let data: any = {
            companySummary: this.company,
            isRelatedDeal: false,
            isCompanyDeal: true,
            fromTaskOpportunity: false,
            isRevalidation: this.data == null ? false : this.data.isRevalidation,
          };
          let COMPANY_DEAL_DIALOG_CONFIG: WindowConfig = {
            width: 650,
          };
          this.windowService
            .openWindow(
              AddNewDealComponent,
              data,
              this.windowConfigService.createConfig(COMPANY_DEAL_DIALOG_CONFIG, this.componentName.ADD_COMPANY_DEAL),
            )
            .then((DealWindow) => {
              DealWindow.onDataChange.subscribe(() => {
                this.dataChangeEvent.emit();
                this.closeEvent.emit();
              });
            });
        } else {
          if (this.addedFromDeal) {
            this.dataChangeEvent.emit(this.company);
            this.closeEvent.emit();
          } else {
            this.companyService.saveCompanySummary(this.company).subscribe((res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'Company saved successfully',
                'Success',
              );
              this.dataChangeEvent.emit(res);
              this.closeEvent.emit();
            });
          }
        }
      });
  }

  saveInvestorCompany() {
    this.investorService.checkInvestorNameExistence(this.company.name).subscribe((res) => {
      this.companyState.isDuplicatedName = res.result;
      this.companyState.isDuplicatedShortName = res.result;
      if (!this.validSave()) return;
      this.companyService.saveCompanySummary(this.company).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Company saved successfully',
          'Success',
        );
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
    });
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
    cntryHq = this.sortByPropertyName(cntryHq, 'name');
    return cntryHq;
  }
  sortByPropertyName<T>(items: T[], propertyName: keyof T): T[] {
    return items.sort((a, b) => {
      const aValue = a[propertyName];
      const bValue = b[propertyName];

      if (typeof aValue === 'string' && typeof bValue === 'string') {
        return aValue.localeCompare(bValue);
      }

      return 0;
    });
  }
  showLinkSection() {
    this.companyState.showWebsiteSection = true;
    this.websiteLink = this.company.website != null ? this.company.website : '';
  }

  saveLink() {
    this.company.website =
      this.websiteLink.length != 0
        ? this.websiteLink.startsWith('http://') || this.websiteLink.startsWith('https://')
          ? this.websiteLink
          : `http://${this.websiteLink}`
        : null;
    this.companyState.showWebsiteSection = false;
  }

  transformTagToTagObject(event) {
    if (this.tagParam.newTag) {
      let item = new AfricinvestEntity();
      if (
        this.tagParam.newTag.startsWith('#') &&
        !this.tagParam.filteredTag.find((el) => el.name == this.tagParam.newTag) &&
        !this.company.tags.find((el) => el.name == this.tagParam.newTag)
      ) {
        item.name = this.tagParam.newTag;
        item.type = 'TAG';
        this.company.tags.push(item);
        if (this.company.tags.length - this.addedTags > 1) this.company.tags.pop();
        this.addedTags = this.company.tags.length;

        this.tagParam.newTag = null;
        this.autoComplete.multiInputEl.nativeElement.value = '';
      }
    }
  }

  search(event) {
    let aux: any[] = [];
    this.searchService.foundTags(event.query).subscribe((res) => {
      res.map((entry) => {
        aux.push(entry);
      });
      this.tagParam.filteredTag = [...aux];
    });
    this.tagParam.newTag = event.query;
  }

  unSelectTag(event) {
    if (this.tagParam.tag && event.id == this.tagParam.tag.id) {
      let tbl: any[] = [];
      let tag = this.tagParam.tag;
      tag.type = this.tagParam.tag.type;
      tbl.push(tag);
      this.company.tags.map((entry) => {
        tbl.push(entry);
      });
      this.company.tags = [];
      this.company.tags = [...tbl];
    }
  }
  companyIdChanged(event) {
    if (!isNil(event) && event != '') {
      this.companyService.checkCompanyIdExistence(event).subscribe((res) => {
        this.isDuplicatedCompanyId = res.result;
      });
    } else {
      this.isDuplicatedCompanyId = false;
      this.company.uniqueIdentifier = null;
    }
  }

  updateCompanyNameAndShortName(event) {
    const position: number = isNil(this.company.name) ? 0 : this.company.name.indexOf('-');

    if (position !== -1 && position !== 0)
      this.company.name =
        event == '' ? this.company.name.substring(0, position) : `${this.company.name.substring(0, position)}-${event}`;
    else if (position === 0) this.company.name = event == '' ? event : `-${event}`;
    else if (position === -1) this.company.name = event == '' ? this.company.name : `${this.company.name}-${event}`;

    const index: number = isNil(this.company.shortName) ? 0 : this.company.shortName.indexOf('-');

    if (index !== -1 && index !== 0)
      this.company.shortName =
        event == ''
          ? this.company.shortName.substring(0, index)
          : `${this.company.shortName.substring(0, index)}-${event}`;
    else if (index === 0) this.company.shortName = event == '' ? event : `-${event}`;
    else if (index === -1)
      this.company.shortName = event == '' ? this.company.shortName : `${this.company.shortName}-${event}`;

    this.validateExistence(false);
    this.validateExistence(true);
  }
}

export class TagParameters {
  tag: any;
  filteredTag: any[] = [];
  newTag: string;
}

export class TypeParameters {
  companyTypes: Parameter[] = [];
  otherTypes: Parameter[] = [];
  dealTypes: Parameter[] = [];
  investorTypes: Parameter[] = [];
}
