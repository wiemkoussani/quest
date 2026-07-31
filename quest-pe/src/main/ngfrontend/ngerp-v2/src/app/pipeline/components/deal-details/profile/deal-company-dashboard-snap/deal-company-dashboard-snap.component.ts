import { Component, ElementRef, EventEmitter, Inject, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { OverviewParameters } from '../../../../models/overview-parameters';
import { DealCompanyOverview } from '../../../../models/deal-company-overview';
import { isNil } from 'lodash';
import { forkJoin, noop, Observable } from 'rxjs';
import {
  AboutDealViewModel,
  CustomField,
  CustomFieldValue,
  CustomForm,
  FieldConfigurationShortcut,
  MainTerms,
  NotificationStatusEnum,
  OverviewFieldsConfigurationsMap,
  Parameter,
  SubmittedForm,
  SubModuleScopeEnum,
} from 'models-lib';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { MessageService, TreeNode } from 'primeng/api';
import { UploadService } from '../../../../../utils/services/upload.service';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { COMPANY_DEAL_CONFIG } from 'src/app/pipeline/pipeline.config';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { TranslateService } from '@ngx-translate/core';
import { DealOverviewState } from 'src/app/pipeline/models/deal-overview-state';
import { OverviewFieldsUtilService, AuditComponent } from 'utils-lib';
import { DealService } from 'src/app/deal/services/deal.service';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { OverlayPanel } from 'primeng/overlaypanel';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FormBuilderService } from '../../../../../custom-form/services/form-builder.service';
import { CONFIG } from '../../../../../../environments/overviewFieldsConfig';
import { isNumeric } from 'jquery';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CompanyService } from '../../../../../company/services/company.service';
import { CompanyDetailsComponent } from '../../../../../company/components/company-details/company-details/company-details.component';
import { MetricInstanceService } from '../../../../../deliverables/services/metric-instance.service';
import * as Highcharts from 'highcharts';

@Component({
  selector: 'app-deal-company-dashboard-snap',
  templateUrl: './deal-company-dashboard-snap.component.html',
  styleUrls: ['./deal-company-dashboard-snap.component.css'],
})
export class DealCompanyDashboardSnapComponent extends AuditComponent implements OnInit {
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
  state: DealOverviewState = new DealOverviewState();
  isCoInvForkStatus: boolean = false;
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  icApprovalColumns: { field: string; header: string; width: string }[];
  icApprovalTree: TreeNode[] = [];
  overviewFieldsConfiguration: Map<string, string>;
  currentStatusFieldsConfig: FieldConfigurationShortcut[];
  configurableFieldsMap = new Map<String, any>();
  configurableIcApprovalsFieldsMap = new Map<String, any>();
  configurableKeyDatesFieldsMap = new Map<String, any>();
  mainTermsParameters: Parameter[] = [];
  dynamicKeyFigures: any[][] = [];
  componentName: any;
  dealTranslate: any;
  regex = new RegExp(' ', 'g');
  mainTermsItems: any[] = [];
  mainTerm: String;
  countryName: string = '-';
  validCustomFields: boolean = true;

  //CustomField Lists for key figures, valuation at entry & other deal info
  customKeyFiguresList: CustomField[] = [];
  customValuationAtEntryList: CustomField[] = [];
  customDealInfoForm: CustomForm = new CustomForm();

  //Map<key: id of customField, value: CustomFieldValue dto> for key figures, valuation at entry & other deal info
  customKeyFiguresValuesMap = new Map<number, CustomFieldValue>();

  //Map<key: id of customField, value: config of related overviewField> for key figures, valuation at entry & other deal info
  customKeyFiguresConfigMap = new Map<number, FieldConfigurationShortcut>();
  customValuationAtEntryConfigMap = new Map<number, FieldConfigurationShortcut>();
  submitted: boolean = false;

  revisionId: number;
  fullAddress: string = '-';
  fieldSetsWithRelatedFields: any = {};
  companyProfileKeys: any = {};
  overviewFieldsKeysConfiguration: Map<string, string>;
  overviewFieldsConfig = CONFIG.FieldsConfig;
  fieldLabelToPropertyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  fieldPropertyToKeyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  metrics: any;
  fundOptions: { label: string; value: any }[] = [];

