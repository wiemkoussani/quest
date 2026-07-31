import {
  AfterViewInit,
  Component,
  ElementRef,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Optional,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  NotificationStatusEnum,
  AboutCompanyParameters,
  AboutCompanyState,
  AboutDealParameters,
  AfricinvestEntity,
  CompanyDetails,
  CompanyKeyDate,
  CustomForm,
  Deal,
  DealCheckDto,
  EnvironmentOverviewFieldsState,
  FieldConfigurationShortcut,
  OverviewFieldsConfigurationsMap,
  Parameter,
  SubModuleScopeEnum,
  TableFilterConfig,
  TagParameters,
  WindowDisplayConfiguration,
} from 'models-lib';
import { isNil, isUndefined } from 'lodash';
import { Table } from 'primeng/table';
import { AutoComplete } from 'primeng/autocomplete';
import { noop, Observable } from 'rxjs';
import { isNumeric } from 'jquery';

import {
  AuditComponent,
  CustomSearchEntityEnum,
  SharedAuditServiceInterface,
  OverviewFieldsUtilService,
} from 'utils-lib';
import { AboutTheCompanyServiceInterface } from '../../../interfaces/about-the-company-service.interface';
import { SearchServiceInterface } from '../../../interfaces/search-service.interface';
import { PipelineServiceInterface } from '../../../interfaces/pipeline-service.interface';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';
import { CompanyServiceInterface } from '../../../interfaces/company-service.interface';
import { DealCompanyOverviewServiceInterface } from '../../../interfaces/deal-company-overview-service.interface';
import { UploadServiceInterface } from '../../../interfaces/upload-service.interface';
import { ParameterStorageServiceInterface } from '../../../interfaces/parameter-storage-service.interface';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';
import { COMPANY_DEALS_FILTER_FIELDS } from '../../../models/pipeline.config';
import { FormRendererComponent } from 'form-builder-lib';
import { AboutDealAndCompanyFieldsComponent } from '../../../pipeline/components/profile/about-deal-and-company-fields/about-deal-and-company-fields.component';
import { FundProfileServiceInterface } from '../../../interfaces/fund-profile-service.interface';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';

@Component({
  selector: 'app-about-company',
  templateUrl: './about-company.component.html',
  styleUrls: ['./about-company.component.css'],
})
export class AboutCompanyComponent extends AuditComponent implements OnInit, AfterViewInit {
  @Input() aboutCompanyData: any;
  @Input() deal: any;

  @Output() companyUpdated: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();
  @Output() spinnerLoading = new EventEmitter<any>();

  @ViewChild('autoComplete') autoComplete: AutoComplete;
  @ViewChild('DealsTable', { static: true }) table: Table;
  @ViewChild('MetricsAtEntry', { read: ViewContainerRef, static: true }) metricsContainer: ViewContainerRef;
  @ViewChild('formRenderer1') formRenderer1: FormRendererComponent;
  @ViewChild('formRenderer2') formRenderer2: FormRendererComponent;
  @ViewChild('formRenderer3') formRenderer3: FormRendererComponent;
  @ViewChild('formRenderer4') formRenderer4: FormRendererComponent;
  @ViewChild('formRenderer5') formRenderer5: FormRendererComponent;
  @ViewChild('mainInformation') mainInformation: AboutDealAndCompanyFieldsComponent;
  @ViewChild('region') region: AboutDealAndCompanyFieldsComponent;

