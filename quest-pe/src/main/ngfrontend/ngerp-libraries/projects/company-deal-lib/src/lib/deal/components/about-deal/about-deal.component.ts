import { Component, EventEmitter, Inject, Input, OnInit, Output, ViewChild } from '@angular/core';
import { isNil } from 'lodash';
import {
  AboutDealParameters,
  AboutDealViewModel,
  CompanyDetails,
  CustomFieldTypeEnum,
  CustomFieldValue,
  DealCheckDto,
  DealDetails,
  DealOverviewsCustomFormDtos,
  EnvironmentOverviewFieldsState,
  FieldConfigurationShortcut,
  InjectedFields,
  InvestmentEntity,
  MainTerms,
  OverviewFieldsConfigurationsMap,
  WindowDisplayConfiguration,
  CustomForm,
} from 'models-lib';
import { noop } from 'rxjs';
import { UploadServiceInterface } from '../../../interfaces/upload-service.interface';
import { ParameterStorageServiceInterface } from '../../../interfaces/parameter-storage-service.interface';
import { DealCompanyOverviewServiceInterface } from '../../../interfaces/deal-company-overview-service.interface';
import { PipelineServiceInterface } from '../../../interfaces/pipeline-service.interface';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';
import { OverviewFieldsUtilService } from 'utils-lib';
import { DealServiceInterface } from '../../../interfaces/deal-service.interface';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';
import { AboutDealAndCompanyFieldsComponent } from '../../../pipeline/components/profile/about-deal-and-company-fields/about-deal-and-company-fields.component';

enum INVESTMENTTYPE {
  COINV = 'COINV',
  INITIALINV = 'INITIALINV',
  CROSSINV = 'CROSSINV',
}

@Component({
  selector: 'app-about-deal',
  templateUrl: './about-deal.component.html',
  styleUrls: ['./about-deal.component.css'],
})
export class AboutDealComponent implements OnInit {
  @Input() aboutDealData;
  @Input() dealDetailsData: any;
  @Input() injectedFields: InjectedFields = new InjectedFields();

  @Output() updatedCompanyData: EventEmitter<any> = new EventEmitter();
  @Output() updatedDealData: EventEmitter<any> = new EventEmitter();
  @Output() dealUpdated: EventEmitter<any> = new EventEmitter();

  @ViewChild('dealProfile') dealProfile: AboutDealAndCompanyFieldsComponent;

  dealDetails = new DealDetails();
  isEditable: boolean = true;
  parameters: AboutDealParameters = new AboutDealParameters();
  totalByConfig: Map<string, any> = new Map();
  windowDisplayConfig: WindowDisplayConfiguration;
  viewModel: AboutDealViewModel = new AboutDealViewModel();
  @Input() submitted: boolean = false;
  icApprovals: any[] = [];
  approvalsToValidate: any[] = [];
  icApprovalStructure: any[] = [];
  dealICApproval: any[] = [];
  allDealDynamicMainTerms: any = [];
  unfilledDealDynamicMainTerms: any = [];
  taskId: number;
  dealCheckDto: DealCheckDto = new DealCheckDto();

  //the customForms related to the mandatory custom overviews!
  dealCustomOverviewForms: DealOverviewsCustomFormDtos = new DealOverviewsCustomFormDtos();

  //id: Custom-field's ID & value: correspondent value entity
  customKeyFigureValues = new Map<number, CustomFieldValue>();
  customOtherDealInfoValues = new Map<number, CustomFieldValue>();
  customValuationAtEntryValues = new Map<number, CustomFieldValue>();
  customDealOverviewValues = new Map<number, CustomFieldValue>();

  incommonData: any;
  profile: string;
  cashInOut: string;

  aboutDealParameters: AboutDealParameters;

  inputValidationState = {
    isValidSourceName: true,
    isValidFRInvThesis: true,
    isValidFRSrcCtxt: true,
    isValidFRUseFund: true,
    isValidFRIdentRisk: true,
    isValidFRSoughtTrans: true,
    isValidFRDescApprTrans: true,
    isValidFRComment: true,
  };

  isImageLoading: boolean;
  companyLogo: string | ArrayBuffer;
  init = false;
  isDuplicatedDeal: boolean = false;
  deal: any;
  dealView: any;
  dealKeys: any = {};
  overviewFieldsByEnv: any[];
  currentEnvFieldsConfig: FieldConfigurationShortcut[];
  overviewFieldsKeysConfiguration: Map<string, string>;
  overviewFieldsState: EnvironmentOverviewFieldsState = new EnvironmentOverviewFieldsState();
  customAboutDealConfigMap = new Map<number, FieldConfigurationShortcut>();
  icApprovalConfigurableFieldsMap = new Map<String, any>();
  dynamicMainTermsConfigFieldsMap = new Map<String, FieldConfigurationShortcut>();
  data: any;
  company: any;
  viewMode: any;
  isValidCustomKeyFigure: boolean = true;
  isValidCustomValuationAtEntry: boolean = true;
  isValidCustomOtherDealInfo: boolean = true;
  isValidCustomDealOverview: boolean = true;
  isValidDynamicCustomForms: boolean = true;