  staticKeyFigures = [];
  selectedOptionIndicator = 'chart';
  allKeyFiguresList: any[] = [];
  keyFiguresList: any[] = [];
  keyFiguresViews: number;
  keyFiguresPage: number = 0;
  keyFiguresNbElts: number = 8;
  itemSpeedDial: any;
  Highcharts: typeof Highcharts = Highcharts;
  chartConstructor: string = 'chart';
  IcApprovalsChartOptions = {
    lang: {
      drillUpText: '<< Back',
    },
    chart: {
      plotBackgroundColor: null,
      plotBorderWidth: null,
      plotShadow: false,
      type: 'pie',
      height: '220',
      width: '340',
    },
    title: {
      text: null,
    },
    tooltip: {
      pointFormat: ' <b>{point.percentage:.1f}%</b>',
    },
    plotOptions: {
      pie: {
        cursor: 'pointer',
        innerSize: '50%',
        dataLabels: {
          enabled: false,
        },
        showInLegend: true,
      },
    },
    legend: {
      itemWidth: 100,
      layout: 'horizontal',
      maxHeight: 56,
      align: 'center',
      verticalAlign: 'bottom',
      y: 20,
      navigation: {
        activeColor: '#3E576F',
        animation: true,
        arrowSize: 12,
        inactiveColor: '#CCC',
        style: {
          fontWeight: 'bold',
          color: '#333',
          fontSize: '12px',
        },
      },
      itemStyle: {
        color: '#000000',
        fontWeight: 'bold',
        textOverflow: 'ellipsis',
        maxWidth: '80px',
      },
    },
    series: [
      {
        type: 'pie',
        data: [],
      },
    ],
  };
  coIcApproval: any = { coIcApproval: false };
  @Output() spinnerLoading = new EventEmitter<any>();

