import { Component, ElementRef, Inject, Input, OnInit, Renderer2, ViewChild, ViewContainerRef } from '@angular/core';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { OverviewParameters } from '../../../../models/overview-parameters';
import { DealCompanyOverview } from '../../../../models/deal-company-overview';
import { isNil } from 'lodash';
import { forkJoin, noop, Observable } from 'rxjs';
import {
  AboutDealViewModel,
  Address,
  CompanyKeyDate,
  CustomField,
  CustomFieldSet,
  CustomFieldValue,
  CustomForm,
  DealVisibility,
  FieldConfigurationShortcut,
  MainTerms,
  OverviewFieldsConfigurationsMap,
  Parameter,
  SubmittedForm,
  SubModuleScopeEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { TreeNode } from 'primeng/api';
import { ADD_ACTIVITY_CONFIG } from '../../../../../crm-activity/crm-activity.config';
import { UploadService } from '../../../../../utils/services/upload.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { CompanyDealComponent } from '../company-deal/company-deal.component';
import { COMPANY_DEAL_DIALOG_CONFIG, DIBURSEMENT_CONFIG } from 'src/app/pipeline/pipeline.config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { FinancialMetricSummaryComponent } from '../financial-metric-summary/financial-metric-summary.component';
import { DealDetailsComponent } from '../../deal-details.component';
import { INVESTOR_DETAILS_CONFIG } from 'src/app/investors/investors.config';
import { TranslateService } from '@ngx-translate/core';
import { DealOverviewState } from 'src/app/pipeline/models/deal-overview-state';
import { DisbursementSheetComponent } from 'company-deal-lib';
import { saveAs } from 'file-saver';
import { OtherAeParameter } from 'src/app/pipeline/models/other-ae-parameter';
import { KeyFigures } from 'src/app/pipeline/models/key-figures';
import { DealService } from 'src/app/deal/services/deal.service';
import { AuditComponent, OverviewFieldsUtilService } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { EditMultiplesComponent } from '../overview-sections/edit-multiples/edit-multiples.component';
import { EditCashInCashOutComponent } from '../overview-sections/edit-cash-in-cash-out/edit-cash-in-cash-out.component';
import { EditCompanySizeComponent } from '../overview-sections/edit-company-size/edit-company-size.component';
import { EditCompanyProfileComponent } from '../overview-sections/edit-company-profile/edit-company-profile.component';
import { EditMainTermsComponent } from '../overview-sections/edit-main-terms/edit-main-terms.component';
import { EditDealInformationsComponent } from '../overview-sections/edit-deal-informations/edit-deal-informations.component';
import { EditIcApprovalComponent } from '../overview-sections/edit-ic-approval/edit-ic-approval.component';
import { IcApprovalSectionData } from 'src/app/pipeline/models/overview/ic-approval-section-data';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FormBuilderService } from '../../../../../custom-form/services/form-builder.service';
import { CONFIG } from '../../../../../../environments/overviewFieldsConfig';
import { isNumeric } from 'jquery';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { AiInsightDTO } from '../../../../../ia-chat/models/AiInsightDTO';

enum INVESTMENTTYPE {
  COINV = 'COINV',
  INITIALINV = 'INITIALINV',
  CROSSINV = 'CROSSINV',
}

@Component({
  selector: 'app-deal-company-dashboard',
  templateUrl: './deal-company-dashboard.component.html',
  styleUrls: ['./deal-company-dashboard.component.css'],
})
export class DealCompanyDashboardComponent extends AuditComponent implements OnInit {
  @ViewChild('MetricsAtEntry', { read: ViewContainerRef, static: true }) metricsContainer: ViewContainerRef;
  parameters: OverviewParameters = new OverviewParameters();
  dealOverview: DealCompanyOverview = new DealCompanyOverview();
  viewModel: AboutDealViewModel = new AboutDealViewModel();
  items = [];
  revenueTitle: string = 'COMPANY.REVENUE';
  ebitdaTitle: string = 'COMPANY.EBITDA';
  hasUpdateAccess: boolean = true;
  display: boolean;
  deals = [];
  values = ['xx'];
  isImageLoading: boolean;
  imageToShow: string | ArrayBuffer;
  isPortfolioCompany: boolean;
  icApprovalInstrumentTotals: Totals = new Totals();
  state: DealOverviewState = new DealOverviewState();
  isCoInvForkStatus: boolean = false;
  overviewFieldsByStatus: any[];
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  icApprovalColumns: { field: string; header: string; width: string }[];
  icApprovalTree: TreeNode[] = [];
  overviewFieldsConfiguration: Map<string, string>;
  currentStatusFieldsConfig: FieldConfigurationShortcut[];
  configurableFieldsMap = new Map<String, any>();
  configurableIcApprovalsFieldsMap = new Map<String, any>();
  configurableKeyDatesFieldsMap = new Map<String, any>();
  mainTermsParameters: Parameter[] = [];
  keyFiguresParameters: Parameter[] = [];
  cashInOutParameters: Parameter[] = [];
  dynamicKeyFigures: any[][] = [];
  componentName: any;
  dealTranslate: any;
  regex = new RegExp(' ', 'g');
  mainTermsItems: any[] = [];
  mainTerm: String;
  companyTranslate: any;
  editDealCompanyOverviewTranslate: any;
  dealAndCompanyTranslate: any;
  countryName: string = '-';
  validCustomFields: boolean = true;
  valuationParameters: any[] = [];

  //CustomField Lists for key figures, valuation at entry & other deal info
  customKeyFiguresList: CustomField[] = [];
  customValuationAtEntryList: CustomField[] = [];
  customDealInfoForm: CustomForm = new CustomForm();

  //Map<key: id of customField, value: CustomFieldValue dto> for key figures, valuation at entry & other deal info
  customKeyFiguresValuesMap = new Map<number, CustomFieldValue>();
  customValuationAtEntryValuesMap = new Map<number, CustomFieldValue>();
  customDealInfoValuesMap = new Map<number, CustomFieldValue>();

  //Map<key: id of customField, value: config of related overviewField> for key figures, valuation at entry & other deal info
  customKeyFiguresConfigMap = new Map<number, FieldConfigurationShortcut>();
  customValuationAtEntryConfigMap = new Map<number, FieldConfigurationShortcut>();
  customDealInfoConfigMap = new Map<number, FieldConfigurationShortcut>();
  customDealOverviewsConfigMap = new Map<number, FieldConfigurationShortcut>();
  submitted: boolean = false;
  dealOverviewFormLoaded: boolean = false;

  revisionId: number;
  fullAddress: string = '-';
  fieldSetsWithRelatedFields: any = {};
  companyProfileKeys: any = {};
  overviewFieldsKeysConfiguration: Map<string, string>;
  overviewFieldsConfig = CONFIG.FieldsConfig;
  fieldLabelToPropertyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  fieldPropertyToKeyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  isGptLoading: boolean = false;
  dealAiAnalysis: any = null;