  overviewFieldsState: EnvironmentOverviewFieldsState = new EnvironmentOverviewFieldsState();
  customAboutCompanyConfigMap = new Map<number, FieldConfigurationShortcut>();
  isGrantTypeCompany = false;
  parameters: AboutCompanyParameters = new AboutCompanyParameters();
  company: CompanyDetails = new CompanyDetails();
  owners: AfricinvestEntity[]; //Company Owner
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  filterConfig: TableFilterConfig = new TableFilterConfig();
  companyStatus: any;
  websiteLink: string;
  state: AboutCompanyState = new AboutCompanyState();
  dealCheckDto: DealCheckDto = new DealCheckDto();
  canUpdateOwner: boolean = false;
  addedTags: number;
  isDuplicatedShortName: boolean = false;
  viewMode: boolean = false;
  validCustomFields: boolean = true;
  showDrpBoxLinkSection: boolean = false;
  dropboxLink: string;
  convertedDeals: Deal[] = [];
  companyKeyDates: CompanyKeyDate[] = [];
  companyLogo: any[] = [];
  isImageLoading: boolean;
  imageToShow: string | ArrayBuffer;
  tagParam: TagParameters = new TagParameters();
  oldCompanyName: string = '';
  oldCompanyShortName: string = '';
  KeyDates: any[] = [];
  ctkdSectors: any = [];
  sectors: any[];
  groupIndustry: any[];
  showCustomFields: boolean = false;
  companyProfileKeys: any = {};
  companyProfile: any;
  overviewFieldsKeysConfiguration: Map<string, string>;
  sectorNames = '';
  @Input() submitted: boolean = false;
  incommonData: any;
  customForm: CustomForm;
  aboutDealParameters: AboutDealParameters;
  init = false;
  userSearchEntity: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.USER];
  configurableKeyDatesFieldsMap = new Map<String, any>();
  overviewFieldsByEnv: any[];
  currentEnvFieldsConfig: FieldConfigurationShortcut[];

  inputValidationState = {
    isValidCompanyName: true,
    isValidShortName: true,
    isValidAlias: true,
    isValidAddress: true,
    isValidFRBusinessDesc: true,
    isValidFRIndShareholding: true,
    isValidIdentYear: true,
  };

  invalidCompanyProfileSave: any = {
    invalidFRCompanyDescription: false,
    validSectorsPer: true,
    isDuplicateShortName: false,
  };
  isReadOnly = false;
  isDuplicatedCompanyId: boolean = false;
  oldCompanyIdentifier: string = '';
  displayAssociatedDealsSection: boolean = false;

  loading: boolean = true;
  fieldsetsLoading: { [key: string]: boolean } = {
    mainInformation: true,
    region: true,
  };

  constructor(
    @Optional() @Inject('SharedAuditService') sharedService: SharedAuditServiceInterface,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    @Inject('AboutTheCompanyService') protected aboutTheCompanyService: AboutTheCompanyServiceInterface,
    @Optional() @Inject('PipelineService') private piplineService: PipelineServiceInterface,
    @Optional() @Inject('SearchService') public searchService: SearchServiceInterface,
    @Optional() @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Optional() @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    @Inject('CompanyService') public companyService: CompanyServiceInterface,
    @Optional()
    @Inject('DealCompanyOverviewService')
    private dealCompanyOverviewService: DealCompanyOverviewServiceInterface,
    @Optional() @Inject('UploadService') private uploadService: UploadServiceInterface,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    @Optional() @Inject('ParameterStorageService') private parameterStorageService: ParameterStorageServiceInterface,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Optional() @Inject('FundProfileService') private fundProfileService: FundProfileServiceInterface,
    @Inject('CONFIG_OVERVIEW') private CONFIG: any,
  ) {
    super(sharedService);

    this.companyStatus = {
      IDENTIFIED: 'Identified Company',
      PIPELINE: 'Pipeline Company',
      IN_PORTFOLIO: 'In Portfolio Company',
      EXITED: 'Exited Company',
    };

    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  }

  async ngOnInit() {
    this.loading = true;
    try {
      this.isReadOnly =
        (!isNil(this.aboutCompanyData?.isEditCompany) &&
          this.aboutCompanyData?.isEditCompany &&
          !isNil(this.aboutCompanyData?.isRevalidation) &&
          !this.aboutCompanyData?.isRevalidation) ||
        (!isNil(this.aboutCompanyData?.fromTaskOpportunity) && this.aboutCompanyData?.fromTaskOpportunity);

      this.prepareIncommonDataToSend();

      if (this.aboutCompanyData?.aboutDealParameters == null) {
        this.aboutDealParameters = await this.piplineService.getAboutDealParameters().toPromise();
      } else {
        this.aboutDealParameters = this.aboutCompanyData.aboutDealParameters;
      }
      this.getCustomForm();

      let isFillMandatoryTask =
        !isNil(this.aboutCompanyData.relatedValidationTaskId) || !isNil(this.aboutCompanyData.taskId);
      let isOpportunityTask =
        !isNil(this.aboutCompanyData.fromTaskOpportunity) && this.aboutCompanyData.fromTaskOpportunity;
      let isRevalidaTionCompany =
        !isNil(this.aboutCompanyData?.company) && this.aboutCompanyData.company.statusOpportunity == 'REVALIDATION';
      let isEditCompany = !isNil(this.aboutCompanyData?.isEditCompany) && this.aboutCompanyData?.isEditCompany;
      if (isFillMandatoryTask || isOpportunityTask || isRevalidaTionCompany || isEditCompany) {
        await this.initializeAboutCompanyFieldsConfiguration();

        if (!isFillMandatoryTask) this.showCustomFields = true;

        let company = this.aboutCompanyData.company;
        this.owners = this.aboutCompanyData.company.companyOwners;
        if (isUndefined(this.aboutCompanyData.dynamicCompanyKeyDate?.length))
          this.aboutCompanyData.dynamicCompanyKeyDate = [];
        this.company.convertToCompany(company);
        this.setDisplayAssociatedDealsSection();
        this.deal = this.aboutCompanyData.data?.deal;
        this.oldCompanyName = this.company.name;
        this.oldCompanyShortName = this.company.shortName;

        this.getCompanyClosingDate();
        this.getCompanyKeyDate();
        this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0
          ? this.companyLogo.push(this.company.companyLogo)
          : noop();
        if (this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0) {
          this.getImageFromService(this.company.companyLogo.id);
        }
        this.setCompanyOwner();
        if (
          !isNil(this.aboutCompanyData.company.statusOpportunity) &&
          this.aboutCompanyData.company.statusOpportunity != 'VALIDATED' &&
          isOpportunityTask
        ) {
          this.oldCompanyName = '';
          this.oldCompanyShortName = '';
          this.companyIdChanged(this.company.uniqueIdentifier);
          this.checkCompanyNameOrShortNameExistence();
        }
      } else {
        await this.getCompany();
      }

      this.oldCompanyIdentifier = this.company.uniqueIdentifier ?? '';
      await this.getParameters();
      this.filterConfig.setConfig(this.table, this.company.deals, COMPANY_DEALS_FILTER_FIELDS);
      this.addedTags = this.company.tags.length;
      if (!this.aboutCompanyData.isFillMandatoryMode && !isNil(this.aboutTheCompanyService.injectMetricsComponent))
        this.aboutTheCompanyService.injectMetricsComponent(this.metricsContainer, this.company.id);
      this.getLinkedToValue();
      this.init = true;
    } catch (error) {
      console.log('Error', error);
    } finally {
      this.loading = false;
      this.spinnerLoading.emit(this.loading);
    }
  }

  getCustomForm() {
    this.formBuilderService.getCustomForm(SubModuleScopeEnum.COMPANY_PROFILE, this.getId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: SubModuleScopeEnum.COMPANY_PROFILE,
          fieldSets: [],
        };
      },
    );
  }

  setDisplayAssociatedDealsSection() {
    this.displayAssociatedDealsSection =
      !this.aboutCompanyData.isFillMandatoryMode &&
      !this.featureToggleService.isCompanyPortal() &&
      !this.aboutCompanyData.fromTaskOpportunity &&
      this.company.category != 'OTHER' &&
      this.company.category != 'INVESTOR';
  }
  hasUnfilledKeys(fields: any) {
    return this.overviewFieldsUtilService.hasUnfilledKeys(fields);
  }

  prepareIncommonDataToSend() {
    this.incommonData = { ...this.aboutCompanyData };
    if (!isNil(this.aboutCompanyData.taskId)) this.incommonData.taskId = this.aboutCompanyData.taskId;
    this.incommonData.viewMode = this.aboutCompanyData.viewMode;
    this.incommonData.isFillMandatoryMode = this.aboutCompanyData.isFillMandatoryMode;
    if (!isNil(this.aboutCompanyData.countriesOfOperations))
      this.incommonData.countriesOfOperations = this.aboutCompanyData.countriesOfOperations;
  }

  initializeCompanySector() {
    if (!isNil(this.company.companySector)) {
      this.company.companySector.map((sector, index) => {
        let sectorParam = this.parameters.sectors.find((elt) => elt.id == sector.id);
        if (sectorParam != undefined) this.company.companySector[index] = sectorParam;
      });
    }
  }

  setCompanyDetails() {
    this.company = this.data.entity;
    this.displayAssociatedDealsSection =
      !this.aboutCompanyData.isFillMandatoryMode &&
      !this.featureToggleService.isCompanyPortal() &&
      !this.aboutCompanyData.fromTaskOpportunity &&
      this.company.category != 'OTHER' &&
      this.company.category != 'INVESTOR';
    this.getCompanyClosingDate();
    this.getCompanyKeyDate();
    this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0
      ? this.companyLogo.push(this.company.companyLogo)
      : noop();
    if (this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0) {
      this.getImageFromService(this.company.companyLogo.id);
    }
    this.setCompanyOwner();
  }

  getCompanyClosingDate() {
    if (!isNil(this.company.closingDate)) this.company.closingDate = new Date(this.company.closingDate);
    else this.company.closingDate = new Date();
  }
  setCompanKeyDatesConfigMap(keyDate: any) {
    let conf = this.currentEnvFieldsConfig.find((elt) => elt.label == keyDate.value);
    let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
    this.configurableKeyDatesFieldsMap.set(keyDate.value, obj);
  }

  getCompanyKeyDate() {
    this.dealCompanyOverviewService.getCompanykeyDateParameters().subscribe((res) => {
      this.KeyDates = [];
      let keyDatesList = res;
      keyDatesList.forEach((date) => this.setCompanKeyDatesConfigMap(date));
      this.companyKeyDates = [];
      if (this.aboutCompanyData?.fromTaskOpportunity || this.featureToggleService.isCompanyPortal()) {
        this.parameters.companyKeyDate = [...res];
      } else {
        let filteredKeyDatesByComanyCategory = this.filterKeyDatesByCompanyCategory(res);
        this.parameters.companyKeyDate = [...filteredKeyDatesByComanyCategory];
      }
      this.parameters.companyKeyDate.map((keyDate) => {
        if (
          this.aboutCompanyData.isFillMandatoryMode ||
          (this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
            this.configurableKeyDatesFieldsMap.get(keyDate.value).displayed)
        ) {
          let companyKeys = this.company.companyKeys.filter((elt) => elt.companyKeyParameter.id == keyDate.id);

          let isMandatoryKeyDate =
            !this.aboutCompanyData.isFillMandatoryMode &&
            this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
            this.configurableKeyDatesFieldsMap.get(keyDate.value).displayed &&
            this.configurableKeyDatesFieldsMap.get(keyDate.value).mandatory
              ? this.configurableKeyDatesFieldsMap.get(keyDate.value).mandatory
              : false;

          let obj = {
            id: keyDate.id,
            label: keyDate.value,
            value: null,
            type: keyDate.yearDate ? 'Number' : 'Date',
            mandatory: isMandatoryKeyDate,
          };
          if (companyKeys.length == 0) {
            let companyKeyDate = new CompanyKeyDate();
            companyKeyDate.companyKeyParameter = keyDate;
            this.companyKeyDates.push(companyKeyDate);
          } else {
            companyKeys.map((targetKeyDate) => {
              targetKeyDate.companyKeyParameter.yearDate && !isNil(targetKeyDate.date)
                ? (targetKeyDate.date = targetKeyDate.date.getFullYear())
                : noop();
              this.companyKeyDates.push(targetKeyDate);
              if (!isNil(targetKeyDate.date))
                obj.value = keyDate.yearDate ? targetKeyDate.date : new Date(targetKeyDate.date);
            });
          }
          if (
            (this.aboutCompanyData.dynamicCompanyKeyDate &&
              this.aboutCompanyData.dynamicCompanyKeyDate.find((e) => e == obj.id) != undefined) ||
            !this.aboutCompanyData.isFillMandatoryMode
          )
            this.KeyDates.push(obj);
          if (this.company.issuanceDate && obj.label == 'Date de délivrance') {
            obj.value = this.company.issuanceDate;
          }
        }
      });
      console.log('key dates', this.KeyDates);
    });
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

  async getCompany() {
    if (isNil(this.aboutCompanyData.data?.deal)) {
      this.showCustomFields = true;
      if (this.company?.id != this.aboutCompanyData.data?.companyId) {
        let cmp = await this.getCompanyAtSpecificRevision(
          this.aboutCompanyData.data?.companyId,
          this.aboutCompanyData.data?.revisionId,
        ).toPromise();
        this.company.convertToCompany(cmp);
        if (!this.company.dropboxLink || this.company.dropboxLink.trim() === '') {
          this.company.dropboxLink = null;
        }
        this.setDisplayAssociatedDealsSection();
      }
      this.convertedDeals = this.company.deals.map(Deal.convertToDeal);
      this.oldCompanyName = this.company.name;
      this.oldCompanyShortName = this.company.shortName;
      this.getCompanyClosingDate();
      await this.initializeAboutCompanyFieldsConfiguration();
      this.getCompanyKeyDate();
      this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0
        ? this.companyLogo.push(this.company.companyLogo)
        : noop();
      if (this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0) {
        this.getImageFromService(this.company.companyLogo.id);
      }
      this.setCompanyOwner();
    } else {
      await this.aboutTheCompanyService
        .getCompany(this.aboutCompanyData.deal.id)
        .toPromise()
        .then((res) => {
          this.company.convertToCompany(res);
          if (!this.company.dropboxLink || this.company.dropboxLink.trim() === '') {
            this.company.dropboxLink = null;
          }
          this.setDisplayAssociatedDealsSection();
          this.oldCompanyName = this.company.name;
          this.oldCompanyShortName = this.company.shortName;
          this.getCompanyClosingDate();
          this.getCompanyKeyDate();
          this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0
            ? this.companyLogo.push(this.company.companyLogo)
            : noop();
          if (this.company.companyLogo != null && Object.keys(this.company.companyLogo).length != 0) {
            this.getImageFromService(this.company.companyLogo.id);
          }
          this.setCompanyOwner();
        });
    }
  }

  getCompanyAtSpecificRevision(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.companyService.getCompany(id);
    }
    return this.companyService.getCompanyAtSpecificRevision(id, revisionId);
  }

  getImageFromService(imgId: number) {
    this.isImageLoading = true;
    this.uploadService.downloadFile(imgId).subscribe(
      (data) => {
        this.createImageFromBlob(data);
        this.isImageLoading = false;
      },
      (error) => {
        this.isImageLoading = false;
      },
    );
  }

  createImageFromBlob(image: Blob) {
    let reader = new FileReader();
    reader.addEventListener(
      'load',
      () => {
        this.imageToShow = reader.result;
      },
      false,
    );

    if (image) {
      reader.readAsDataURL(image);
    }
  }

  async getParameters() {
    let res = this.parameterStorageService.companyParameters;
    this.parameters.monitoringCategories = res['monitoringCategories'];
    this.parameters.financialSectors = res['financialSectors'];
    this.parameters.africinvestSectors = res['africinvestSectors'];
    this.parameters.OfficesInCharge = res['offices'];
    this.parameters.countryHQ = this.getCountryHQ(res['countries']);
    this.parameters.eandsCategories = res['eAndsCategories'];
    this.parameters.legalForms = res['legalForms'];
    this.parameters.businessModelType = res['businessModelType'];
    this.parameters.sectors = res['sectors'];

    if (this.company.category == 'OTHER') this.parameters.companyTypes = this.filterOtherTypes(res['otherTypes']);
    else if (this.company.category == 'DEAL') this.parameters.companyTypes = res['dealTypes'];
    else this.parameters.companyTypes = res['investorTypes'];

    res['currencies'].filter((ccy) => ccy.active == true).map((currency) => this.parameters.currencies.push(currency));
    this.initializeCompanySector();
  }

  filterOtherTypes(otherTypes: Parameter[]) {
    if (this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES'))
      return otherTypes.filter((other) => other.value != 'SICAR' && other.value != 'Unspecified Type');
    return otherTypes.filter((other) => other.value != 'Unspecified Type');
  }
  showLinkSection() {
    this.state.showWebsiteSection = true;
    this.websiteLink = this.company.website != null ? this.company.website : '';
  }

  saveLink() {
    this.company.website =
      this.websiteLink.length != 0
        ? this.websiteLink.startsWith('http://') || this.websiteLink.startsWith('https://')
          ? this.websiteLink
          : `http://${this.websiteLink}`
        : null;
    this.state.showWebsiteSection = false;
  }

  isPortfolioCompany() {
    return !isUndefined(this.company.status) ? this.company.status == 'IN_PORTFOLIO' : false;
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

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  checkCompanyNameOrShortNameExistence() {
    this.companyService
      .checkCompanyNameOrShortNameExistence({
        name: this.oldCompanyName.toLowerCase() == this.company.name.toLowerCase() ? null : this.company.name,
        shortName:
          this.oldCompanyShortName.toLowerCase() == this.company.shortName.toLowerCase()
            ? null
            : this.company.shortName,
      })
      .subscribe((res) => {
        this.state.isDuplicateName = res.isDuplicatedName;
        this.isDuplicatedShortName = res.isDuplicatedShortName;

        if (
          !isNil(this.aboutCompanyData.company.statusOpportunity) &&
          this.aboutCompanyData.company.statusOpportunity != 'VALIDATED' &&
          !isNil(this.aboutCompanyData.fromTaskOpportunity) &&
          this.aboutCompanyData.fromTaskOpportunity
        ) {
          this.mainInformation.state.isDuplicatedCompanyName = res.isDuplicatedName;
          this.mainInformation.state.isDuplicatedShortName = res.isDuplicatedShortName;
        }
      });
  }

  async saveCompany() {
    this.company.companyOwners = [...this.owners];
    this.state.submitted = true;
    await this.companyService
      .checkCompanyNameOrShortNameExistence({
        name: this.oldCompanyName.toLowerCase() == this.company.name.toLowerCase() ? null : this.company.name,
        shortName:
          this.oldCompanyShortName.toLowerCase() == this.company.shortName.toLowerCase()
            ? null
            : this.company.shortName,
      })
      .toPromise()
      .then(async (res) => {
        this.state.isDuplicateName = res.isDuplicatedName;
        this.isDuplicatedShortName = res.isDuplicatedShortName;
        if (!this.validSave() && !this.aboutCompanyData.isFillMandatoryMode) {
          console.log('not valid save');
          return;
        }
        const hasCodeInjection = !(
          this.inputValidationState.isValidAddress &&
          this.inputValidationState.isValidAlias &&
          this.inputValidationState.isValidCompanyName &&
          this.inputValidationState.isValidFRBusinessDesc &&
          this.inputValidationState.isValidFRIndShareholding &&
          this.inputValidationState.isValidIdentYear &&
          this.inputValidationState.isValidShortName
        );
        if (hasCodeInjection) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'Some fields may contain code injection',
            'Code Injection',
          );
          return;
        }

        //this.company.companyLogo = this.companyLogo[0];
        this.extractCompanyKeyDates();
        if (isNil(this.aboutCompanyData.deal)) {
          // alert('A');
          await this.companyService
            .updateCompany(this.company)
            .toPromise()
            .then((res) => {
              this.company.convertToCompany(res);
              this.setDisplayAssociatedDealsSection();
              this.company.countriesOfOperations = [];
              this.getCompanyKeyDate();
              this.companyUpdated.emit('save');
            });
        } else {
          // alert('B');
          await this.aboutTheCompanyService
            .saveCompany(this.company, this.aboutCompanyData.deal.id)
            .toPromise()
            .then((res) => {
              this.company.convertToCompany(res);
              this.setDisplayAssociatedDealsSection();
              this.getCompanyKeyDate();
              this.companyUpdated.emit('save');
            });
        }
      });
  }

  saveCompanyTask() {
    console.log(this.company);

    this.state.submitted = true;
    if (!this.aboutCompanyData.isFillMandatoryMode) {
      return;
    }
    const hasCodeInjection = !(
      this.inputValidationState.isValidAddress &&
      this.inputValidationState.isValidAlias &&
      this.inputValidationState.isValidCompanyName &&
      this.inputValidationState.isValidFRBusinessDesc &&
      this.inputValidationState.isValidFRIndShareholding &&
      this.inputValidationState.isValidIdentYear &&
      this.inputValidationState.isValidShortName
    );
    if (hasCodeInjection) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }

    //  this.company.companyLogo = this.companyLogo[0];
    this.extractTaskCompanyKeyDates();

    return this.company;
  }

  extractCompanyKeyDates() {
    this.company.companyKeys = [];
    this.KeyDates.map((item) => {
      let companyKey = this.companyKeyDates.filter((elt) => elt.companyKeyParameter.id == item.id)[0];
      if (isNil(item.value) || item.value == '') companyKey.date = null;
      else companyKey.date = item.type == 'Number' ? new Date(item.value, 0, 1) : item.value;
      this.company.companyKeys.push(companyKey);
    });
  }

  extractTaskCompanyKeyDates() {
    this.KeyDates.map((item) => {
      let newCompanyKey = this.companyKeyDates.filter((elt) => elt.companyKeyParameter.id == item.id)[0];
      if (isNil(item.value) || item.value == '') newCompanyKey.date = null;
      else newCompanyKey.date = item.type == 'Number' ? new Date(item.value, 0, 1) : item.value;
      this.company.companyKeys.push(newCompanyKey);
    });
    this.company.companyKeys.map((elt) => {
      if (isNumeric(elt.date)) elt.date = new Date(elt.date, 0, 1);
    });
  }

  validSave(): boolean {
    if (this.featureToggleService.isApplicable('SECTORS_MODE.PRIMARY_SECONDARY_SECTOR')) {
      this.state.validSectorsPer = true;
    }
    if (this.company.hasGrant) {
      return (
        this.company.name.length != 0 &&
        this.company.shortName.length != 0 &&
        this.state.validCountriesPer &&
        this.state.validSectorsPer &&
        !this.state.isDuplicateName &&
        !this.isDuplicatedShortName &&
        this.validCustomFields &&
        !isNil(this.company.uniqueIdentifier) &&
        this.company.uniqueIdentifier != '' &&
        !this.isDuplicatedCompanyId
      );
    }
    return (
      this.company.name.length != 0 &&
      this.company.shortName.length != 0 &&
      !isNil(this.company.companyOwners) &&
      this.company.companyOwners.length != 0 &&
      this.state.validCountriesPer &&
      this.state.validSectorsPer &&
      !this.state.isDuplicateName &&
      !this.isDuplicatedShortName &&
      this.company.companyType != null &&
      this.validCustomFields &&
      !this.isDuplicatedCompanyId &&
      this.company.office != null
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  updateCompanySectores(event) {
    let sectors = this.company.sectors.filter((sector) => sector.percent == 100);
    if (sectors.length == 2) {
      let sectorToRemove = sectors.find((sector) => !isNil(sector.id));
      this.company.sectors.splice(this.company.sectors.indexOf(sectorToRemove), 1);
    }
  }

  showDpBoxLinkSection() {
    this.showDrpBoxLinkSection = true;
    this.dropboxLink = this.company.dropboxLink != null ? this.company.dropboxLink : '';
  }

  saveDrpBoxLink() {
    this.company.dropboxLink =
      this.dropboxLink.length != 0
        ? this.dropboxLink.startsWith('http://') || this.dropboxLink.startsWith('https://')
          ? this.dropboxLink
          : `http://${this.dropboxLink}`
        : null;
    this.showDrpBoxLinkSection = false;
    this.companyUpdated.emit(this.company);
  }

  checkNameExistence() {
    if (this.company.name.length > 0)
      this.companyService.checkCompanyNameExistence(this.company.name).subscribe((res) => {
        this.state.isDuplicatedCompanyName = res.result;
      });
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.aboutCompanyData.data?.hasUpdateAccess) && this.aboutCompanyData.data?.hasUpdateAccess;
  }

  canDisplayOwner(): boolean {
    return !isNil(this.canUpdateOwner) && this.canUpdateOwner;
  }

  ngAfterViewInit(): void {
    super.ngAfterViewInit();
    this.setUpdateOwner();
    if (!isNil(this.aboutCompanyData.relatedValidationTaskId) || this.aboutCompanyData.viewMode) {
      this.piplineService.makeReadOnly(this['renderer'], this['elementRef']);
    }
    this.mainInformation.companyUpdated.subscribe((company) => {
      this.company.uniqueIdentifier = company.uniqueIdentifier;
      this.companyIdChanged(this.company.uniqueIdentifier);
      this.companyUpdated.emit(company);
    });
  }

  updateDeal(event) {
    this.deal = event;
    this.updatedDealData.emit(this.deal);
  }

  updateCompany(event) {
    this.company = event;
    if (this.isStringValue(this.company.office) && this.isEmptyString(this.company.office)) {
      this.company.office = null;
    }
    this.updatedCompanyData.emit(this.company);
  }
  isStringValue(value) {
    return typeof value === 'string' || value instanceof String;
  }

  isEmptyString(value: String) {
    return value.trim() == '';
  }
  getId() {
    return this.data != null ? this.data.id : null;
  }

  getKeysConfiguration(data: any) {
    if (this.aboutCompanyData.isFillMandatoryMode) {
      return data;
    }
    return this.overviewFieldsUtilService.getKeysConfiguration(data);
  }

  setCompanyOwner() {
    if (!isNil(this.company.companyOwners))
      this.company.companyOwners.forEach((owner) => {
        owner.name = `${owner.firstName} ${owner.lastName}`;
      });
    this.owners = this.company.companyOwners;
  }

  onUnselectCompanyOwner(event?: any) {
    this.getLinkedToValue();
  }

  onSelectCompanyOwner(event?: any) {
    this.getLinkedToValue();
  }

  getLinkedToValue() {
    if (!isNil(this.fundProfileService)) {
      this.company.linkedTo = [];
      this.fundProfileService.getFundsByUserFundTeamBelong(this.owners.map((owner) => owner.id)).subscribe((res) => {
        this.company.linkedTo = res;
      });
    }
  }

  filterKeyDatesByCompanyCategory(companyKeyDateList: any[]) {
    return companyKeyDateList.filter((keydate) =>
      keydate.enabledCompanyCategories?.includes(this.aboutCompanyData.company?.category),
    );
  }

  validateCompanyProfile = (): boolean => {
    this.submitted = true;
    let isValid: boolean = true;
    let isValidTextfields: boolean = true;
    let isValidNumberFields: boolean = true;
    let isValidrequiredfields: boolean = true;
    let isValidrequiredMultiplesfields: boolean = true;
    let keys = this.companyProfileKeys;
    // console.log(this.company);
    this.companyProfile = this.company;
    // console.log(keys)
    let fieldsProperty = [
      'parentGroup',
      'monitoringCategory',
      'financialESGSector',
      'legalForm',
      'femaleLed',
      'youthLed',
      'businessModelType',
      'closingDate',
      'tags',
      'governorate',
      'delegation',
    ];
    let multiplesfieldsProperty = ['industry', 'subIndustry', 'countriesOfOperations', 'office'];
    let textFieldsProperty = [
      'phone',
      'name',
      'shortName',
      'uniqueIdentifier',
      'alias',
      'dropboxLink',
      'address',
      'companyDescription',
      'website',
      'businessDescription',
    ];
    let numberFieldsProperty = ['rib'];
    fieldsProperty.map((field) => {
      if (field == 'tags') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredfields =
            isValidrequiredfields && !isNil(this.companyProfile[field]) && this.companyProfile[field].length > 0;
        }
      } else if (field == 'governorate' || field == 'delegation') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredfields = isValidrequiredfields && !isNil(this.companyProfile?.fullAddress[field]?.id);
        }
      } else {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredfields = isValidrequiredfields && !isNil(this.companyProfile[field]);
        }
      }
    });
    multiplesfieldsProperty.map((field) => {
      // console.log(field)
      // console.log(this.overviewFieldsKeysConfiguration.get(field));
      // console.log(keys[this.overviewFieldsKeysConfiguration.get(field)])
      if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      )
        isValidrequiredMultiplesfields = isValidrequiredMultiplesfields && !isNil(this.companyProfile[field]);
    });
    // to be refined
    // console.log(this.overviewFieldsState["sectors"]);
    // console.log(this.isMandatoryField("sectors"))
    // console.log(this.overviewFieldsKeysConfiguration.get("sectors"))
    if (
      (this.featureToggleService.isApplicable('SECTORS_MODE.PRIMARY_SECONDARY_SECTOR') &&
        this.isMandatoryField('sectors') &&
        keys[this.overviewFieldsKeysConfiguration.get('sectors')]) ||
      (this.featureToggleService.isCompanyPortal() && this.isMandatoryField('sectors'))
    )
      isValidrequiredfields =
        isValidrequiredfields &&
        !isNil(this.companyProfile['groupIndustry']) &&
        this.companyProfile['groupIndustry'].length > 0 &&
        !isNil(this.companyProfile['companySector']) &&
        this.companyProfile['companySector'].length > 0;

    textFieldsProperty.map((field) => {
      if (field == 'address') {
        if (this.isMandatoryField('address') && keys[this.overviewFieldsKeysConfiguration.get('address')])
          isValidTextfields =
            isValidTextfields &&
            !isNil(this.companyProfile.fullAddress.address) &&
            this.companyProfile.fullAddress.address.length > 0;
      } else {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidTextfields =
            isValidTextfields && !isNil(this.companyProfile[field]) && this.companyProfile[field].length > 0;
        }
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

  isMandatoryField(field: string): boolean {
    let isVisible: any;
    if (this.overviewFieldsState[field] != undefined && this.overviewFieldsState[field].visibilityKey == null) {
      isVisible = true;
    } else {
      isVisible =
        this.overviewFieldsState[field] == undefined
          ? false
          : this.featureToggleService.isEnabledFields(this.overviewFieldsState[field].visibilityKey);
    }
    return isVisible && this.overviewFieldsState[field].displayed && this.overviewFieldsState[field].mandatory;
  }

  validateKeyDates() {
    this.extractCompanyKeyDates();
    console.log(this.configurableKeyDatesFieldsMap);
    console.log(this.companyKeyDates);
    let result = true;

    this.companyKeyDates.forEach((keyDate) => {
      if (
        this.configurableKeyDatesFieldsMap.get(keyDate.companyKeyParameter.value)?.displayed &&
        this.configurableKeyDatesFieldsMap.get(keyDate.companyKeyParameter.value)?.mandatory &&
        isNil(keyDate.date)
      )
        result = false;
    });

    return result;
  }

  getCompanyProfileFields() {
    let data = {
      mainInformationsKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_MAIN_INFORMATION']['ALL_FIELDS'],
      ),
      regionKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_REGION']['ALL_FIELDS'],
      ),
      internalContactKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_INTERNAL_CONTACTS']['ALL_FIELDS'],
      ),
      otherInformations: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_OTHER_INFORMATION']['ALL_FIELDS'],
      ),
      activity: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_ACTIVITY']['ALL_FIELDS'],
      ),
      dates: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['COMPANY_DATES']['ALL_FIELDS'],
      ),
      mainTerms: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutCompanyData.fieldSetsWithRelatedFields['MAIN_TERMS']['COMPANY_MAIN_TERMS'],
      ),
    };
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.overviewFieldsKeysConfiguration.forEach((key, value) => {
      if (
        (!isNil(data.regionKeys) && data.regionKeys[key]) ||
        (!isNil(data.otherInformations) && data.otherInformations[key]) ||
        (!isNil(data.internalContactKeys) && data.internalContactKeys[key]) ||
        (!isNil(data.activity) && data.activity[key]) ||
        (!isNil(data.mainInformationsKeys) && data.mainInformationsKeys[key]) ||
        (!isNil(data.mainTerms) && data.mainTerms[key]) ||
        (!isNil(data.dates) && data.dates[key])
      ) {
        this.companyProfileKeys[key] = true;
      }
    });
  }

  async initializeAboutCompanyFieldsConfiguration() {
    let env =
      this.featureToggleService.isCompanyPortal() ||
      (this.featureToggleService.isErp() && this.aboutCompanyData.fromTaskOpportunity)
        ? 'COMPANY'
        : 'ERP';

    if (this.company?.category == 'DEAL' && env == 'ERP') {
      this.currentEnvFieldsConfig = await this.dealCompanyOverviewService
        .getAboutDealCompanyFields(this.company.id)
        .toPromise();
    } else {
      let res = await this.dealCompanyOverviewService.getAboutCompanyFields().toPromise();
      this.overviewFieldsByEnv = res;
      this.overviewFieldsState = new EnvironmentOverviewFieldsState();
      let env =
        this.featureToggleService.isCompanyPortal() ||
        (this.featureToggleService.isErp() && this.aboutCompanyData.fromTaskOpportunity)
          ? 'COMPANY'
          : 'ERP';
      this.currentEnvFieldsConfig = this.overviewFieldsByEnv[env];
    }

    this.currentEnvFieldsConfig.map((field) => {
      if (this.overviewFieldsKeysConfiguration.has(field.label)) {
        this.overviewFieldsState[this.overviewFieldsKeysConfiguration.get(field.label)].mandatory = field.mandatory;
        this.overviewFieldsState[this.overviewFieldsKeysConfiguration.get(field.label)].displayed = field.displayed;
      }
    });
    this.getCustomAoutCompanyForm();
  }

  getVisiblityConfig() {
    let env =
      this.featureToggleService.isCompanyPortal() ||
      (this.featureToggleService.isErp() && this.aboutCompanyData.fromTaskOpportunity)
        ? 'COMPANY'
        : 'ERP';
    return this.company?.category == 'DEAL' && env == 'ERP'
      ? this.overviewFieldsState
      : this.customAboutCompanyConfigMap;
  }

  getCustomAoutCompanyForm() {
    this.formBuilderService.getFormByScope(SubModuleScopeEnum.COMPANY_PROFILE).subscribe((res: CustomForm) => {
      if (res) {
        const customAboutCompanyFieldsetsList: any[] = res.fieldSets;
        customAboutCompanyFieldsetsList.forEach((fieldset) => {
          fieldset.fields.forEach((about) => {
            let env =
              this.featureToggleService.isCompanyPortal() ||
              (this.featureToggleService.isErp() && this.aboutCompanyData.fromTaskOpportunity)
                ? 'COMPANY'
                : 'ERP';
            let id = about.relatedEnvironmentOverviewField.id;
            if (this.company?.category == 'DEAL' && env == 'ERP') {
              id = about.relatedOverviewField?.id;
            }
            const aboutConfig = this.currentEnvFieldsConfig.find((config) => config.overviewId === id);
            this.customAboutCompanyConfigMap.set(about.id, aboutConfig);
          });
        });
        console.log(this.customAboutCompanyConfigMap);
      }
    });
  }

  companyIdChanged(event) {
    if (event != '' && this.oldCompanyIdentifier != event && !isNil(event)) {
      this.companyService.checkCompanyIdExistence(event).subscribe((res) => {
        this.isDuplicatedCompanyId = res.result;
      });
    } else {
      this.isDuplicatedCompanyId = false;
    }

    if (event == '') this.company.uniqueIdentifier = null;
  }

  updateCompanyNameAndShortName(event) {
    const position: number = isNil(this.mainInformation.company.name)
      ? 0
      : this.mainInformation.company.name.indexOf('-');

    if (position !== -1 && position !== 0)
      this.mainInformation.company.name =
        event == ''
          ? this.mainInformation.company.name.substring(0, position)
          : `${this.mainInformation.company.name.substring(0, position)}-${event}`;
    else if (position === 0) this.mainInformation.company.name = event == '' ? event : `-${event}`;
    else if (position === -1)
      this.mainInformation.company.name =
        event == '' ? this.mainInformation.company.name : `${this.mainInformation.company.name}-${event}`;

    const index: number = isNil(this.mainInformation.company.shortName)
      ? 0
      : this.mainInformation.company.shortName.indexOf('-');

    if (index !== -1 && index !== 0)
      this.mainInformation.company.shortName =
        event == ''
          ? this.mainInformation.company.shortName.substring(0, index)
          : `${this.mainInformation.company.shortName.substring(0, index)}-${event}`;
    else if (index === 0) this.mainInformation.company.shortName = event == '' ? event : `-${event}`;
    else if (index === -1)
      this.mainInformation.company.shortName =
        event == '' ? this.mainInformation.company.shortName : `${this.mainInformation.company.shortName}-${event}`;

    this.mainInformation.verifyCompanyShortNameExistence(true);
    this.mainInformation.verifyCompanyShortNameExistence(false);
  }

  checkVisibilityFields(fieldSetsWithRelatedFieldElement) {
    let res = false;
    let specificFields = ['country', 'treeSectors', 'description', 'dropDownSectors', 'zipcode'];
    let keys = this.overviewFieldsUtilService.getUnfilledKeys(fieldSetsWithRelatedFieldElement);
    keys.forEach((key) => {
      if (
        !specificFields.includes(key) &&
        !isNil(this.overviewFieldsState[key]) &&
        this.overviewFieldsState[key].displayed == true
      )
        res = true;
      if (
        key == 'country' &&
        !isNil(this.overviewFieldsState['countryRegion']) &&
        this.overviewFieldsState['countryRegion'].displayed == true
      )
        res = true;
      if (
        key == 'zipcode' &&
        !isNil(this.overviewFieldsState['zip']) &&
        this.overviewFieldsState['zip'].displayed == true
      )
        res = true;
      if (
        (key == 'treeSectors' || key == 'dropDownSectors') &&
        !isNil(this.overviewFieldsState['sectors']) &&
        this.overviewFieldsState['sectors'].displayed == true
      )
        res = true;
      if (
        key == 'description' &&
        !isNil(this.overviewFieldsState['companyDescription']) &&
        this.overviewFieldsState['companyDescription'].displayed == true
      )
        res = true;
    });
    return res;
  }

  checkVisibilityStaticFieldset(fieldsetName: string, subSets: string, staticFieldsetHTML_ID: string) {
    let customFields = false;
    let staticFields = false;
    staticFields =
      this.aboutCompanyData.fieldSetsWithRelatedFields[fieldsetName][subSets] &&
      this.checkVisibilityFields(this.aboutCompanyData.fieldSetsWithRelatedFields[fieldsetName][subSets]);

    if (!isNil(this.customForm) && staticFieldsetHTML_ID != null) {
      customFields = this.checkVisibilityCustomFields(this.customForm?.fieldSets, staticFieldsetHTML_ID);
      this.customForm = { ...this.customForm };
    }
    return staticFields || customFields;
  }

  private checkVisibilityCustomFields(fieldSets, staticFieldsetHTML_ID: string) {
    let res = false;
    if (!isNil(fieldSets)) {
      for (let element of fieldSets) {
        if (element.htmlId === staticFieldsetHTML_ID) {
          for (let field of element.fields) {
            if (
              this.customAboutCompanyConfigMap.get(field.id) &&
              this.customAboutCompanyConfigMap.get(field.id).displayed == true
            )
              res = true;
          }
        }
      }
    }
    return res;
  }

  isDisabledCompanyType() {
    let disabledDealCompanyTypes = ['Investment Fund', 'Management Company', 'Direct Investment Company'];
    let disabledOtherCompanyTypes = ['Investment Fund', 'Management Company'];
    return (
      (this.company.category === 'OTHER' &&
        this.company?.companyType?.value === 'SICAR' &&
        this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES')) ||
      (this.company.category === 'OTHER' && disabledOtherCompanyTypes.includes(this.company?.companyType?.value)) ||
      (this.company.category === 'DEAL' && disabledDealCompanyTypes.includes(this.company?.companyType?.value))
    );
  }
  setUpdateOwner() {
    this.canUpdateOwner = this.aboutCompanyData?.data?.canUpdateOwner ?? false;
  }

  checkAllFieldsetsLoaded() {
    this.loading = Object.values(this.fieldsetsLoading).some((isLoading) => isLoading);
  }
}