  constructor(
    private globalMessageService: GlobalMessageService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private overviewService: OverviewService,
    private windowService: WindowService,
    private messageService: MessageService,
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
    private companyService: CompanyService,
    private metricInstanceService: MetricInstanceService,
  ) {
    super(sharedService);
    this.overviewFieldsConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    this.translateService.get('DEAL').subscribe((res) => {
      this.dealTranslate = res;
    });
    this.icApprovalColumns = [
      { field: '', header: '', width: '120px' },
      { field: 'AmountInLcy', header: this.dealTranslate.AMOUNT_IN_LCY, width: '150px' },
    ];
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  async ngOnInit() {
    try {
      this.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
      await this.getDealDetails();
      this.updateSelectedPieData();
      this.initIndicatorsButtons();
    } catch (error) {
      console.log('Error', error);
    } finally {
      this.spinnerLoading.emit(false);
    }
  }
  initIndicatorsButtons() {
    this.itemSpeedDial = [
      {
        tooltipOptions: {
          tooltipLabel: 'chart',
          tooltipPosition: 'top',
        },
        icon: 'pi pi-chart-line',
        command: () => {
          this.selectedOptionIndicator = 'chart';
        },
      },
      {
        tooltipOptions: {
          tooltipLabel: 'table',
          tooltipPosition: 'top',
        },
        icon: 'pi pi-table',
        command: () => {
          this.selectedOptionIndicator = 'table';
        },
      },
    ];
  }
  isEmptyCompanyDescription() {
    let result = false;
    if (
      this.dealOverview.companyProfile.companyDescription == '' ||
      this.dealOverview.companyProfile.companyDescription == (null || undefined)
    ) {
      result = true;
    }
    return result;
  }
  getKeyFiguresViews() {
    this.keyFiguresViews = Math.floor(this.allKeyFiguresList.length / this.keyFiguresNbElts);
    if (this.allKeyFiguresList.length % this.keyFiguresNbElts != 0) {
      this.keyFiguresViews += 1;
    }
  }
  viewKeyFiguresUp() {
    this.keyFiguresPage -= 1;
    this.updateKeyFiguresView();
  }

  viewKeyFiguresDown() {
    this.keyFiguresPage += 1;
    this.updateKeyFiguresView();
  }

  updateKeyFiguresView() {
    this.keyFiguresList = [];
    let index = this.keyFiguresPage * this.keyFiguresNbElts;
    for (let i = index; i < index + this.keyFiguresNbElts; i++) {
      if (this.allKeyFiguresList[i] != undefined) this.keyFiguresList.push(this.allKeyFiguresList[i]);
    }
  }
  getKeyFigures() {
    this.staticKeyFigures = [
      { label: 'asOfYear', value: null, key: 'COMPANY.AS_OF_YEAR' },
      { label: 'asOfDate', value: null, key: 'COMPANY.AS_OF_DATE' },
      { label: 'revenue', value: null, key: 'COMPANY.REVENUE' },
      { label: 'ebitda', value: null, key: 'Ebitda' },
      { label: 'netIncome', value: null, key: 'DEAL.NET_INCOME' },
      { label: 'netEquity', value: null, key: 'DEAL.NET_EQUITY' },
      { label: 'netDebt', value: null, key: 'DEAL.NET_DEBT' },
      { label: 'totalAssets', value: null, key: 'DEAL.TOTAL_ASSETS' },
      { label: 'salaries', value: null, key: 'DEAL.SALARIES' },
      { label: 'numberOfEmployees', value: null, key: 'DEAL.NB_EMPLOYEES' },
      { label: 'turnover', value: null, key: 'DEAL.TURNOVER' },
    ];
    this.staticKeyFigures.map((key) => {
      if (this.dealOverview.companySize[key.label] != 0 && this.dealOverview.companySize[key.label] != null) {
        key.value = this.dealOverview.companySize[key.label];
      }
    });
    for (const item of this.staticKeyFigures) {
      if (this.overviewFieldsState[item.label].displayed && item.value != null && item.value != '') {
        this.allKeyFiguresList.push({ label: item.label, value: item.value, key: item.key, fieldName: null, id: null });
      }
    }
    for (let dynamicKeyFiguresArray of this.dynamicKeyFigures) {
      if (dynamicKeyFiguresArray != null) {
        for (const item of dynamicKeyFiguresArray) {
          if (item != null) {
            this.allKeyFiguresList.push({
              label: item.label,
              value: item.value,
              key: item.key,
              fieldName: null,
              id: null,
            });
          }
        }
      }
    }

    this.mergeCustomkeyFigures();
  }
  mergeCustomkeyFigures() {
    for (const item of this.customKeyFiguresList) {
      if (
        this.customKeyFiguresValuesMap.get(item.id) != undefined &&
        this.customKeyFiguresValuesMap.get(item.id) != null
      ) {
        if (
          this.customKeyFiguresValuesMap.get(item.id).values[0].value != null &&
          this.customKeyFiguresValuesMap.get(item.id).values[0].value != '' &&
          this.customKeyFiguresValuesMap.get(item.id).values[0].value.charAt(0) != '['
        )
          this.allKeyFiguresList.push({ label: null, value: null, key: null, fieldName: item.fieldName, id: item.id });
      }
    }
  }

  getcustomkeyFigureById(id: number): any {
    return this.customKeyFiguresList.find((elt) => elt.id === id);
  }
  getCompanyProfile(id: any) {
    this.companyService.getCompany(id).subscribe((company) => {
      this.windowService
        .openWindowDeprecated(
          CompanyDetailsComponent,
          company,
          this.windowConfigService.createConfig(COMPANY_DEAL_CONFIG, company.shortName),
        )
        .then((sectionWindow) => {
          sectionWindow.onDataChange.subscribe((res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Saved',
              'Success',
            );
            this.companyService.getCompany(id).subscribe((company) => {
              this.dealOverview.companyProfile.companyDescription = company.companyDescription;
              this.dealOverview.companyProfile.company.name = company.name;
              this.dealOverview.companyProfile.company.name = company.name;
              this.dealOverview.companyProfile.companyLogo = company.companyLogo;
              if (this.dealOverview.companyProfile.companyLogo != null)
                this.getImageFromService(this.dealOverview.companyProfile.companyLogo.id);
              let displaySector: any[] = [];
              let displaySubSector: any[] = [];
              company.companySector.forEach((sector: any) => {
                displaySector.push({ id: sector.id, name: sector.name, parent: sector.parent });
              });
              company.groupIndustry.forEach((sector: any) => {
                displaySubSector.push({ id: sector.id, name: sector.name, parent: sector.parent });
              });

              this.dealOverview.companyProfile.sector = displaySector;
              this.dealOverview.companyProfile.groupIndustry = displaySubSector;
            });
          });
        });
    });
  }
  updateSelectedPieData(): void {
    this.getIcApprovalPieData(this.dealOverview.overviewIcApproval.icApprovals);
  }
  isIcApprovalInstrumentTypeExist(item, t) {
    // Use find method correctly to find an element in array 't' that matches item.icApprovalInstrumentType.value
    return t.find((element) => element.name === item.icApprovalInstrumentType.value) === undefined;
  }

  getIcApprovalPieData(data: any[]): any {
    this.IcApprovalsChartOptions.series[0].data = [];

    const isDisplayed = (item) =>
      this.configurableFieldsMap.get(item.icApprovalInstrumentType.value)?.displayed ||
      this.configurableFieldsMap.get(item.icApprovalInstrumentType.parent?.data.value)?.displayed;

    data.forEach((item) => {
      const isApprovalMatch = this.coIcApproval.coIcApproval
        ? item.coIcApproval && item.fund.id == this.coIcApproval.fundId
        : !item.coIcApproval;

      if (
        this.isIcApprovalInstrumentTypeExist(item, this.IcApprovalsChartOptions.series[0].data) &&
        item.lcyValue != null &&
        item.fcyValue != null &&
        isApprovalMatch &&
        isDisplayed(item)
      ) {
        this.IcApprovalsChartOptions.series[0].data.push({
          name: item.icApprovalInstrumentType.value,
          y: item.fcyValue,
        });
        this.IcApprovalsChartOptions = { ...this.IcApprovalsChartOptions };
      }
    });
  }