  constructor(
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private overviewService: OverviewService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
    private windowConfigService: WindowConfigService,
    private uploadService: UploadService,
    private moduleLoadService: ModuleLoadService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    private translate: TranslateService,
    private dealService: DealService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private formbuilderService: FormBuilderService,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    private sanitizer: DomSanitizer,
  ) {
    super(sharedService);
    this.overviewFieldsConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    this.translateService.get('DEAL').subscribe((res) => {
      this.dealTranslate = res;
    });
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.icApprovalColumns = [
      { field: '', header: '', width: '120px' },
      { field: 'AmountInLcy', header: this.dealTranslate.AMOUNT_IN_LCY, width: '150px' },
    ];
    this.translateService.get('COMPANY').subscribe((res) => {
      this.companyTranslate = res;
    });
    this.translateService.get('EDIT_DEAL_COMPANY_OVERVIEW').subscribe((res) => {
      this.editDealCompanyOverviewTranslate = res;
    });
    this.translateService.get('DEAL_AND_COMPANY').subscribe((res) => {
      this.dealAndCompanyTranslate = res;
    });
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
    this.getCompanyProfileFields();
    console.log(this.companyProfileKeys);
  }

  async ngOnInit() {
    this.dealOverview = this.data?.dealOverview;
    this.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
    await this.getDealDetails();
    this.injectMetricsComponent();
    this.getCompanyProfileParams();
    this.getDealInfoParams();
    this.getCashInCashOut();
    this.setKeyFigures();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    console.log('overview field state in dashboard', this.overviewFieldsState);
    console.log('ic approval', this.icApprovalTree);
  }