  constructor(
    @Inject('FeatureToggleService') public featureToggleService: FeatureToggleServiceInterface,
    @Inject('DealService') private dealService: DealServiceInterface,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Inject('CONFIG_OVERVIEW') private CONFIG: any,
    @Inject('PipelineService') private pipelineService?: PipelineServiceInterface,
    @Inject('DealCompanyOverviewService') private dealCompanyOverviewService?: DealCompanyOverviewServiceInterface,
    @Inject('TranslateService') private translateService?: any,
    private overviewFieldsUtilService?: OverviewFieldsUtilService,
    @Inject('ParameterStorageService') private parameterStorageService?: ParameterStorageServiceInterface,
    @Inject('UploadService') private uploadService?: UploadServiceInterface,
  ) {
    this.totalByConfig.set('Fcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('Lcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.totalByConfig.set('CoFcy', { firstValue: 'coInvEqFcy', secondValue: 'coInvQuasiEqFcy', total: 0 });
    this.totalByConfig.set('CoLcy', { firstValue: 'coInvEqLcy', secondValue: 'coInvQuasiEqLcy', total: 0 });
    this.totalByConfig.set('FoFcy', { firstValue: 'eqFcy', secondValue: 'quasiEqFcy', total: 0 });
    this.totalByConfig.set('FoLcy', { firstValue: 'eqLcy', secondValue: 'quasiEqLcy', total: 0 });
    this.windowDisplayConfig = new WindowDisplayConfiguration();

    this.translateService.get('FIELDS').subscribe((translation) => (this.profile = translation.DEAL_PROFILE));
    this.translateService.get('FIELDS').subscribe((translation) => (this.cashInOut = translation.DEAL_CASH_IN_OUT));

    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  }

  async ngOnInit() {
    this.isEditable = this.aboutDealData?.isEditable ?? true;

    this.setDealDetails();
    this.prepareIncommonDataToSend();
    this.initializeAboutDealFieldsConfiguration();
    await this.setAboutDealParameters();
    await this.getDealDetails();
    this.getRevalidationDeal();
    this.getParameters();
    if (this.aboutDealData == null || !this.aboutDealData.isRevalidation) this.getCustomFields();
    this.setInit();
  }

  setInit() {
    this.init = true;
  }

  async checkDuplicateDeal() {
    this.dealCheckDto.name = this.dealDetails.company.name;
    this.dealCheckDto.shortName = this.dealDetails.company.hasOwnProperty('shortName')
      ? this.dealDetails.company.shortName
      : this.dealDetails.company.name;

    this.dealCheckDto.uniqueIdentifier = this.dealDetails.company.uniqueIdentifier;
    this.dealCheckDto.firstInvestmentId =
      this.dealDetails.firstInvestmentEntity != null && this.dealDetails.firstInvestmentEntity.investmentEntity
        ? this.dealDetails.firstInvestmentEntity.investmentEntity.id
        : null;

    this.dealCheckDto.isCoInvestment = !isNil(this.dealDetails.investmentType)
      ? this.dealDetails.investmentType.investmentType == INVESTMENTTYPE.COINV
      : false;
    let res = await this.dealService.checkDealNameExistence(this.dealCheckDto).toPromise();

    this.isDuplicatedDeal = res['result'];
  }

  getCustomFields() {
    if (this.aboutDealData.isFillMandatoryMode) {
      console.log('isFillMandatoryMode,', this.aboutDealData.customDealOverviewFields);
      this.getCustomFieldsByOverviewIds([
        ...this.aboutDealData.customKeyFigureFields,
        ...this.aboutDealData.customValuationAtEntryFields,
        ...this.aboutDealData.customOtherDealInfoFields,
        ...this.aboutDealData.customDealOverviewFields,
      ]);
    } else {
      this.getAllCustomFields();
    }
  }

  setDealDetails() {
    this.dealDetails = this.dealDetailsData ?? new DealDetails();
  }

  async setAboutDealParameters() {
    if (this.aboutDealData?.aboutDealParameters == null) {
      this.aboutDealParameters = await this.pipelineService.getAboutDealParameters().toPromise();
    } else {
      this.aboutDealParameters = this.aboutDealData.aboutDealParameters;
    }
  }

  async getDealDetails() {
    this.deal = this.aboutDealData.deal;
    const isRelatedTask = !isNil(this.aboutDealData.relatedValidationTaskId) || !isNil(this.aboutDealData.taskId);
    const isViewMode = this.viewMode;
    const isFromTaskOpportunity = this.aboutDealData.fromTaskOpportunity;
    const isDealViewMode =
      !isNil(this.aboutDealData.deal) &&
      !isNil(this.aboutDealData.deal.statusOpportunity) &&
      this.aboutDealData.deal.statusOpportunity.length > 0;

    if (isRelatedTask || isViewMode || isFromTaskOpportunity || isDealViewMode) {
      this.getDetailsFromData();
      this.setInvestTypeProperties();
      this.setDealOwnerFullName();
      this.featureToggleService.isCompanyPortal() || isFromTaskOpportunity
        ? this.getDynamicICApprovalMandatoryFieldValues()
        : this.getDynamicICApprovalMandatoryField();
      this.checkDuplicateDealForTaskOpportunity();
    } else {
      await this.getDealDetailsByDealId();
    }
  }

  async checkDuplicateDealForTaskOpportunity() {
    if (this.aboutDealData.fromTaskOpportunity) await this.checkDuplicateDeal();
  }

  getDetailsFromData() {
    let deal = this.aboutDealData.deal;
    this.dealDetails = Object.assign(new DealDetails(), deal);
    this.dealDetails.company = this.aboutDealData.company ? this.aboutDealData.company : new CompanyDetails();
    if (this.dealDetails.firstInvestmentEntity == null) this.dealDetails.firstInvestmentEntity = new InvestmentEntity();
  }

  setInvestTypeProperties() {
    const isCoinvestType =
      !isNil(this.deal.investmentType) && this.deal.investmentType.investmentType == INVESTMENTTYPE.COINV;
    if (isCoinvestType) {
      this.setCoInvestmentProperties();
    } else {
      const header =
        !isNil(this.deal.investmentType) && this.deal.investmentType.investmentType == INVESTMENTTYPE.INITIALINV
          ? 'Initial Investment'
          : 'Cross Investment';
      this.setInvestmentProperties(header);
    }
  }

  setDealOwnerFullName() {
    if (this.dealDetails.dealOwners != null) {
      this.dealDetails.dealOwners.forEach((owner) => {
        owner.fullName = `${owner.firstName} ${owner.lastName}`;
      });
    }
  }

  getRevalidationDeal() {
    if (this.aboutDealData != null && this.aboutDealData.isRevalidation) {
      this.dealService.getRejectedDealOpportunityByRejectedCompany(this.aboutDealData.company.id).subscribe((res) => {
        this.deal = res;
        this.dealDetails = res;
        this.dealDetails.company = this.aboutDealData.company;
        this.aboutDealData.deal.company = res.companyDetails;
        this.aboutDealData.icApprovals = res.icApprovals;
        this.aboutDealData.iCAproval = res.icApprovals;
        if (this.aboutDealData.isRevalidation) {
          this.getDynamicICApprovalMandatoryFieldValues();
        }
        this.formBuilderService
          .getAboutDealCustomFields()
          .subscribe((customOverviewFields: DealOverviewsCustomFormDtos) => {
            this.dealCustomOverviewForms = customOverviewFields;
            this.initCustomFieldsValues(res);
          });
      });
    }
  }

  prepareIncommonDataToSend() {
    this.incommonData = { ...this.aboutDealData };
    if (!isNil(this.aboutDealData.taskId)) this.incommonData.taskId = this.aboutDealData.taskId;
    this.incommonData.viewMode = this.viewMode;
    this.incommonData.isFillMandatoryMode = this.aboutDealData.isFillMandatoryMode;
    this.incommonData.fieldSetsWithRelatedFields = this.aboutDealData.fieldSetsWithRelatedFields;
    this.incommonData.countriesOfOperations = this.aboutDealData.countriesOfOperations;
  }

  setInvestmentProperties = (investment: string) => {
    this.viewModel.investmentType = { displayName: investment };
    this.viewModel.icApprovalHeader = `IC Approval (${
      isNil(this.dealDetails.firstInvestmentEntity.investmentEntity)
        ? 'Unspecified Fund'
        : this.dealDetails.firstInvestmentEntity.investmentEntity.name
    })`;

    if (this.featureToggleService.isCompanyPortal()) this.viewModel.icApprovalHeader = 'IC Approval';
  };
  setCoInvestmentProperties = () => {
    isNil(this.dealDetails.secondInvestmentEntity) ? (this.dealDetails.secondInvestmentEntity = {}) : noop();
    this.viewModel.investmentType = { displayName: 'Co Investment' };
    this.viewModel.icApprovalHeader = `IC Approval (${this.dealDetails.firstInvestmentEntity.investmentEntity.name})`;
    this.viewModel.icApprovalCoHeader = `IC Approval ( Co Investment : ${this.dealDetails.secondInvestmentEntity?.investmentEntity?.name})`;
  };

  getParameters() {
    this.dealCompanyOverviewService.getIcApprovalInstrumentTypes().subscribe((res) => {
      this.icApprovalStructure = res;
      this.createConfigurableFieldsMap();
    });

    if (!this.featureToggleService.isCompanyPortal()) {
      this.dealCompanyOverviewService.getOverview(this.deal.id).subscribe((res) => {
        this.dealICApproval = res.overviewIcApproval.icApprovals;
        // this.deal = res;
      });
    }
    if (this.featureToggleService.isCompanyPortal() || this.aboutDealData.fromTaskOpportunity)
      this.getMainTermsForDealOpportunity();

    if (
      (!isNil(this.aboutDealData.relatedValidationTaskId) || !isNil(this.aboutDealData.taskId)) &&
      !isNil(this.dealDetails.overviewMainTerms)
    ) {
      this.dealDetails.overviewMainTerms.mainTerms.forEach((element) => {
        if (
          this.aboutDealData.dynamicDealMainTerm != null &&
          this.aboutDealData.dynamicDealMainTerm.find((e) => e == element.mainTermParameter.id)
        )
          this.unfilledDealDynamicMainTerms.push(element);
      });
    } else {
      this.dealCompanyOverviewService.getMainTermsParams().subscribe((res) => {
        this.allDealDynamicMainTerms = res;

        res.forEach((element) => {
          if (
            this.aboutDealData.dynamicDealMainTerm != null &&
            this.aboutDealData.dynamicDealMainTerm.find((e) => e == element.id)
          ) {
            let mainTerm = new MainTerms();
            mainTerm.mainTermParameter = this.allDealDynamicMainTerms.find((el) => el.id == element.id);
            this.unfilledDealDynamicMainTerms.push(mainTerm);
          }
        });
      });
    }
  }
  getMainTermsForDealOpportunity() {
    if (isNil(this.dealDetails.statusOpportunity) || this.dealDetails.statusOpportunity == '') {
      this.dealCompanyOverviewService.getMainTermsParams().subscribe((res) => {
        this.allDealDynamicMainTerms = res;
        this.getUnfilledDealDynamicMainTermsByMatrixVisibility(res);
      });
    } else {
      this.dealDetails.overviewMainTerms?.mainTerms.forEach((element) => {
        if (
          !isNil(this.dynamicMainTermsConfigFieldsMap.get(element.mainTermParameter.value)) &&
          this.dynamicMainTermsConfigFieldsMap.get(element.mainTermParameter.value).displayed == true
        )
          this.unfilledDealDynamicMainTerms.push(element);
      });
    }
  }

  isValidDynamicMainTerms() {
    let isValid = true;
    this.unfilledDealDynamicMainTerms.forEach((element) => {
      if (
        !isNil(this.dynamicMainTermsConfigFieldsMap.get(element.mainTermParameter.value)) &&
        this.dynamicMainTermsConfigFieldsMap.get(element.mainTermParameter.value).mandatory == true &&
        (isNil(element.value) || element.value.length == 0)
      )
        isValid = false;
    });
    return isValid;
  }
  getUnfilledDealDynamicMainTermsByMatrixVisibility(dynamicMainTerms) {
    dynamicMainTerms.forEach((element) => {
      if (
        !isNil(this.dynamicMainTermsConfigFieldsMap.get(element.value)) &&
        this.dynamicMainTermsConfigFieldsMap.get(element.value).displayed == true
      ) {
        let mainTerm = new MainTerms();
        mainTerm.mainTermParameter = this.allDealDynamicMainTerms.find((el) => el.id == element.id);
        this.unfilledDealDynamicMainTerms.push(mainTerm);
      }
    });
  }
  async getDealDetailsByDealId() {
    if (this.aboutDealData.deal.id != undefined) {
      await this.pipelineService
        .getDealDetailsById(this.aboutDealData.deal.id)
        .toPromise()
        .then((dealDetails) => {
          this.dealDetails = Object.assign(new DealDetails(), dealDetails);
          this.getDynamicICApprovalMandatoryField();
        });
    } else {
      this.getDynamicICApprovalPortalField();
    }
  }

  getDynamicICApprovalPortalField() {
    let dynamicICApproval: any = [];
    let res = this.parameterStorageService.dealOverviewParameters;

    res.icApprovalInstrumentTypes.forEach((element) => {
      let obj: any = {
        id: element.id,
        label: `${element.value} (Lcy)`,
        mandatory: false,
        value: null,
        type: 'ICApproval',
      };
      dynamicICApproval.push(obj);
      if (element.hasFcy) {
        let obj2: any = {
          id: element.id,
          label: `${element.value} (Fcy)`,
          mandatory: false,
          value: null,
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj2);
      }
    });
    dynamicICApproval.sort((a, b) => {
      return a.id - b.id;
    });
    this.icApprovals = dynamicICApproval;
  }

  getDynamicICApprovalMandatoryFieldValues() {
    let dynamicICApproval: any = [];
    this.aboutDealData.icApprovals.forEach((element) => {
      // let icAp = this.dealDetails.icApprovals.find(el => el.icApprovalInstrumentType.value == element.value);
      if (this.aboutDealData.iCAproval != null) {
        let obj: any = {
          id: element.id,
          label: `${element.icApprovalInstrumentType.value} (Lcy)`,
          mandatory: false,
          value: !isNil(element.lcyValue) ? element.lcyValue : null,
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj);
        if (element.icApprovalInstrumentType.hasFcy) {
          let obj2: any = {
            id: element.id,
            label: `${element.icApprovalInstrumentType.value} (Fcy)`,
            mandatory: false,
            value: !isNil(element.fcyValue) ? element.fcyValue : null,
            type: 'ICApproval',
          };
          dynamicICApproval.push(obj2);
        }
      }
    });
    dynamicICApproval.sort((a, b) => {
      return a.id - b.id;
    });
    this.icApprovals = dynamicICApproval;
  }

  getDynamicICApprovalMandatoryField() {
    let dynamicICApproval: any = [];
    let res = this.parameterStorageService.dealOverviewParameters;

    res.icApprovalInstrumentTypes.forEach((element) => {
      let icAp = this.dealDetails.icApprovals.find((el) => el.icApprovalInstrumentType.value == element.value);
      if (this.aboutDealData.iCAproval != null && this.aboutDealData.iCAproval.find((el) => el == element.id)) {
        let obj: any = {
          id: element.id,
          label: `${element.value} (Lcy)`,
          mandatory: false,
          value: !isNil(icAp) && !isNil(icAp.lcyValue) ? icAp.lcyValue : null,
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj);

        let obj2: any = {
          id: element.id,
          label: `${element.value} (Fcy)`,
          mandatory: false,
          value: !isNil(icAp) && !isNil(icAp.fcyValue) ? icAp.fcyValue : null,
          type: 'ICApproval',
        };
        dynamicICApproval.push(obj2);
      }
      element.subInstrumentType.forEach((subICApproval) => {
        let icSubAp: any;

        if (!isNil(icAp)) icSubAp = icAp.subIcApprovals.find((el) => el.subInstrumentType.type == subICApproval.type);
        if (
          this.aboutDealData.subICApproval != null &&
          this.aboutDealData.subICApproval.find((el) => el == subICApproval.id)
        ) {
          let obj: any = {
            id: subICApproval.id,
            label: `${subICApproval.value} (Lcy)`,
            value: !isNil(icSubAp) && !isNil(icSubAp.lcyValue) ? icSubAp.lcyValue : null,
            mandatory: false,
            type: 'SubICApproval',
          };
          dynamicICApproval.push(obj);
          let obj2: any = {
            id: subICApproval.id,
            label: `${subICApproval.value} (Fcy)`,
            value: !isNil(icSubAp) && !isNil(icSubAp.fcyValue) ? icSubAp.fcyValue : null,
            mandatory: false,
            type: 'SubICApproval',
          };
          dynamicICApproval.push(obj2);
        }
      });
    });
    this.parameters.investmentRange = res.investmentRange;
    this.icApprovals = dynamicICApproval;
  }

  getCustomFieldsByOverviewIds(overviewsIds: number[]) {
    this.formBuilderService
      .getCustomFieldsByRelatedOverviewIds(overviewsIds)
      .subscribe((customOverviewFields: DealOverviewsCustomFormDtos) => {
        this.dealCustomOverviewForms = customOverviewFields;
        this.initCustomFieldsValues(this.aboutDealData.deal);
      });
  }
  getAllCustomFields() {
    this.formBuilderService
      .getAboutDealCustomFields()
      .subscribe((customOverviewFields: DealOverviewsCustomFormDtos) => {
        this.dealCustomOverviewForms = customOverviewFields;
        this.initCustomFieldsValues(this.aboutDealData.deal);
      });
  }

  initCustomFieldsValues(dealDetails: DealDetails) {
    if (dealDetails.customKeyFigures != null) {
      for (let keyFigureValue of dealDetails.customKeyFigures.customFieldValues) {
        this.customKeyFigureValues.set(keyFigureValue.id.customFieldId, keyFigureValue);
      }
    }

    if (dealDetails.customValuationAtEntry != null) {
      for (let keyFigureValue of dealDetails.customValuationAtEntry.customFieldValues) {
        this.customValuationAtEntryValues.set(keyFigureValue.id.customFieldId, keyFigureValue);
      }
    }

    if (dealDetails.customDealInfo != null) {
      for (let keyFigureValue of dealDetails.customDealInfo.customFieldValues) {
        this.customOtherDealInfoValues.set(keyFigureValue.id.customFieldId, keyFigureValue);
      }
    }

    if (dealDetails.customDealOverview != null) {
      for (let keyFigureValue of dealDetails.customDealOverview.customFieldValues) {
        this.customDealOverviewValues.set(keyFigureValue.id.customFieldId, keyFigureValue);
      }
    }
  }

  handleKeyFiguresValues(value: CustomFieldValue) {
    this.customKeyFigureValues.set(value.id.customFieldId, value);
    this.isValidCustomKeyFigure = this.validCustomFormsSave(
      this.dealCustomOverviewForms.customKeyFiguresForm,
      this.customKeyFigureValues,
    );
  }

  handleValuationAtEntryValues(value: CustomFieldValue) {
    this.customValuationAtEntryValues.set(value.id.customFieldId, value);
    this.isValidCustomValuationAtEntry = this.validCustomFormsSave(
      this.dealCustomOverviewForms.customValuationAtEntryForm,
      this.customValuationAtEntryValues,
    );
  }

  handleDealInfoValues(value: CustomFieldValue) {
    this.customOtherDealInfoValues.set(value.id.customFieldId, value);
    this.isValidCustomOtherDealInfo = this.validCustomFormsSave(
      this.dealCustomOverviewForms.customDealInfoForm,
      this.customOtherDealInfoValues,
    );
  }

  handleDealOverviewValues(value: CustomFieldValue) {
    this.customDealOverviewValues.set(value.id.customFieldId, value);
    this.isValidCustomDealOverview = this.validCustomFormsSave(
      this.dealCustomOverviewForms.customDealOverviewsForm,
      this.customDealOverviewValues,
    );
  }
  handleDynamicCustomForms(value: CustomFieldValue, customForm: CustomForm) {
    this.customDealOverviewValues.set(value.id.customFieldId, value);
    this.isValidDynamicCustomForms = this.validCustomFormsSave(customForm, this.customDealOverviewValues);
  }

  isCoInvestedDeal() {
    return !isNil(this.dealDetails.investmentType) ? this.dealDetails.investmentType.investmentType == 'COINV' : false;
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  updateDeal(event) {
    let company = this.dealDetails.company;
    this.dealDetails = event;
    this.dealDetails.company = company;
    this.updatedDealData.emit(this.dealDetails);
  }

  updateCompany(event) {
    this.dealDetails.company = event;
    this.updatedCompanyData.emit(this.dealDetails.company);
  }

  getKeysConfiguration(data: any) {
    if (this.aboutDealData.isFillMandatoryMode) {
      return data;
    }
    return this.overviewFieldsUtilService.getKeysConfiguration(data);
  }

  hasUnfilledKeys(data: any) {
    return this.overviewFieldsUtilService.hasUnfilledKeys(data);
  }

  getUnfilledKeys(data: any) {
    return this.overviewFieldsUtilService.getUnfilledKeys(data);
  }

  removeSubstring(str: string, substring: string): string {
    const index = str.indexOf(substring);
    if (index !== -1) {
      return str.substring(0, index) + str.substring(index + substring.length);
    }
    return str;
  }

  stringContains(str: string, substring: string): boolean {
    return str.indexOf(substring) !== -1;
  }

  updateRevalidationDealIcApproval() {
    const lcy = ' (Lcy)';
    const fcy = ' (Fcy)';
    const icApproval: any[] = [];
    this.icApprovals.forEach((element) => {
      if (icApproval.find((el) => el.id === element.id) === undefined) {
        let label = element.label;
        if (this.stringContains(label, lcy)) {
          label = this.removeSubstring(label, lcy);
        } else if (this.stringContains(label, fcy)) {
          label = this.removeSubstring(label, fcy);
        }
        let obj = {
          id: element.id,
          value: label,
          subInstrumentType: [],
          hasFcy: true,
        };
        icApproval.push({
          id: element.id,
          icApprovalInstrumentType: obj,
          label,
          type: element.type,
          lcyValue: this.icApprovals.find((ele) => ele.id === element.id && ele.label.indexOf('Lcy') >= 0).value,
          fcyValue: this.icApprovals.find((ele) => ele.id === element.id && ele.label.indexOf('Fcy') >= 0)?.value,
        });
      }
    });
    this.dealDetails.icApprovals = icApproval;
  }

  updateIcApproval() {
    const icApproval: any[] = [];
    this.approvalsToValidate = this.icApprovals;
    this.icApprovals.forEach((element) => {
      if (icApproval.find((el) => el.id === element.id) === undefined) {
        icApproval.push({
          id: element.id,
          label: element.label,
          type: element.type,
          lcyValue: this.icApprovals.find((ele) => ele.id === element.id && ele.label.indexOf('Lcy') >= 0).value,
          fcyValue: this.icApprovals.find((ele) => ele.id === element.id && ele.label.indexOf('Fcy') >= 0)?.value,
        });
      }
    });
    this.icApprovals = icApproval;
    if (this.dealICApproval.length !== 0) {
      this.dealICApproval.forEach((icApproval) => {
        if (this.icApprovals.find((el) => el.id === icApproval.icApprovalInstrumentType.id)) {
          icApproval.fcyValue = this.icApprovals.find(
            (el) => el.id === icApproval.icApprovalInstrumentType.id,
          ).fcyValue;
          icApproval.lcyValue = this.icApprovals.find(
            (el) => el.id === icApproval.icApprovalInstrumentType.id,
          ).lcyValue;
        }
        icApproval.subIcApprovals.forEach((subIcApproval) => {
          if (this.icApprovals.find((el) => el.id === subIcApproval.subInstrumentType.id)) {
            subIcApproval.fcyValue = this.icApprovals.find(
              (el) => el.id === subIcApproval.subInstrumentType.id,
            ).fcyValue;
            subIcApproval.lcyValue = this.icApprovals.find(
              (el) => el.id === subIcApproval.subInstrumentType.id,
            ).lcyValue;
          }
        });
      });
      this.dealDetails.icApprovals = this.dealICApproval;
    } else {
      const icApprovalToSave: any[] = [];
      this.icApprovalStructure.forEach((icApproval) => {
        const obj: any = {
          icApprovalInstrumentType: icApproval,
          coIcApproval: true,
          fcyValue: this.icApprovals.find((el) => el.id === icApproval.id)
            ? this.icApprovals.find((el) => el.id === icApproval.id).fcyValue
            : null,
          lcyValue: this.icApprovals.find((el) => el.id === icApproval.id)
            ? this.icApprovals.find((el) => el.id === icApproval.id).lcyValue
            : null,
          subIcApprovals: [],
        };
        icApproval.subInstrumentType.forEach((subIcApproval) => {
          const obj2: any = {
            fcyValue: this.icApprovals.find((el) => el.id === subIcApproval.id)
              ? this.icApprovals.find((el) => el.id === subIcApproval.id).fcyValue
              : null,
            lcyValue: this.icApprovals.find((el) => el.id === subIcApproval.id)
              ? this.icApprovals.find((el) => el.id === subIcApproval.id).lcyValue
              : null,
            icApprovalInstrumentType: {},
            subInstrumentType: subIcApproval,
          };
          obj.subIcApprovals.push(obj2);
        });
        obj.coIcApproval = false;
        icApprovalToSave.push(obj);
      });
      this.dealDetails.icApprovals = icApprovalToSave;
    }
  }

  initializeAboutDealFieldsConfiguration() {
    this.dealCompanyOverviewService.getAboutCompanyFields().subscribe((res) => {
      console.log(`initialize about deal fields config lib${res}`);
      this.overviewFieldsByEnv = res;
      this.overviewFieldsState = new EnvironmentOverviewFieldsState();
      let env =
        this.featureToggleService.isCompanyPortal() ||
        (this.featureToggleService.isErp() && this.aboutDealData.fromTaskOpportunity)
          ? 'COMPANY'
          : 'ERP';
      this.currentEnvFieldsConfig = this.overviewFieldsByEnv[env];
      this.currentEnvFieldsConfig.map((field) => {
        if (this.overviewFieldsKeysConfiguration.has(field.label)) {
          this.overviewFieldsState[this.overviewFieldsKeysConfiguration.get(field.label)].mandatory = field.mandatory;
          this.overviewFieldsState[this.overviewFieldsKeysConfiguration.get(field.label)].displayed = field.displayed;
        }
        if (field?.relatedFieldSetEnum == 'DEAL_MAIN_TERMS' && field.mandatoryFieldsEnum == 'DEAL_DYNAMIC_MAIN_TERMS') {
          let config = new FieldConfigurationShortcut();
          config.displayed = field.displayed;
          config.mandatory = field.mandatory;

          this.dynamicMainTermsConfigFieldsMap.set(field.label, config);
        }
      });
      this.getCustomAboutDealForm();
      // this.createConfigurableFieldsMap();
    });
  }

  getCustomAboutDealForm() {
    this.formBuilderService.getFormByDealScopes().subscribe((res: any[]) => {
      if (res) {
        const customAboutDealFormsList: any[] = res;
        customAboutDealFormsList.forEach((form) => {
          const customAboutDealFieldsetsList: any[] = form.fieldSets;
          customAboutDealFieldsetsList.forEach((fieldset) => {
            fieldset.fields
              .filter((field) => field.fieldType != CustomFieldTypeEnum.retrieved_field)
              .forEach((about) => {
                const aboutConfig = this.currentEnvFieldsConfig.find(
                  (config) => config.overviewId === about.relatedEnvironmentOverviewField.id,
                );
                this.customAboutDealConfigMap.set(about.id, aboutConfig);
              });
          });
        });
      }
    });
  }

  validCustomFormsSave(customForm, values) {
    let isOverviewMandatory: boolean = false;
    for (let fieldSet of customForm.fieldSets) {
      for (let field of fieldSet.fields) {
        if (field.fieldType === CustomFieldTypeEnum.checkbox) continue;
        isOverviewMandatory = this.customAboutDealConfigMap.get(field.id)
          ? this.customAboutDealConfigMap.get(field.id).mandatory
          : false;

        if (field.required || isOverviewMandatory) {
          const foundkeyFiguresValue: CustomFieldValue = values.get(field.id);
          if (
            !foundkeyFiguresValue ||
            !foundkeyFiguresValue.values ||
            foundkeyFiguresValue.values.length == 0 ||
            foundkeyFiguresValue.values[0].value == null ||
            foundkeyFiguresValue.values[0].value === ''
          ) {
            return false;
          }
        }
      }
    }
    return true;
  }

  validateDealView = (): boolean => {
    let isValid = true;
    let isValidTextfields = true;
    let isValidNumberfields = true;
    let isValidrequiredfields = true;
    let isValidrequiredMultiplesfields = true;
    const keys = this.dealKeys;

    this.dealView = this.dealDetails;
    console.log(keys);
    const textFieldsProperty = [
      'comments',
      'allocationCriteria',
      'impactThesis',
      'identifiedRisk',
      'useOfFunds',
      'investmentThesis',
      'initialTicket',
      'investmentSize',
      'investmentSizeLcy',
      'initialTicketLcy',
      'anticipatedOwnership',
    ];
    const numberFieldsProperty = [
      'cashIn',
      'cashOut',
      'revenue',
      'salaries',
      'totalAssets',
      'numberOfEmployees',
      'netIncome',
      'netEquity',
      'netDebt',
      'ebitda',
      'premoneyEval',
      'postmoneyEval',
      'priceEarning',
      'priceToBook',
      'asOfYear',
      'exchangeRate',
    ];
    const multiplesfieldsProperty = [
      'countriesOfOperations',
      'spv',
      'singleCountryInvest',
      'sellers',
      'operationType',
      'investmentEntity',
    ];
    const fieldsProperty = ['dealOwners', 'investmentRange', 'currency', 'asOfDate', 'financialsCurrency'];
    fieldsProperty.map((field) => {
      if (field == 'financialsCurrency') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredfields = isValidrequiredfields && !isNil(this.dealView.company[field]);
          if (isNil(this.dealView.company[field])) console.log(`field: ${field} is required`);
        }
      } else if (
        this.isMandatoryField(field) &&
        !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
        keys[this.overviewFieldsKeysConfiguration.get(field)]
      ) {
        isValidrequiredfields = isValidrequiredfields && !isNil(this.dealView[field]);
        if (isNil(this.dealView[field])) console.log(`field: ${field} is required`);
      }
    });

    // to be refined
    console.log(this.isMandatoryField('initialTicket'));
    console.log(this.overviewFieldsKeysConfiguration.get('initialTicket'));

    textFieldsProperty.map((field) => {
      if (
        field == 'initialTicket' ||
        field == 'initialTicketLcy' ||
        field == 'investmentSizeLcy' ||
        field == 'investmentSize'
      ) {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidTextfields = isValidTextfields && !isNil(this.dealView.firstInvestmentEntity[field]);
          if (isNil(this.dealView.firstInvestmentEntity[field])) console.log(`field: ${field} is required`);
        }
      } else if (field == 'anticipatedOwnership') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidTextfields =
            isValidTextfields &&
            !isNil(this.dealView.company) &&
            !isNil(this.dealView.company[field] && this.dealView.company[field].length > 0);
          if (
            isNil(this.dealView.company) ||
            isNil(this.dealView.company[field]) ||
            this.dealView.company[field].length == 0
          )
            console.log(`field: ${field} is required`);
        }
      } else {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidTextfields = isValidTextfields && !isNil(this.dealView[field]) && this.dealView[field].length > 0;
          if (isNil(this.dealView[field]) || this.dealView[field].length == 0)
            console.log(`field: ${field} is required`);
        }
      }
    });
    numberFieldsProperty.map((field) => {
      if (field == 'cashIn') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidNumberfields =
            isValidNumberfields && !isNil(this.dealView[field]) && !isNil(this.dealView['cashInAmount']);
          if (isNil(this.dealView[field]) || isNil(this.dealView['cashInAmount']))
            console.log(`field: ${field} is required`);
        }
      } else if (field == 'cashOut') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidNumberfields =
            isValidNumberfields && !isNil(this.dealView[field]) && !isNil(this.dealView['cashOutAmount']);
          if (isNil(this.dealView[field]) || isNil(this.dealView['cashOutAmount']))
            console.log(`field: ${field} is required`);
        }
      } else if (
        field == 'salaries' ||
        field == 'revenue' ||
        field == 'totalAssets' ||
        field == 'numberOfEmployees' ||
        field == 'netIncome' ||
        field == 'netEquity' ||
        field == 'netDebt' ||
        field == 'ebitda' ||
        field == 'asOfYear'
      ) {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          if (
            this.isMandatoryField(field) &&
            !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
            keys[this.overviewFieldsKeysConfiguration.get(field)]
          ) {
            isValidNumberfields =
              isValidNumberfields && !isNil(this.dealView.company) && !isNil(this.dealView.company[field]);
            if (isNil(this.dealView.company) || isNil(this.dealView.company[field]))
              console.log(`field: ${field} is required`);
          }
        }
      } else {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          if (
            this.isMandatoryField(field) &&
            !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
            keys[this.overviewFieldsKeysConfiguration.get(field)]
          ) {
            isValidNumberfields = isValidNumberfields && !isNil(this.dealView) && !isNil(this.dealView[field]);
            if (isNil(this.dealView) || isNil(this.dealView[field])) console.log(`field: ${field} is required`);
          }
        }
      }
    });

    multiplesfieldsProperty.map((field) => {
      if (field == 'sellers') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredMultiplesfields =
            isValidrequiredMultiplesfields && !isNil(this.dealView[field]) && this.dealView[field].length > 0;
          if (isNil(this.dealView[field]) || this.dealView[field].length == 0)
            console.log(`field: ${field} is required`);
        }
      } else if (field == 'countriesOfOperations') {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredMultiplesfields =
            isValidrequiredMultiplesfields &&
            !isNil(this.dealView.company[field]) &&
            this.dealView.company[field].length > 0;
          if (isNil(this.dealView.company[field]) || this.dealView.company[field].length == 0)
            console.log(`field: ${field} is required`);
        }
      } else if (field == 'singleCountryInvest') {
        if (
          this.isMandatoryField('singleOrMultiCountryInvestment') &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredMultiplesfields = isValidrequiredMultiplesfields && !isNil(this.dealView[field]);
          if (isNil(this.dealView[field])) console.log(`field: ${field} is required`);
        }
      } else if (field == 'investmentEntity') {
        if (
          this.isMandatoryField('investmentEntity') &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredMultiplesfields =
            isValidrequiredMultiplesfields &&
            !isNil(this.dealView) &&
            !isNil(this.dealView.firstInvestmentEntity) &&
            !isNil(this.dealView.firstInvestmentEntity[field]);
          if (
            isNil(this.dealView) ||
            isNil(this.dealView.firstInvestmentEntity) ||
            isNil(this.dealView.firstInvestmentEntity[field])
          )
            console.log(`field: ${field} is required`);
        }
      } else {
        if (
          this.isMandatoryField(field) &&
          !isNil(this.overviewFieldsKeysConfiguration.get(field)) &&
          keys[this.overviewFieldsKeysConfiguration.get(field)]
        ) {
          isValidrequiredMultiplesfields = isValidrequiredMultiplesfields && !isNil(this.dealView[field]);
          if (isNil(this.dealView[field])) console.log(`field: ${field} is required`);
        }
      }
    });

    isValid =
      isValid && isValidTextfields && isValidrequiredfields && isValidNumberfields && isValidrequiredMultiplesfields;

    console.log('dealview valid ', isValid);
    // isValid = isValid && this.validateKeyDates();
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

  getAboutDealFields() {
    const data = {
      profileKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_PROFILE']['ALL_FIELDS'],
      ),
      figuresKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_KEY_FIGURES']['ALL_FIELDS'],
      ),
      multipleEntryKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'],
      ),
      ic_approvalKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_IC_APPROVAL']['ALL_FIELDS'],
      ),
      otherInformationsKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_OTHER_INFORMATION']['ALL_FIELDS'],
      ),
      mainTermsAllFieldsKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['MAIN_TERMS']['ALL_FIELDS'],
      ),
      mainTermsDealKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['MAIN_TERMS']['DEAL_MAIN_TERMS'],
      ),
      cashInOutKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.aboutDealData.fieldSetsWithRelatedFields['DEAL_CASH_IN_OUT']['ALL_FIELDS'],
      ),
    };
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.overviewFieldsKeysConfiguration.forEach((key, value) => {
      if (
        (!isNil(data.figuresKeys) && data.figuresKeys[key]) ||
        (!isNil(data.multipleEntryKeys) && data.multipleEntryKeys[key]) ||
        (!isNil(data.ic_approvalKeys) && data.ic_approvalKeys[key]) ||
        (!isNil(data.profileKeys) && data.profileKeys[key]) ||
        (!isNil(data.otherInformationsKeys) && data.otherInformationsKeys[key]) ||
        (!isNil(data.mainTermsAllFieldsKeys) && data.mainTermsAllFieldsKeys[key]) ||
        (!isNil(data.mainTermsDealKeys) && data.mainTermsDealKeys[key]) ||
        (!isNil(data.cashInOutKeys) && data.cashInOutKeys[key])
      ) {
        this.dealKeys[key] = true;
      }
    });
  }

  createConfigurableFieldsMap() {
    this.icApprovalStructure.map((instrumentType) => {
      let conf = this.currentEnvFieldsConfig.find((elt) => elt.label == instrumentType.value);
      let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
      this.icApprovalConfigurableFieldsMap.set(`${instrumentType.value} (Lcy)`, obj);
      if (instrumentType.hasFcy) this.icApprovalConfigurableFieldsMap.set(`${instrumentType.value} (Fcy)`, obj);
    });
  }

  validateIcApproval() {
    let isValid: boolean = true;
    this.dealDetails.icApprovals.map((instrumentType) => {
      if (this.isIcApprovalMandatoryField(instrumentType.icApprovalInstrumentType.value)) {
        isValid = isValid && instrumentType.lcyValue !== null;
        if (instrumentType.icApprovalInstrumentType.hasFcy) isValid = isValid && instrumentType.fcyValue !== null;
      }
    });
    return isValid;
  }

  isIcApprovalMandatoryField(field) {
    let conf = this.currentEnvFieldsConfig.find((elt) => elt.label == field);
    return conf.displayed && conf.mandatory;
  }

  checkVisibilityFields(fieldSetsWithRelatedFieldElement) {
    let specificFields = ['cashInAmount', 'cashOutAmount', 'country', 'singleInvestment'];
    let res = false;
    let keys = this.getUnfilledKeys(fieldSetsWithRelatedFieldElement);
    keys.forEach((key) => {
      if (
        !specificFields.includes(key) &&
        !isNil(this.overviewFieldsState[key]) &&
        this.overviewFieldsState[key].displayed == true
      )
        res = true;
      if (
        key == 'cashInAmount' &&
        !isNil(this.overviewFieldsState['cashIn']) &&
        this.overviewFieldsState['cashIn'].displayed == true
      )
        res = true;
      if (
        key == 'cashOutAmount' &&
        !isNil(this.overviewFieldsState['cashOut']) &&
        this.overviewFieldsState['cashOut'].displayed == true
      )
        res = true;
      if (
        key == 'country' &&
        !isNil(this.overviewFieldsState['countryRegion']) &&
        this.overviewFieldsState['countryRegion'].displayed == true
      )
        res = true;
      if (
        key == 'singleInvestment' &&
        !isNil(this.overviewFieldsState['singleOrMultiCountryInvestment']) &&
        this.overviewFieldsState['singleOrMultiCountryInvestment'].displayed == true
      )
        res = true;
    });
    return res;
  }

  isMandatoryMainTermField(mainTermField) {
    return (
      !this.aboutDealData?.isFillMandatoryMode &&
      !isNil(this.dynamicMainTermsConfigFieldsMap.get(mainTermField)) &&
      this.dynamicMainTermsConfigFieldsMap.get(mainTermField).mandatory
    );
  }

  isDealProfileContainingInjectedFields() {
    return (
      this.injectedFields.injectedWorkflow ||
      this.injectedFields.injectedCompany ||
      this.injectedFields.injectedConfidential
    );
  }

  checkVisibilityCustomFields(fieldSets) {
    let res = false;
    for (let fieldSet of fieldSets) {
      for (let field of fieldSet.fields)
        if (
          this.customAboutDealConfigMap.get(field.id) &&
          this.customAboutDealConfigMap.get(field.id).displayed == true
        )
          res = true;
    }
    return res;
  }

  checkKeyFiguresVisibilityFieldset() {
    return (
      (this.aboutDealData.fieldSetsWithRelatedFields['DEAL_KEY_FIGURES']['ALL_FIELDS'] &&
        this.checkVisibilityFields(this.aboutDealData.fieldSetsWithRelatedFields['DEAL_KEY_FIGURES']['ALL_FIELDS'])) ||
      this.checkVisibilityCustomFields(this.dealCustomOverviewForms.customKeyFiguresForm.fieldSets)
    );
  }

  checkMultipleAtEntryVisibilityFieldset() {
    return (
      (this.aboutDealData.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'] &&
        this.checkVisibilityFields(
          this.aboutDealData.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'],
        )) ||
      this.checkVisibilityCustomFields(this.dealCustomOverviewForms.customValuationAtEntryForm.fieldSets)
    );
  }

  checkOtherInformationVisibilityFieldset() {
    return (
      (this.aboutDealData.fieldSetsWithRelatedFields['DEAL_OTHER_INFORMATION']['ALL_FIELDS'] &&
        this.checkVisibilityFields(
          this.aboutDealData.fieldSetsWithRelatedFields['DEAL_OTHER_INFORMATION']['ALL_FIELDS'],
        )) ||
      this.checkVisibilityCustomFields(this.dealCustomOverviewForms.customDealInfoForm.fieldSets)
    );
  }

  checkIcApprovalsVisibilityFieldset() {
    let res = false;
    this.icApprovals.forEach((element) => {
      if (
        this.icApprovalConfigurableFieldsMap.get(element.label) &&
        !isNil(this.icApprovalConfigurableFieldsMap.get(element.label)) &&
        this.icApprovalConfigurableFieldsMap.get(element.label).displayed
      ) {
        res = true;
      }
    });
    return res;
  }

  checkVisibilityCustomFieldset(fieldset) {
    let res = false;
    for (let field of fieldset.fields) {
      if (this.customAboutDealConfigMap.get(field.id) && this.customAboutDealConfigMap.get(field.id).displayed)
        res = true;
    }
    return res;
  }
}