  isCoInvestedDeal() {
    return !isNil(this.dealOverview.investmentType)
      ? this.dealOverview.investmentType.investmentType == 'COINV'
      : false;
  }
  setCoInvestmentProperties = () => {
    this.fundOptions.push({
      label: this.dealOverview.mainInformations.firstInvestmentEntity.investmentEntity?.name,
      value: { coIcApproval: false },
    });
    this.dealOverview.mainInformations.coInvestmentEntities.forEach((investment) => {
      this.fundOptions.push({
        label: investment.investmentEntity?.name,
        value: { fundId: investment.investmentEntity.id, coIcApproval: true },
      });
    });
    this.fundOptions = [...this.fundOptions];
  };
  SetDealDetails() {
    if (this.data.readOnly == true)
      this.dealOverview = Object.assign(new DealCompanyOverview(), this.data.dealOverview);
  }

  getCompanyClosingDate() {
    if (this.dealOverview?.companyProfile != null) {
      this.dealOverview.companyProfile.closingDate = new Date(this.dealOverview?.companyProfile.closingDate);
    }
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

  assignDealOverview(dealOverview: any) {
    this.dealOverview = Object.assign(new DealCompanyOverview(), dealOverview);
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

    this.getIcApprovalInstrumentTypes();
  }

  async getDealDetails() {
    forkJoin([
      this.getOverviewFieldsConfigurationByDealCurrentStatus(this.data.dealOverview?.dealStatusDto?.id),
      this.dealCompanyOverviewService.getMainTermsParams(),
    ])
      .toPromise()
      .then(async ([currentStatusFieldsConfig, mainTermsParameters]) => {
        this.assignDealOverview(this.dealOverview);
        this.setOverviewFieldsConfiguration(currentStatusFieldsConfig, mainTermsParameters);
        await this.getCustomKeyFiguresForm(currentStatusFieldsConfig);
        await this.getCustomKeyFigures(this.data.deal.id);
        this.getKeyFigures();
        this.getKeyFiguresViews();
        this.updateKeyFiguresView();
        this.getCustomValuationAtEntryForm(currentStatusFieldsConfig);
        if (this.isCoInvestedDeal()) this.setCoInvestmentProperties();
        this.updateSelectedPieData();
      });
  }
  getOverviewFieldsConfigurationByDealCurrentStatus(dealStatusId: any): Observable<any> {
    return this.dealCompanyOverviewService.getOverviewFieldsByDealCurrentStatus(dealStatusId);
  }

  async getCustomKeyFigures(dealId: number) {
    const res = await this.dealCompanyOverviewService.getCustomKeyFigures(dealId).toPromise();
    if (res) {
      this.dealOverview.companySize.customKeyFigures = res;
      for (let fieldValue of this.dealOverview.companySize.customKeyFigures.customFieldValues) {
        this.customKeyFiguresValuesMap.set(fieldValue.customField.id, fieldValue);
      }
    } else {
      this.dealOverview.companySize.customKeyFigures = new SubmittedForm();
    }
  }

  async getCustomKeyFiguresForm(currentStatusFieldsConfig: FieldConfigurationShortcut[]) {
    const res = await this.formbuilderService
      .getFormByScope(SubModuleScopeEnum.KEY_FIGURES, this.dealOverview.id)
      .toPromise();
    if (res) {
      this.customKeyFiguresList = res.fieldSets[0].fields;
      this.customKeyFiguresList.forEach((keyFigure) => {
        const keyFigureConfig = currentStatusFieldsConfig.find(
          (config) => config.overviewId === keyFigure.relatedOverviewField.id,
        );
        this.customKeyFiguresConfigMap.set(keyFigure.id, keyFigureConfig);
      });
    }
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
  isNumber(value: any): boolean {
    // Check if value is a number and not a date string
    return typeof value === 'number';
  }
  getIcApprovalInstrumentTypes() {
    this.dealCompanyOverviewService.getIcApprovalInstrumentTypes().subscribe((res) => {
      this.parameters.icApprovalInstrumentTypes = [...res];
      this.setIcApprovalsColumn();
      this.createTreeNode(res);
      this.createConfigurableFieldsMap();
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

  createConfigurableFieldsMap() {
    this.parameters.icApprovalInstrumentTypes.map((instrumentType) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == instrumentType.value);
      let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
      this.configurableFieldsMap.set(instrumentType.value, obj);
      this.configurableIcApprovalsFieldsMap.set(instrumentType.value, obj);
    });
  }

  isDate(value: any): boolean {
    return value instanceof Date;
  }

  showPanel($event, panel: OverlayPanel) {
    let target = <HTMLElement>document.getElementById('image');
    panel.toggle($event, target);
  }
}