  getCompanyProfileFields() {
    this.companyProfileKeys = {
      ...this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_MAIN_INFORMATION']['ALL_FIELDS'],
      ),
    };
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.overviewFieldsKeysConfiguration.forEach((key, value) => {
      if (
        this.fieldSetsWithRelatedFields['COMPANY_REGION']['ALL_FIELDS'][key] ||
        this.fieldSetsWithRelatedFields['COMPANY_OTHER_INFORMATION']['ALL_FIELDS'][key] ||
        this.fieldSetsWithRelatedFields['COMPANY_ACTIVITY']['ALL_FIELDS'][key] ||
        this.fieldSetsWithRelatedFields['COMPANY_DATES']['ALL_FIELDS'][key]
      ) {
        this.companyProfileKeys[key] = true;
      }
    });
  }

  getValuation() {
    this.dealCompanyOverviewService.getValuationParams().subscribe((res) => {
      this.valuationParameters = [...res];
      if (isNil(this.dealOverview.multiples.valuationAtEntry)) this.dealOverview.multiples.valuationAtEntry = [];
      this.valuationParameters.forEach((p) => {
        let valuation = undefined;
        valuation = this.dealOverview.multiples.valuationAtEntry.find((el) => el.parameter.id == p.id);
        if (valuation == undefined) {
          this.dealOverview.multiples.valuationAtEntry.push({
            label: p.value,
            parameter: p,
            value: 0,
          });
        }
      });
    });
  }

  setMainTermsItems() {
    this.mainTermsItems = [
      {
        label: this.companyTranslate.BUSINESS_DESCRIPTION,
        value: 'businessDescription',
        displayed:
          this.overviewFieldsState['businessDescription'].displayed &&
          this.featureToggleService.isVisible('COMPANY.BUSINESS_DESCRIPTION'),
        disabled:
          this.dealOverview.overviewMainTerms.businessDescription == null ||
          this.dealOverview.overviewMainTerms.businessDescription.length == 0,
      },
      {
        label: this.editDealCompanyOverviewTranslate.SOUGHT_TRANSACTION,
        value: 'soughtTransaction',
        displayed:
          this.overviewFieldsState['soughtTransaction'].displayed &&
          this.featureToggleService.isVisible('EDIT_DEAL_COMPANY_OVERVIEW.SOUGHT_TRANSACTION'),
        disabled:
          this.dealOverview.overviewMainTerms.soughtTransaction == null ||
          this.dealOverview.overviewMainTerms.soughtTransaction.length == 0,
      },
      {
        label: this.dealTranslate.APPROVED_TRANSACTION,
        value: 'descriptionApprovedTransaction',
        displayed:
          this.overviewFieldsState['descriptionApprovedTransaction'].displayed &&
          this.featureToggleService.isVisible('DEAL.APPROVED_TRANSACTION'),
        disabled:
          this.dealOverview.overviewMainTerms.descriptionApprovedTransaction == null ||
          this.dealOverview.overviewMainTerms.descriptionApprovedTransaction.length == 0,
      },
      {
        label: this.dealTranslate.INVESTMENT_THESIS,
        value: 'investmentThesis',
        displayed: this.overviewFieldsState['investmentThesis'].displayed,
        disabled:
          this.dealOverview.overviewMainTerms.investmentThesis == null ||
          this.dealOverview.overviewMainTerms.investmentThesis.length == 0,
      },

      {
        label: this.dealTranslate.IMPACT_THESIS,
        value: 'impactThesis',
        displayed:
          this.overviewFieldsState['impactThesis'].displayed &&
          this.featureToggleService.isVisible('DEAL.IMPACT_THESIS'),
        disabled:
          this.dealOverview.overviewMainTerms.impactThesis == null ||
          this.dealOverview.overviewMainTerms.impactThesis.length == 0,
      },
      {
        label: this.dealTranslate.SOURCING_CONTEXT,
        value: 'sourcingContext',
        displayed:
          this.overviewFieldsState['sourcingContext'].displayed &&
          this.featureToggleService.isVisible('DEAL.SOURCING_CONTEXT'),
        disabled:
          this.dealOverview.overviewMainTerms.sourcingContext == null ||
          this.dealOverview.overviewMainTerms.sourcingContext.length == 0,
      },
      {
        label: this.dealTranslate.USE_OF_FUNDS,
        value: 'useOfFunds',
        displayed: this.overviewFieldsState['useOfFunds'].displayed,
        disabled:
          this.dealOverview.overviewMainTerms.useOfFunds == null ||
          this.dealOverview.overviewMainTerms.useOfFunds.length == 0,
      },
      {
        label: this.dealTranslate.IDENTIFIED_RISKS,
        value: 'identifiedRisk',
        displayed: this.overviewFieldsState['identifiedRisk'].displayed,
        disabled:
          this.dealOverview.overviewMainTerms.identifiedRisk == null ||
          this.dealOverview.overviewMainTerms.identifiedRisk.length == 0,
      },
      {
        label: this.companyTranslate.INDICATIVE_SHAREHOLDING,
        value: 'shareholdingText',
        displayed:
          this.overviewFieldsState['shareholdingText'].displayed &&
          this.featureToggleService.isVisible('COMPANY.INDICATIVE_SHAREHOLDING'),
        disabled:
          this.dealOverview.overviewMainTerms.shareholdingText == null ||
          this.dealOverview.overviewMainTerms.shareholdingText.length == 0,
      },
      {
        label: 'KPIs',
        value: 'kpis',
        displayed:
          this.overviewFieldsState['kpis'].displayed && this.featureToggleService.isVisible('DEAL_AND_COMPANY.KPIS'),
        disabled:
          this.dealOverview.overviewMainTerms.kpis == null || this.dealOverview.overviewMainTerms.kpis.length == 0,
      },
      {
        label: this.companyTranslate.KEY_STAKEHOLDERS,
        value: 'keyStakeholders',
        displayed:
          this.overviewFieldsState['keyStakeholders'].displayed &&
          this.featureToggleService.isVisible('DEAL_AND_COMPANY.KEY_STAKEHOLDERS'),
        disabled:
          this.dealOverview.overviewMainTerms.keyStakeholders == null ||
          this.dealOverview.overviewMainTerms.keyStakeholders.length == 0,
      },
      {
        label: this.dealTranslate.OFFICERS_DIRECTORS,
        value: 'officersAndDirectors',
        displayed:
          this.overviewFieldsState['officersAndDirectors'].displayed &&
          this.featureToggleService.isVisible('OFFICERS_DIRECTORS.IDENTIFIED_RISKS'),
        disabled:
          this.dealOverview.overviewMainTerms.officersAndDirectors == null ||
          this.dealOverview.overviewMainTerms.officersAndDirectors.length == 0,
      },
    ];

    this.dealOverview.overviewMainTerms.mainTerms.map((mainTerm) => {
      let item = {
        label: mainTerm.mainTermParameter.value,
        value: mainTerm.value,
        displayed: mainTerm.mainTermParameter.active
          ? this.overviewFieldsState[mainTerm.mainTermParameter.value.replace(this.regex, '')].displayed
          : false,
        disabled: mainTerm.value == null || mainTerm.value.length == 0,
        isDynamic: true,
      };
      this.mainTermsItems.push(item);
    });
  }

  changeMainTerms(event, item, overlaypanel: OverlayPanel) {
    this.mainTerm = item.isDynamic ? item.value : this.dealOverview.overviewMainTerms[item.value];
    overlaypanel.toggle(event);
  }

  SetDealDetails() {
    if (this.data.readOnly == true)
      this.dealOverview = Object.assign(new DealCompanyOverview(), this.data.dealOverview);
    //this.getDetails();
  }

  getIcApprovalInstrumentTypes() {
    this.dealCompanyOverviewService.getIcApprovalInstrumentTypes().subscribe((res) => {
      this.parameters.icApprovalInstrumentTypes = [...res];
      this.setIcApprovalsColumn();
      this.createTreeNode(res);
      this.createConfigurableFieldsMap();
    });
  }

  getCompanyProfileParams() {
    this.dealCompanyOverviewService.getCompanyProfileParams().subscribe((res) => {
      this.parameters.companyProfileParams = [...res];
      this.parameters.companyProfileParams.map((param) => {
        if (
          this.dealOverview.companyProfile.companyProfileparams.filter((elt) => elt.otherParameter.id == param.id)
            .length == 0
        ) {
          let newParam = new OtherAeParameter();
          newParam.otherParameter = param;
          this.dealOverview.companyProfile.companyProfileparams.push(newParam);
        }
      });
    });
  }

  getCompanyClosingDate() {
    if (this.dealOverview?.companyProfile != null) {
      this.dealOverview.companyProfile.closingDate = new Date(this.dealOverview?.companyProfile.closingDate);
    }
  }

  getDealInfoParams() {
    this.dealCompanyOverviewService.getDealInfoParams().subscribe((res) => {
      this.parameters.dealInfoParams = [...res];
      this.parameters.dealInfoParams.map((param) => {
        if (this.dealOverview.dealInfo.dealInfoparams.filter((elt) => elt.otherParameter.id == param.id).length == 0) {
          let newParam = new OtherAeParameter();
          newParam.otherParameter = param;
          this.dealOverview.dealInfo.dealInfoparams.push(newParam);
        }
      });
    });
  }

  getCashInCashOut() {
    this.dealCompanyOverviewService.getCashInCashOut().subscribe((res) => {
      console.log('cashRes', res);
      this.parameters.cashInOutParams = [...res];
      this.parameters.cashInOutParams.map((param) => {
        // if (this.dealOverview.cashInOut.cashInOutParams.filter(elt => elt.otherParameter.id == param.id).length == 0) {
        let newParam = new OtherAeParameter();
        newParam.otherParameter = param;
        console.log(this.dealOverview.cashInOut);
        this.dealOverview.cashInOut.cashInOutParams.push(newParam);
        console.log('cashParam', this.dealOverview.cashInOut.cashInOutParams);
        // }
      });
    });
  }

  getCompanyKeyDateparameters() {
    this.dealCompanyOverviewService.getCompanykeyDateParameters().subscribe((res) => {
      this.parameters.companyKeyDate = [...res];
      this.parameters.companyKeyDate.map((keyDate) => {
        let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == keyDate.value);
        let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
        //this.configurableFieldsMap.set(keyDate.value, obj);
        this.configurableKeyDatesFieldsMap.set(keyDate.value, obj);
      });
      this.setCompanyKeyDates();
    });
  }

  updateCompanyKeyDatesItems(newCompanyKeys: CompanyKeyDate[]) {
    newCompanyKeys.map((keyDate) => {
      if (!isNil(keyDate.date))
        this.items.find((item) => item.label == keyDate.companyKeyParameter.value).value = keyDate.companyKeyParameter
          .yearDate
          ? new Date(keyDate.date).getFullYear()
          : new Date(keyDate.date);
    });
  }

  setCompanyKeyDates() {
    this.items = [];
    this.parameters.companyKeyDate.map((keyDate) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == keyDate.value);
      if (conf.displayed) {
        let obj = { label: keyDate.value, value: null, type: keyDate.yearDate ? 'Number' : 'Date' };
        this.dealOverview.companyProfile.companyKeys
          .filter((elt) => elt.companyKeyParameter.id == keyDate.id)
          .map((targetKeyDate) => {
            if (!isNil(targetKeyDate.date))
              obj.value = keyDate.yearDate ? new Date(targetKeyDate.date).getFullYear() : new Date(targetKeyDate.date);
          });
        this.items.push(obj);
      }
    });
  }

  consolLog(rowNode, rowData) {
    console.log('rowNode=', rowNode, '   rowData==', rowData);
  }

  createTreeNode(instrumentTyes: any[]) {
    this.icApprovalTree = [];
    instrumentTyes.map((instrument) => {
      let icApprovalFstLevel: any;
      icApprovalFstLevel = { data: {}, children: [], selectable: true };
      icApprovalFstLevel.data = instrument;
      icApprovalFstLevel.data.level = 1;
      icApprovalFstLevel.children = [];
      if (!isNil(instrument.subInstrumentType) && instrument.subInstrumentType.length > 0) {
        instrument.subInstrumentType.map((scdIcApproval) => {
          let icApprovalSdLevel: any;
          icApprovalSdLevel = { data: {}, children: [], selectable: false };
          icApprovalSdLevel.data = scdIcApproval;
          icApprovalSdLevel.data.level = 2;
          icApprovalFstLevel.children.push(icApprovalSdLevel);
        });
      }
      this.icApprovalTree.push(icApprovalFstLevel);
      console.log('*******  icApprovalTree  ************', this.icApprovalTree);
    });
  }

  injectMetricsComponent = () => {
    this.moduleLoadService.loadModule(FinancialMetricSummaryComponent).then(() => {
      const factory = this.moduleLoadService.cfr.resolveComponentFactory(FinancialMetricSummaryComponent);
      const metricComponent = factory.create(this.metricsContainer.parentInjector);
      metricComponent.instance.showCategories = true;
      metricComponent.instance.showMoreDetails = false;
      metricComponent.instance.layout = '12';
      let companyId = isNil(this.data.readOnly)
        ? this.data.deal.company.id
        : this.data.dealOverview.companyProfile.company.id;
      metricComponent.instance.company = { id: companyId };
      this.metricsContainer.insert(metricComponent.hostView);
    });
  };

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

  getImage(imgId: number) {
    this.uploadService.downloadFile(imgId).subscribe((res) => {});
  }

  convertTags() {
    if (this.dealOverview.companyProfile.tags.length !== 0) {
      this.dealOverview.companyProfile.tagsDisplayName = '';
      this.dealOverview.companyProfile.tags.map((tag) => {
        let tagValue = `${tag.name}.` + `\n`;
        this.dealOverview.companyProfile.tagsDisplayName += tagValue;
      });
    } else {
      this.dealOverview.companyProfile.sectorsDisplayName = '-';
    }
  }

  convertSectorsAndCountries() {
    this.countryName =
      this.dealOverview.companyProfile.fullAddress?.country != null &&
      this.dealOverview.companyProfile.fullAddress?.country != null
        ? this.dealOverview.companyProfile.fullAddress.country.name
        : '-';
    if (this.dealOverview.companyProfile.sectors.length !== 0) {
      this.dealOverview.companyProfile.sectorsDisplayName = '';
      this.dealOverview.companyProfile.sectors.map((sector) => {
        let sectorName = `${sector.sectorDto.name}.` + `\n`;
        this.dealOverview.companyProfile.sectorsDisplayName += sectorName;
      });
    } else {
      this.dealOverview.companyProfile.sectorsDisplayName = '-';
    }
    if (this.dealOverview.companyProfile.countriesOfOperations.length !== 0) {
      this.dealOverview.companyProfile.countriesDisplayName = '';
      this.dealOverview.companyProfile.countriesOfOperations.map((country) => {
        let countryName = `${country.locationDto.name}.` + `\n`;
        this.dealOverview.companyProfile.countriesDisplayName += countryName;
      });
    } else {
      this.dealOverview.companyProfile.countriesDisplayName = '-';
    }
    if (this.dealOverview.companyProfile.sector.length !== 0) {
      this.dealOverview.companyProfile.sectorDisplayName = '';
      this.dealOverview.companyProfile.sector.map((sector) => {
        let sectorName = `${sector.name}.` + `\n`;
        this.dealOverview.companyProfile.sectorDisplayName += sectorName;
      });
    } else {
      this.dealOverview.companyProfile.sectorDisplayName = '-';
    }
    if (this.dealOverview.companyProfile.groupIndustry.length !== 0) {
      this.dealOverview.companyProfile.groupIndustryDisplayName = '';
      this.dealOverview.companyProfile.groupIndustry.map((sector) => {
        let sectorName = `${sector.name}.` + `\n`;
        this.dealOverview.companyProfile.groupIndustryDisplayName += sectorName;
      });
    } else {
      this.dealOverview.companyProfile.groupIndustryDisplayName = '-';
    }
    this.dealOverview.companyProfile.countriesOfOperations.forEach((el) => (el.name = el.locationDto.name));
  }

  convertMainContacts() {
    this.dealOverview.companyProfile.displayMainContacts = '';
    this.dealOverview.companyProfile.contacts.map((contact) => {
      this.dealOverview.companyProfile.displayMainContacts += `${contact.name}\n`;
    });
  }

  assignDealOverview(dealOverview: any) {
    this.dealOverview = Object.assign(new DealCompanyOverview(), dealOverview);
    /*if (this.data.readOnly == true)
            this.dealOverview = Object.assign(new DealCompanyOverview(), this.data.dealOverview);*/
    this.isPortfolioCompany = !isNil(this.dealOverview.companyProfile.company.status)
      ? this.dealOverview.companyProfile.company.status == 'IN_PORTFOLIO'
      : false;
    this.revenueTitle =
      this.dealOverview.companyProfile.financialESGSector == null ||
      this.dealOverview.companyProfile.financialESGSector.value == 'Classic'
        ? 'Revenues'
        : this.dealOverview.companyProfile.financialESGSector.value == 'Banking'
        ? 'Net Banking Income'
        : 'Net Earned Premiums';
    this.ebitdaTitle =
      this.dealOverview.companyProfile.financialESGSector == null ||
      this.dealOverview.companyProfile.financialESGSector.value == 'Classic'
        ? 'EBITDA'
        : this.dealOverview.companyProfile.financialESGSector.value == 'Banking'
        ? 'Profit After Tax'
        : 'EBITDA';
    if (this.dealOverview.mainInformations?.dealOwners != null) {
      this.dealOverview.mainInformations.dealOwners.forEach((owner) => {
        owner.fullName = `${owner.firstName} ${owner.lastName}`;
      });
    }
    if (this.dealOverview.companyProfile.companyLogo != null)
      this.getImageFromService(this.dealOverview.companyProfile.companyLogo.id);

    if (!isNil(this.dealOverview.companySize.asOfDate) && isNumeric(this.dealOverview.companySize.asOfDate))
      this.dealOverview.companySize.asOfDate = new Date(this.dealOverview.companySize.asOfDate);
    this.getCompanyClosingDate();
  }

  setOverviewFieldsConfiguration(currentStatusFieldsConfig: any, mainTermsParameters: any[]) {
    this.currentStatusFieldsConfig = currentStatusFieldsConfig;
    this.overviewFieldsState = new OverviewFieldsState();
    //this.addMainTermToOverviewFieldsState();
    this.setMainTerms(mainTermsParameters);
    this.currentStatusFieldsConfig.map((field) => {
      let overviewConfig =
        this.overviewFieldsConfig[this.fieldPropertyToKeyMap.get(this.fieldLabelToPropertyMap.get(field.label))];
      if (this.overviewFieldsConfiguration.has(field.label)) {
        if (!isNil(this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)])) {
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].mandatory = field.mandatory;
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].displayed = field.displayed;
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].labelKey =
            overviewConfig?.labelKey;
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].visibilityKey =
            overviewConfig?.visibilityKey;
        }
      }
    });
    this.getCompanyKeyDateparameters();
    this.getIcApprovalInstrumentTypes();
    this.setMainTermsItems();
  }

  setInvestmentTypeProperties() {
    if (this.dealOverview.investmentType.investmentType == INVESTMENTTYPE.COINV) {
      this.setCoInvestmentProperties();
    } else {
      const header =
        this.dealOverview.investmentType.investmentType == INVESTMENTTYPE.INITIALINV
          ? 'Initial Investment'
          : 'Cross Investment';
      this.setInvestmentProperties(header);
    }
  }

  async getDealDetails() {
    forkJoin([
      this.getOverviewFieldsConfigurationByDealCurrentStatus(this.dealOverview?.dealStatusDto?.id),
      this.dealCompanyOverviewService.getMainTermsParams(),
    ])
      .toPromise()
      .then(([currentStatusFieldsConfig, mainTermsParameters]) => {
        this.assignDealOverview(this.dealOverview);
        this.setOverviewFieldsConfiguration(currentStatusFieldsConfig, mainTermsParameters);
        this.setInvestmentTypeProperties();
        this.convertSectorsAndCountries();
        this.convertTags();
        this.convertMainContacts();
        this.calculateIcApprovalTotal();
        this.setDynamicKeyFigures();
        this.getValuation();
        this.getCustomKeyFiguresForm(currentStatusFieldsConfig);
        this.getCustomValuationAtEntryForm(currentStatusFieldsConfig);
        this.getCustomDealInfoForm(currentStatusFieldsConfig);
        this.getCustomDealOverviewsForm();
        this.getCustomKeyFigures(this.data.deal.id);
        this.getCustomValuationAtEntry(this.data.deal.id);
        this.getCustomDealInfo(this.data.deal.id);
        this.fullAddress = this.getFullAddress();
        // console.log("overview field state in dashboard",this.overviewFieldsState)
      });
  }
  getOverviewFieldsConfigurationByDealCurrentStatus(dealStatusId: any): Observable<any> {
    return this.dealCompanyOverviewService.getOverviewFieldsByDealCurrentStatus(dealStatusId);
  }

  setDynamicKeyFigures() {
    this.dynamicKeyFigures = [];
    let listIndicators = [];
    this.dealOverview.companySize.keyFigures.map((elt) => {
      listIndicators.push({ label: elt.keyFiguresParameter.value, value: elt.value });
    });
    this.dealOverview.companySize.companyCustomIndicators.map((elt) => {
      listIndicators.push({ label: elt.label, value: elt.value });
    });
    let size = 0;
    let subList = [];
    listIndicators.map((elt) => {
      if (size < 5) {
        subList.push(elt);
        size++;
      } else {
        size = 1;
        this.dynamicKeyFigures.push([...subList]);
        subList = [];
        subList.push(elt);
      }
    });
    if (size < 6) this.dynamicKeyFigures.push([...subList]);
  }

  createConfigurableFieldsMap() {
    this.parameters.icApprovalInstrumentTypes.map((instrumentType) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == instrumentType.value);
      let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
      this.configurableFieldsMap.set(instrumentType.value, obj);
      this.configurableIcApprovalsFieldsMap.set(instrumentType.value, obj);
    });
  }

  getIcApprovalModelValue(instrumentType: Parameter, coIcApproval: boolean, lfcy: number) {
    var value: number;
    this.dealOverview.overviewIcApproval.icApprovals
      .filter(
        (icApproval) =>
          icApproval.icApprovalInstrumentType != null &&
          icApproval.icApprovalInstrumentType.id == instrumentType.id &&
          icApproval.coIcApproval == coIcApproval,
      )
      .map((targetApproval) => {
        value = lfcy == 0 ? targetApproval.lcyValue : targetApproval.fcyValue;
      });
    return value;
  }

  getSubIcApprovalModelValue(
    subInstrumentType: Parameter,
    instrumentType: Parameter,
    coIcApproval: boolean,
    lfcy: number,
  ) {
    var value: number;
    var icApproval = this.dealOverview.overviewIcApproval.icApprovals.filter(
      (icApproval) =>
        icApproval.icApprovalInstrumentType != null &&
        icApproval.icApprovalInstrumentType.id == instrumentType.id &&
        icApproval.coIcApproval == coIcApproval,
    )[0];
    if (icApproval != undefined)
      icApproval.subIcApprovals
        .filter(
          (icApproval) =>
            icApproval.subInstrumentType != null && icApproval.subInstrumentType.id == subInstrumentType.id,
        )
        .map((targetApproval) => {
          value = lfcy == 0 ? targetApproval.lcyValue : targetApproval.fcyValue;
        });
    return value;
  }

  /** overview  ***/
  editMultiples() {
    console.log(this.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS']);
    let data = {
      ...this.extractCommonData(),
      customValuationAtEntryConfig: this.customValuationAtEntryConfigMap,

      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'],
      ),
    };
    this.windowService
      .openWindowDeprecated(
        EditMultiplesComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.dealOverview.multiples = res;
          for (let customFieldValue of res?.customValuationAtEntry?.customFieldValues ?? []) {
            this.customValuationAtEntryValuesMap.set(customFieldValue.customField.id, customFieldValue);
          }
        });
      });
  }

  editCashInOut() {
    let data = {
      dealId: this.dealOverview.id,
      ...this.extractCommonData(),
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_CASH_IN_OUT']['ALL_FIELDS'],
      ),
    };
    this.windowService
      .openWindowDeprecated(
        EditCashInCashOutComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.dealOverview.cashInOut = res;
        });
      });
  }

  editCompanySize() {
    let data = {
      ...this.extractCommonData(),
      revenueTitle: this.revenueTitle,
      ebitdaTitle: this.ebitdaTitle,
      customKeyFiguresConfig: this.customKeyFiguresConfigMap,
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_KEY_FIGURES']['ALL_FIELDS'],
      ),
    };

    this.windowService
      .openWindowDeprecated(
        EditCompanySizeComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.dealOverview.companySize = res;
          for (let customFieldValue of res.customKeyFigures.customFieldValues) {
            this.customKeyFiguresValuesMap.set(customFieldValue.customField.id, customFieldValue);
          }
        });
      });
  }

  editCompanyProfile() {
    this.dealOverview.companyProfile.fullAddress == null
      ? (this.dealOverview.companyProfile.fullAddress = new Address())
      : noop();
    this.dealOverview.companyProfile.countriesOfOperations.forEach((el) => (el.name = el.locationDto.name));
    let data = {
      ...this.extractCommonData(),
      image: this.imageToShow,
      mainInformationsKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_MAIN_INFORMATION']['ALL_FIELDS'],
      ),
      regionKeys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_REGION']['ALL_FIELDS'],
      ),
      otherInformations: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_OTHER_INFORMATION']['ALL_FIELDS'],
      ),
      activity: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_ACTIVITY']['ALL_FIELDS'],
      ),
      dates: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_DATES']['ALL_FIELDS'],
      ),
    };
    this.windowService
      .openWindowDeprecated(
        EditCompanyProfileComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.updateOverviewFieldsValues(res);
        });
      });
  }

  editOverviewMainTerms(isSummaryLegalTerms: boolean) {
    let data = {
      ...this.extractCommonData(),
      isSummaryLegalTerms,
      keys: {
        ...this.overviewFieldsUtilService.getKeysConfiguration(
          this.fieldSetsWithRelatedFields['MAIN_TERMS']['ALL_FIELDS'],
        ),
      },
    };
    this.windowService
      .openWindowDeprecated(
        EditMainTermsComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.dealOverview.overviewMainTerms = res;
          this.setMainTermsItems();
        });
      });
  }

  extractCommonData(): any {
    return {
      hasUpdateAccess: this.hasUpdateAccess,
      dealId: this.dealOverview.id,
      companyId: this.dealOverview.companyProfile.company.id,
      dealInfo: this.dealOverview.dealInfo,
      companySize: this.dealOverview.companySize,
      overviewMainTerms: this.dealOverview.overviewMainTerms,
      multiples: this.dealOverview.multiples,
      cashInOut: this.dealOverview.cashInOut,
      companyProfile: this.dealOverview.companyProfile,
      mainInformations: this.dealOverview.mainInformations,
      overviewFieldsState: this.overviewFieldsState,
      configurableKeyDatesFieldsMap: this.configurableKeyDatesFieldsMap,
    };
  }

  editDealInfo() {
    let data = {
      ...this.extractCommonData(),
      customDealInfoConfig: this.customDealInfoConfigMap,
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_OTHER_INFORMATION']['ALL_FIELDS'],
      ),
    };
    this.windowService
      .openWindowDeprecated(
        EditDealInformationsComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Deal info saved',
            'Success',
          );
          this.updateOverviewFieldsValues(res);
        });
      });
  }

  editIcApproval(isCoIcApproval: boolean) {
    let data = this.getIcApprovalSectionData(isCoIcApproval);
    data.exchangeRate = this.dealOverview.mainInformations.exchangeRate;

    this.windowService
      .openWindowDeprecated(
        EditIcApprovalComponent,
        data,
        this.windowConfigService.createConfig(ADD_ACTIVITY_CONFIG, this.componentName.EDIT),
      )
      .then((sectionWindow) => {
        sectionWindow.onDataChange.subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Saved',
            'Success',
          );
          this.dealOverview.overviewIcApproval = res;
          this.calculateIcApprovalTotal();
        });
      });
  }

  getIcApprovalSectionData(isCoIcApproval: boolean): IcApprovalSectionData {
    let icApprovalSectionData = new IcApprovalSectionData();
    icApprovalSectionData.dealId = this.dealOverview.id;
    icApprovalSectionData.companyId = this.dealOverview.companyProfile.company.id;
    icApprovalSectionData.overviewIcApproval = this.dealOverview.overviewIcApproval;
    icApprovalSectionData.overviewFieldsState = this.overviewFieldsState;
    icApprovalSectionData.icApprovalInstrumentTypes = this.parameters.icApprovalInstrumentTypes;
    icApprovalSectionData.configurableFieldsMap = this.configurableFieldsMap;
    icApprovalSectionData.icApprovalTree = this.icApprovalTree;
    icApprovalSectionData.isCoIcApproval = isCoIcApproval;
    return icApprovalSectionData;
  }

  /*** end */
  isCoInvestedDeal() {
    return !isNil(this.dealOverview.investmentType)
      ? this.dealOverview.investmentType.investmentType == 'COINV' && !this.isCoInvForkStatus
      : false;
  }

  setCoInvestmentProperties = () => {
    isNil(this.dealOverview.mainInformations.secondInvestmentEntity)
      ? (this.dealOverview.mainInformations.secondInvestmentEntity = {})
      : noop();
    this.viewModel.investmentType = { displayName: 'Co Investment' };
    this.viewModel.icApprovalHeader = `(${this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity.name})`;
    if (!isNil(this.dealOverview.mainInformations.secondInvestmentEntity.investmentEntity))
      this.viewModel.icApprovalCoHeader = `( Co Investment : ${this.dealOverview.mainInformations.secondInvestmentEntity.investmentEntity.name})`;
  };

  setInvestmentProperties = (investment: string) => {
    this.viewModel.investmentType = { displayName: investment };
    this.viewModel.icApprovalHeader = `(${
      isNil(this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity)
        ? ''
        : this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity.name
    })`;
  };

  getAITotal(isCoInv: boolean, type: string): number {
    let total: number;
    total = isCoInv
      ? type == 'CoLcy'
        ? this.dealOverview.overviewIcApproval.coInvEqLcy + this.dealOverview.overviewIcApproval.coInvQuasiEqLcy
        : this.dealOverview.overviewIcApproval.coInvEqFcy + this.dealOverview.overviewIcApproval.coInvQuasiEqFcy
      : type == 'Lcy'
      ? this.dealOverview.overviewIcApproval.eqLcy + this.dealOverview.overviewIcApproval.quasiEqLcy
      : this.dealOverview.overviewIcApproval.eqFcy + this.dealOverview.overviewIcApproval.quasiEqFcy;
    return total;
  }

  calculateIcApprovalTotal() {
    this.icApprovalInstrumentTotals = new Totals();
    this.dealOverview.overviewIcApproval.icApprovals.map((icApproval) => {
      if (icApproval.coIcApproval) {
        if (!isNil(icApproval.icApprovalInstrumentType)) {
          icApproval.icApprovalInstrumentType.hasFcy
            ? (this.icApprovalInstrumentTotals.coFcyTotal += icApproval.fcyValue)
            : noop();
          this.icApprovalInstrumentTotals.coLcyTotal += icApproval.lcyValue;
        }
      } else {
        if (!isNil(icApproval.icApprovalInstrumentType)) {
          icApproval.icApprovalInstrumentType.hasFcy
            ? (this.icApprovalInstrumentTotals.fcyTotal += icApproval.fcyValue)
            : noop();
          this.icApprovalInstrumentTotals.lcyTotal += icApproval.lcyValue;
        }
      }
    });
  }

  setIcApprovalsColumn() {
    this.parameters.icApprovalInstrumentTypes.map((icApproval) => {
      if (!this.state.hasAtLeastOneInstrumentFcy && icApproval.hasFcy) {
        this.state.hasAtLeastOneInstrumentFcy = true;
        this.icApprovalColumns.push({ field: 'AmountInFcy', header: this.dealTranslate.AMOUNT_IN_FCY, width: '150px' });
      }
    });
  }

  addDeal() {
    let data: any = { companyId: this.data.deal.company.id };
    this.windowService
      .openWindowDeprecated(
        CompanyDealComponent,
        data,
        this.windowConfigService.createConfig(COMPANY_DEAL_DIALOG_CONFIG, this.componentName.ADD_COMPANY_DEAL),
      )
      .then((companyDealWindow) => {
        companyDealWindow.onDataChange.subscribe((res) => {
          res.office = this.dealOverview.mainInformations.office;
          res.country = this.dealOverview.country;
          this.dealOverview.deals.push(res);

          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Company deal saved',
            'Success',
          );
        });
      });
  }

  async editDeal(deal) {
    let title = deal.companyShortName;
    if (!isNil(deal.investmentEntities.firstInvestment)) {
      if (!isNil(deal.investmentEntities.firstInvestment.investmentEntity)) {
        title += `_${deal.investmentEntities.firstInvestment.investmentEntity.name}`;
      }
    }
    deal.operation = 'profile';
    deal.operationOrigin = 'pipeline';
    await this.dealCompanyOverviewService
      .checkDealVisibility(deal.id)
      .toPromise()
      .then((res) => {
        deal.visibility = res.visibility;
      });
    if (deal.visibility == DealVisibility.NONE) {
      this.confirmationDialogService.displayAlertModal('Sorry, you do not have permission to view details');
      return;
    }
    this.windowService
      .openWindowDeprecated(
        DealDetailsComponent,
        deal,
        this.windowConfigService.createConfig(INVESTOR_DETAILS_CONFIG, title),
      )
      .then((dealWindow) => {
        dealWindow.onClose.subscribe((res) => {});
      });
  }

  saveCustomFields() {
    this.submitted = true;
    if (!this.validCustomFields) return;

    if (!this.dealOverview.submittedForm) {
      this.dealOverview.submittedForm = new SubmittedForm();
    }
    this.overviewService.saveoverviewCustomFields(this.dealOverview.id, this.dealOverview.submittedForm).subscribe(
      (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.DEAL,
        );
      },
      (error) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.DEAL,
        );
      },
    );
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  setKeyFigures() {
    this.dealCompanyOverviewService.getKeyFiguresParams().subscribe((res) => {
      this.keyFiguresParameters = [...res];
      let ids = [];
      let keyIds = [];
      let keyFiguresList: KeyFigures[] = [];
      this.dealOverview.companySize.keyFigures.map((key) => {
        if (key.keyFiguresParameter == null) {
          this.dealOverview.companySize.keyFigures = this.dealOverview.companySize.keyFigures.filter(
            (key1) => key1.id != key.id,
          );
        } else keyIds.push(key.keyFiguresParameter.id);
      });
      if (!isNil(this.keyFiguresParameters) && this.keyFiguresParameters.length > 0) {
        this.keyFiguresParameters.map((param) => {
          if (keyIds.indexOf(param.id) < 0) {
            ids.push(param.id);
            let keyFigures = new KeyFigures();
            keyFigures.keyFiguresParameter = param;
            keyFiguresList.push(keyFigures);
            this.dealOverview.companySize.keyFigures.push(keyFigures);
          }
        });
      }
    });
  }

  getCustomDealOverviewsForm() {
    this.formbuilderService
      .getFormByScope(SubModuleScopeEnum.DEAL_OVERVIEW, this.dealOverview.id)
      .subscribe((res: CustomForm) => {
        if (res) {
          const customDealOverviewsFieldsetsList: CustomFieldSet[] = res.fieldSets;
          customDealOverviewsFieldsetsList.forEach((fieldset) => {
            fieldset.fields.forEach((dealOverview) => {
              const dealOverviewConfig = this.currentStatusFieldsConfig.find(
                (config) => config.overviewId === dealOverview.relatedOverviewField.id,
              );
              this.customDealOverviewsConfigMap.set(dealOverview.id, dealOverviewConfig);
            });
          });
          this.dealOverviewFormLoaded = true;
        }
      });
  }

  getCustomKeyFigures(dealId: number) {
    this.dealCompanyOverviewService.getCustomKeyFigures(dealId).subscribe((res) => {
      if (res) {
        this.dealOverview.companySize.customKeyFigures = res;
        for (let fieldValue of this.dealOverview.companySize.customKeyFigures.customFieldValues) {
          this.customKeyFiguresValuesMap.set(fieldValue.customField.id, fieldValue);
        }
      } else {
        this.dealOverview.companySize.customKeyFigures = new SubmittedForm();
      }
    });
  }

  getCustomKeyFiguresForm(currentStatusFieldsConfig: FieldConfigurationShortcut[]) {
    this.formbuilderService
      .getFormByScope(SubModuleScopeEnum.KEY_FIGURES, this.dealOverview.id)
      .subscribe((res: CustomForm) => {
        if (res) {
          this.customKeyFiguresList = res.fieldSets[0].fields;
          this.customKeyFiguresList.forEach((keyFigure) => {
            const keyFigureConfig = currentStatusFieldsConfig.find(
              (config) => config.overviewId === keyFigure.relatedOverviewField.id,
            );
            this.customKeyFiguresConfigMap.set(keyFigure.id, keyFigureConfig);
          });
        }
      });
  }

  getCustomValuationAtEntry(dealId: number) {
    this.dealCompanyOverviewService.getCustomValuationAtEntry(dealId).subscribe((res) => {
      if (res) {
        this.dealOverview.multiples.customValuationAtEntry = res;
        for (let fieldValue of this.dealOverview.multiples.customValuationAtEntry.customFieldValues) {
          this.customValuationAtEntryValuesMap.set(fieldValue.customField.id, fieldValue);
        }
      } else {
        this.dealOverview.multiples.customValuationAtEntry = new SubmittedForm();
      }
    });
  }

  getCustomValuationAtEntryForm(currentStatusFieldsConfig: FieldConfigurationShortcut[]) {
    this.formbuilderService
      .getFormByScope(SubModuleScopeEnum.VALUATION_AT_ENTRY, this.dealOverview.id)
      .subscribe((res: CustomForm) => {
        if (res) {
          this.customValuationAtEntryList = res.fieldSets[0].fields;
          this.customValuationAtEntryList.forEach((valuation) => {
            const valuationConfig = currentStatusFieldsConfig.find(
              (config) => config.overviewId === valuation.relatedOverviewField.id,
            );
            this.customValuationAtEntryConfigMap.set(valuation.id, valuationConfig);
          });
        }
      });
  }

  getCustomDealInfo(dealId: number) {
    this.dealCompanyOverviewService.getCustomDealInfo(dealId).subscribe((res) => {
      if (res) {
        this.dealOverview.dealInfo.customDealInfo = res;
        for (let fieldValue of this.dealOverview.dealInfo.customDealInfo.customFieldValues) {
          this.customDealInfoValuesMap.set(fieldValue.customField.id, fieldValue);
        }
      } else {
        this.dealOverview.dealInfo.customDealInfo = new SubmittedForm();
      }
    });
  }

  getCustomDealInfoForm(currentStatusFieldsConfig: FieldConfigurationShortcut[]) {
    this.formbuilderService
      .getFormByScope(SubModuleScopeEnum.OTHER_DEAL_INFO, this.dealOverview.id)
      .subscribe((fullForm: CustomForm) => {
        if (fullForm) {
          fullForm.fieldSets.forEach((otherInfoFieldset) => {
            otherInfoFieldset.fields.forEach((otherInfoField) => {
              const otherInfoConfig = currentStatusFieldsConfig.find(
                (config) => config.overviewId === otherInfoField.relatedOverviewField.id,
              );
              this.customDealInfoConfigMap.set(otherInfoField.id, otherInfoConfig);
            });
          });
          const statusConfiguration = Array.from(this.customDealInfoConfigMap.values());
          this.formbuilderService
            .filterCustomFormByVisibleOverviews(
              statusConfiguration,
              SubModuleScopeEnum.OTHER_DEAL_INFO,
              this.dealOverview.id,
            )
            .subscribe((filteredForm: CustomForm) => (this.customDealInfoForm = filteredForm));
        }
      });
  }

  setMainTerms(mainTermsParameters) {
    this.mainTermsParameters = mainTermsParameters;
    let ids = [];
    let mainIds = [];
    this.dealOverview.overviewMainTerms.mainTerms.map((key) => {
      mainIds.push(key.mainTermParameter.id);
    });
    if (!isNil(this.mainTermsParameters) && this.mainTermsParameters.length > 0) {
      this.mainTermsParameters.map((param) => {
        if (mainIds.indexOf(param.id) < 0) {
          ids.push(param.id);
          let mainTerm = new MainTerms();
          mainTerm.mainTermParameter = param;
          this.dealOverview.overviewMainTerms.mainTerms.push(mainTerm);
        }
      });
    }
    //add main terms to the oveviewCofigFields
    this.addMainTermToOverviewFieldsConfiguration();
    this.addMainTermToOverviewFieldsState();
  }

  addMainTermToOverviewFieldsConfiguration() {
    this.mainTermsParameters.map((param) => {
      let obj = { mandatory: false, displayed: false };
      var re = new RegExp(' ', 'g');
      this.overviewFieldsConfiguration.set(param.value, param.value.replace(re, ''));
    });
  }

  addMainTermToOverviewFieldsState() {
    this.mainTermsParameters.map((param) => {
      let obj = { mandatory: false, displayed: false };
      var re = new RegExp(' ', 'g');
      this.overviewFieldsState[param.value.replace(re, '')] = obj;
    });
  }

  getFullAddress(): string {
    let address = '';
    const fullAddress = this.dealOverview?.companyProfile?.fullAddress;
    if (
      fullAddress == null ||
      (!fullAddress.address &&
        !fullAddress.city &&
        !fullAddress.state &&
        !fullAddress.zip &&
        fullAddress.country === null)
    ) {
      return '-';
    }
    if (fullAddress.address) {
      address += `${fullAddress.address} , `;
    }
    if (fullAddress.city) {
      address += `${fullAddress.city} , `;
    }
    if (fullAddress.state) {
      address += `${fullAddress.state} , `;
    }
    if (fullAddress.zip !== null) {
      address += `${fullAddress.zip} , `;
    }
    if (fullAddress.country !== null && fullAddress.country.name !== '') {
      address += fullAddress.country.name;
    }
    address = address.replace(/ , $/, '');

    return address;
  }

  getDealId() {
    return this.dealOverview != null ? this.dealOverview.id : null;
  }

  showKeyFigures() {
    let customKeyFiguresVisibility = false;
    for (let customKey of this.customKeyFiguresList) {
      customKeyFiguresVisibility =
        customKeyFiguresVisibility || this.customKeyFiguresConfigMap.get(customKey.id)?.displayed;
    }
    return (
      (this.overviewFieldsState['asOfYear']?.displayed && this.featureToggleService.isVisible('FIELDS.AS_OF_YEAR')) ||
      (this.overviewFieldsState['asOfDate']?.displayed && this.featureToggleService.isVisible('FIELDS.AS_OF_DATE')) ||
      this.overviewFieldsState['financialsCurrency']?.displayed ||
      (this.overviewFieldsState['revenue']?.displayed && this.featureToggleService.isVisible('FIELDS.REVENUE')) ||
      this.overviewFieldsState['ebitda']?.displayed ||
      this.overviewFieldsState['netIncome']?.displayed ||
      this.overviewFieldsState['netEquity']?.displayed ||
      (this.overviewFieldsState['netDebt']?.displayed && this.featureToggleService.isVisible('FIELDS.NET_DEBT')) ||
      this.overviewFieldsState['totalAssets']?.displayed ||
      (this.overviewFieldsState['salaries']?.displayed && this.featureToggleService.isVisible('FIELDS.SALARIES')) ||
      (this.overviewFieldsState['numberOfEmployees']?.displayed &&
        this.featureToggleService.isVisible('FIELDS.NB_OF_EMPLOYEES')) ||
      (this.overviewFieldsState['turnover']?.displayed && this.featureToggleService.isVisible('FIELDS.TURNOVER')) ||
      this.dynamicKeyFigures[0]?.length > 0 ||
      customKeyFiguresVisibility
    );
  }

  showCashInCashOut() {
    let keys = this.fieldSetsWithRelatedFields['DEAL_CASH_IN_OUT']['ALL_FIELDS'];
    return (
      (this.overviewFieldsState['cashIn']?.displayed && keys.cashInAmount) ||
      (this.overviewFieldsState['cashOut']?.displayed && keys.cashOutAmount) ||
      (this.overviewFieldsState['anticipatedOwnership']?.displayed && keys.anticipatedOwnership)
    );
  }

  showValuationAtEntry() {
    let customValuationAtEntryVisibility = false;
    for (let customValuation of this.customValuationAtEntryList) {
      customValuationAtEntryVisibility =
        customValuationAtEntryVisibility || this.customValuationAtEntryConfigMap.get(customValuation.id)?.displayed;
    }
    let keys = this.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'];
    return (
      (this.overviewFieldsState['sales']?.displayed &&
        this.featureToggleService.isVisible('DEAL.SALES') &&
        keys.sales) ||
      (this.overviewFieldsState['priceEarning']?.displayed && keys.priceEarning) ||
      (this.overviewFieldsState['priceToBook']?.displayed && keys.priceToBook) ||
      (this.overviewFieldsState['premoneyEval']?.displayed &&
        this.featureToggleService.isVisible('DEAL.PRE_MONEY') &&
        keys.premoneyEval) ||
      (this.overviewFieldsState['postmoneyEval']?.displayed &&
        this.featureToggleService.isVisible('DEAL.POST_MONEY') &&
        keys.postmoneyEval) ||
      (this.overviewFieldsState['comments']?.displayed && keys.comments) ||
      (this.dealOverview.multiples.valuationAtEntry != null &&
        this.dealOverview.multiples.valuationAtEntry.length > 0) ||
      customValuationAtEntryVisibility
    );
  }

  showIcApproval() {
    let show = false;
    for (let i = 0; i < this.icApprovalTree.length; i++) {
      let rowNode = this.icApprovalTree[i];
      show =
        show ||
        this.configurableFieldsMap.get(rowNode.data.value)?.displayed ||
        this.configurableFieldsMap.get(rowNode.parent?.data.value)?.displayed;
    }
    return this.overviewFieldsState['icApproval'].displayed || show;
  }

  onTabExpand() {
    this.isGptLoading = true;
    this.analyseDealUsingAi(this.data.deal.id);
  }

  analyseDealUsingAi(dealId: number): void {
    this.dealCompanyOverviewService.getDealAiInsight(dealId).subscribe(
      async (res: AiInsightDTO) => {
        const fixedCharsesult = this.fixParagraphWrongChars(res.analysisContent);
        const highlightedResult = this.highlightKeywords(fixedCharsesult);
        const rawHtml = await marked(highlightedResult);
        this.dealAiAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isGptLoading = false;
      },
      (error: any) => {
        console.error('Error fetching deal analysis', error);
        this.isGptLoading = false;
      },
    );
  }

  highlightKeywords(text: string): string {
    const increaseRegex = /\b(increase|increasing|increased)\b/gi;
    const decreaseRegex = /\b(decrease|decreasing|decreased)\b/gi;

    return text
      .replace(increaseRegex, '<span style="color:#046104;">$&</span>')
      .replace(decreaseRegex, '<span style="color:#a50303;">$&</span>');
  }

  fixParagraphWrongChars(input: string): string {
    const replacements: { [key: string]: string } = {
      'Ã¨': 'è',
      'Ã©': 'é',
      'Ã ': 'à',
      'Ã§': 'ç',
      Ãª: 'ê',
      'Ã»': 'û',
      'Ã´': 'ô',
      'Ã®': 'î',
      'Ã¢': 'â',
      'Ã«': 'ë',
      'Ã¯': 'ï',
      'Ã¼': 'ü',
      'Ã¶': 'ö',
      'Ã¹': 'ù',
      'â€™': '’',
      'â€œ': '“',
      'â€': '”',
      'â€“': '–',
      'â€”': '—',
      'â€¢': '•',
      'â€¦': '…',
      Â: '',
      'Ã‰': 'É',
    };

    let fixedParagraph = input;

    for (const [wrongChar, correctChar] of Object.entries(replacements)) {
      const regex = new RegExp(wrongChar, 'g');
      fixedParagraph = fixedParagraph.replace(regex, correctChar);
    }

    return fixedParagraph;
  }

  private updateOverviewFieldsValues(res) {
    console.log(res);
    this.dealOverview.multiples = res.multiples;
    for (let customFieldValue of res.multiples?.customValuationAtEntry?.customFieldValues ?? []) {
      this.customValuationAtEntryValuesMap.set(customFieldValue.customField.id, customFieldValue);
    }

    this.dealOverview.overviewMainTerms = res.overviewMainTerms;
    this.setMainTermsItems();

    this.dealOverview.companySize = res.companySize;
    for (let customFieldValue of res.companySize.customKeyFigures.customFieldValues) {
      this.customKeyFiguresValuesMap.set(customFieldValue.customField.id, customFieldValue);
    }

    this.dealOverview.dealInfo = res.dealInfo;
    for (let customFieldValue of res.dealInfo.customDealInfo.customFieldValues) {
      this.customDealInfoValuesMap.set(customFieldValue.customField.id, customFieldValue);
    }
    this.dealOverview.cashInOut = res.cashInOut;

    this.dealOverview.mainInformations = res.mainInformations;

    this.dealOverview.companyProfile = res.companyProfile;
    this.convertSectorsAndCountries();
    this.convertMainContacts();
    this.convertTags();
    this.updateCompanyKeyDatesItems(res.companyProfile.companyKeys);
    this.fullAddress = this.getFullAddress();
    if (this.dealOverview.companyProfile.companyLogo != null)
      this.getImageFromService(this.dealOverview.companyProfile.companyLogo.id);
  }
}

export class Totals {
  lcyTotal: number;
  fcyTotal: number;
  coLcyTotal: number;
  coFcyTotal: number;

  constructor() {
    this.lcyTotal = 0;
    this.fcyTotal = 0;
    this.coLcyTotal = 0;
    this.coFcyTotal = 0;
  }
}
