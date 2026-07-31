import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Inject,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MenuItemConfig } from '../../../../../utils/models/menu-item-config';
import { InvestmentTimelineComponent } from '../investment-timeline/investment-timeline.component';
import { MenuItem } from 'primeng/api';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { OverviewParameters } from '../../../../models/overview-parameters';
import { DealCompanyOverview } from '../../../../models/deal-company-overview';
import { isNil } from 'lodash';
import { forkJoin, Observable } from 'rxjs';
import {
  CustomForm,
  CustomSectionDetails,
  CustomTabView,
  FieldConfigurationShortcut,
  MainTerms,
  NotificationStatusEnum,
  OverviewFieldsConfigurationsMap,
  Parameter,
  SubModuleScopeEnum,
} from 'models-lib';
import { Util, WindowConfigService, WindowService } from 'window-lib';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { TranslateService } from '@ngx-translate/core';
import { OverviewFieldsUtilService, AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { FormBuilderService } from '../../../../../custom-form/services/form-builder.service';
import { CONFIG } from '../../../../../../environments/overviewFieldsConfig';
import { DealCompanyDashboardSnapComponent } from '../deal-company-dashboard-snap/deal-company-dashboard-snap.component';
import { InvestmentParametersComponent } from '../investment-parameters/investment-parameters.component';
import { DealFinancialStructureComponent } from '../deal-financial-structure/deal-financial-structure.component';
import { EditDealProfileComponent } from '../overview-sections/edit-deal-profile/edit-deal-profile.component';
import { OtherAeParameter } from '../../../../models/other-ae-parameter';
import { DealShortcut } from 'src/app/pipeline/models/deal-shortcut';
import { PipelineService } from '../../../../services/pipeline.service';
import { EditMainTermsComponent } from '../overview-sections/edit-main-terms/edit-main-terms.component';
import { CustomDynamicTabViewComponent } from 'form-builder-lib';
import { marked } from 'marked';
import { DomSanitizer } from '@angular/platform-browser';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';
import { AiInsightDTO } from '../../../../../ia-chat/models/AiInsightDTO';
import { HttpErrorResponse } from '@angular/common/http';

@Component({
  selector: 'app-deal-company-dashboard-container',
  templateUrl: './deal-company-dashboard-container.component.html',
  styleUrls: ['./deal-company-dashboard-container.component.css'],
})
export class DealCompanyDashboardContainerComponent extends AuditComponent implements OnInit {
  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;

  @Output() spinnerLoading = new EventEmitter<any>();

  parameters: OverviewParameters = new OverviewParameters();
  dealOverview: DealCompanyOverview = new DealCompanyOverview();
  revenueTitle: string = 'COMPANY.REVENUE';
  ebitdaTitle: string = 'COMPANY.EBITDA';
  hasUpdateAccess: boolean = true;
  isCoInvForkStatus: boolean = false;
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();

  overviewFieldsConfiguration: Map<string, string>;
  currentStatusFieldsConfig: FieldConfigurationShortcut[];
  configurableKeyDatesFieldsMap = new Map<String, any>();
  mainTermsParameters: Parameter[] = [];
  dealTranslate: any;

  countryName: string = '-';
  validCustomFields: boolean = true;
  submitted: boolean = false;
  revisionId: number;
  fieldSetsWithRelatedFields: any = {};
  overviewFieldsKeysConfiguration: Map<string, string>;
  overviewFieldsConfig = CONFIG.FieldsConfig;
  fieldLabelToPropertyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
  fieldPropertyToKeyMap: Map<string, string> = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  itemsMenu: MenuItem[] = [];
  ///Deal Profile///
  customDealInfoForm: CustomForm = new CustomForm();

  //Map<key: id of customField, value: config of related overviewField> for  other deal info
  customDealInfoConfigMap = new Map<number, FieldConfigurationShortcut>();

  dealShortcut: DealShortcut = new DealShortcut();
  mainTermsEditData: any;
  customSection: CustomSectionDetails;
  isGptLoading: boolean = false;
  dealAiAnalysis: any = null;
  loading: boolean = true;

  constructor(
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private moduleLoadService: ModuleLoadService,
    private translateService: TranslateService,
    public featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private componentFactoryResolver: ComponentFactoryResolver,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    private formbuilderService: FormBuilderService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private pipelineService: PipelineService,
    private sanitizer: DomSanitizer,
  ) {
    super(sharedService);

    this.itemsMenu = [
      new MenuItemConfig('overviewTab', '', false, true, false, 'pi pi-home', () => this.insertOverviewSnapComponent()),
      new MenuItemConfig(
        'dealProfileTab',
        'DEAL.DEAL_OVERVIEW_ITEMS.DEAL_PROFILE',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.DEAL_PROFILE'),
        false,
        '',
        () => this.injectDealProfile(),
      ),
      new MenuItemConfig(
        'invstmentParametersTab',
        'DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS'),
        false,
        '',
        () => this.injectInvestmentParamaters(),
      ),
      new MenuItemConfig(
        'mainTermsTab',
        'DEAL.DEAL_OVERVIEW_ITEMS.MAIN_TERMS',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.MAIN_TERMS'),
        false,
        '',
        () => this.injectMainTerms(false),
      ),
      new MenuItemConfig(
        'dealFinancialStructureTab',
        'DEAL.DEAL_OVERVIEW_ITEMS.DEAL_FINANCIAL_STRUCTURE',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.DEAL_FINANCIAL_STRUCTURE'),
        false,
        '',
        () => this.injectDealFinancialStructure(),
      ),
      new MenuItemConfig(
        'investmentTimelineTab',
        'DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_TIMELINE',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_TIMELINE'),
        false,
        '',
        () => this.injectInvestmentTimelineComponent(),
      ),
    ];
    this.itemsMenu = this.itemsMenu.filter((item) => item.visible);
    this.overviewFieldsConfiguration = OverviewFieldsConfigurationsMap.FieldLABELTOPROPERTY;
    this.translateService.get('DEAL').subscribe((res) => {
      this.dealTranslate = res;
    });

    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  async ngOnInit() {
    this.loading = true;
    try {
      this.revisionId = isNil(this.data.readOnly) ? 0 : this.data.revisionId;
      await this.getDealShortcut();
      this.dealOverview = this.data?.dealOverview;
      await this.getDealDetails();
      this.addDynamicCustomTabViews();
      this.getDealInfoParams();
      this.insertOverviewSnapComponent();
    } catch (error) {
      console.log('Error', error);
      this.spinnerLoading.emit(false);
    }
  }
  private addDynamicCustomTabViews() {
    for (let tabView of this.customSection.customTabViews) {
      if (tabView.isDynamicTabView)
        this.itemsMenu.push(
          new MenuItemConfig('', tabView.tabViewName, false, true, this.data == null || this.data.id == null, '', () =>
            this.createCustomDynamicTabView(tabView),
          ),
        );
    }
  }

  async createCustomDynamicTabView(tabView: CustomTabView) {
    if (isNil(this.data) || this.data.id == null) return;
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const dynamicTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomDynamicTabViewComponent);
    const customDynamicTabViewComponent: ComponentRef<CustomDynamicTabViewComponent> = dynamicTabViewFactory.create(
      this.container.parentInjector,
    );
    customDynamicTabViewComponent.instance.data = {
      ...Util.copy(this.dealOverview),
      readOnly: this.data.readOnly,
      audit: this.data.audit,
      currentStatusFieldsConfig: this.currentStatusFieldsConfig,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
      customSectionName: this.customSection.sectionName,
      field: this.data.field,
      relatedToEntity: this.data?.relatedToEntity,
    };
    customDynamicTabViewComponent.instance.customTabView = tabView;
    customDynamicTabViewComponent.instance.submittedFormUpdated.subscribe(
      (submittedForm) => (this.dealOverview.submittedForm = submittedForm),
    );
    this.container.insert(customDynamicTabViewComponent.hostView);
  }
  async getDealShortcut() {
    if (this.data.readOnly != null) {
      const res = await this.pipelineService.getDealShortcutAudit(this.data.id, this.data.revisionId).toPromise();
      this.dealShortcut = res;

      this.dealShortcut.funds = isNil(this.dealShortcut.firstInvestmentEntity.investmentEntity)
        ? ''
        : this.dealShortcut.firstInvestmentEntity.investmentEntity.name;

      if (this.dealShortcut.coInvestmentEntities != null) {
        this.dealShortcut.coInvestmentEntities.forEach((investment) => {
          this.dealShortcut.funds += `,${investment.investmentEntity.name}`;
        });
      }
      if (!isNil(this.dealShortcut.screeningMemoLink)) {
        this.dealShortcut.screeningMemoLink =
          this.dealShortcut.screeningMemoLink.length != 0
            ? this.dealShortcut.screeningMemoLink.startsWith('http://') ||
              this.dealShortcut.screeningMemoLink.startsWith('https://')
              ? this.dealShortcut.screeningMemoLink
              : `http://${this.dealShortcut.screeningMemoLink}`
            : null;
      }
      await this.initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters();
    } else {
      const res = await this.pipelineService.getDealShortcutById(this.data.id).toPromise();
      this.dealShortcut = res;

      this.dealShortcut.funds = isNil(this.dealShortcut.firstInvestmentEntity.investmentEntity)
        ? ''
        : this.dealShortcut.firstInvestmentEntity.investmentEntity.name;

      if (this.dealShortcut.coInvestmentEntities != null) {
        this.dealShortcut.coInvestmentEntities.forEach((investment) => {
          this.dealShortcut.funds += `,${investment.investmentEntity.name}`;
        });
      }
      if (!isNil(this.dealShortcut.screeningMemoLink)) {
        this.dealShortcut.screeningMemoLink =
          this.dealShortcut.screeningMemoLink.length != 0
            ? this.dealShortcut.screeningMemoLink.startsWith('http://') ||
              this.dealShortcut.screeningMemoLink.startsWith('https://')
              ? this.dealShortcut.screeningMemoLink
              : `http://${this.dealShortcut.screeningMemoLink}`
            : null;
      }
      await this.initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters();
    }
  }

  async initializeOverviewFieldsConfigurationAndGetCompanyKeyDateParameters() {
    if (this.dealShortcut.dealStatus != null) {
      const res = await this.dealCompanyOverviewService
        .getOverviewFieldsByDealCurrentStatus(this.dealShortcut.dealStatus.id)
        .toPromise();
      this.currentStatusFieldsConfig = res;
      this.overviewFieldsState = new OverviewFieldsState();
      this.currentStatusFieldsConfig.forEach((field) => {
        if (this.overviewFieldsConfiguration.has(field.label)) {
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].mandatory = field.mandatory;
          this.overviewFieldsState[this.overviewFieldsConfiguration.get(field.label)].displayed = field.displayed;
        }
      });
    }
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }

  private injectInvestmentParamaters() {
    this.container.clear();
    const InvestmentParametersFactory =
      this.componentFactoryResolver.resolveComponentFactory(InvestmentParametersComponent);
    const investmentParametersComponent = InvestmentParametersFactory.create(this.container.parentInjector);
    investmentParametersComponent.instance.data = {
      ...this.data,
      customSectionName: this.customSection.sectionName,
      relatedToEntity: this.data?.relatedToEntity,
    };
    investmentParametersComponent.instance.dealOverview = Util.copy(this.dealOverview);
    investmentParametersComponent.instance.currentStatusFieldsConfig = this.currentStatusFieldsConfig;
    investmentParametersComponent.instance.overviewFieldsState = this.overviewFieldsState;
    investmentParametersComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    investmentParametersComponent.instance.customSection = this.customSection;
    investmentParametersComponent.instance.revenueTitle = this.revenueTitle;
    investmentParametersComponent.instance.ebitdaTitle = this.ebitdaTitle;
    investmentParametersComponent.instance.dataChangeEvent.subscribe(
      (dealOverview) => (this.dealOverview = Util.copy(dealOverview)),
    );
    this.container.insert(investmentParametersComponent.hostView);
  }
  private async injectDealProfile() {
    this.container.clear();
    const DealProfileFactory = this.componentFactoryResolver.resolveComponentFactory(EditDealProfileComponent);
    const dealProfileComponent = DealProfileFactory.create(this.container.parentInjector);
    let data = {
      ...this.extractCommonData(),
      customDealInfoConfig: this.customDealInfoConfigMap,
      isCoInvestedDeal: this.isCoInvestedDeal(),
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_PROFILE_TAB']['ALL_FIELDS'],
      ),
      deal: { ...this.dealShortcut, investmentType: this.data.deal.investmentType },
      dealOverview: this.dealOverview,
      company: this.data.deal.company,
      currentStatusFieldsConfig: this.currentStatusFieldsConfig,
      config: this.overviewFieldsState,
      overviewFieldsState: this.overviewFieldsState,
      customSectionName: this.customSection.sectionName,
      isOwner: this.data.isOwner,
      relatedToEntity: this.data?.relatedToEntity,
    };
    data.companyProfile = await this.getOverviewCompanyProfile(this.data.id, this.data.revisionId).toPromise();
    data.deal.sectors = data.companyProfile.sector;
    dealProfileComponent.instance.data = data;
    dealProfileComponent.instance.customTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Deal Profile',
    );
    dealProfileComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    dealProfileComponent.instance.dataChangeEvent.subscribe((data) => {
      this.dealOverview = Util.copy(data.dealOverview);
      this.dealShortcut = Util.copy(data.deal);
      this.data.deal.investmentType = Util.copy(data.deal?.investmentType);
      this.dataChangeEvent.emit(this.dealOverview);
    });
    this.container.insert(dealProfileComponent.hostView);
  }
  isCoInvestedDeal() {
    return !isNil(this.dealOverview.investmentType)
      ? this.dealOverview.investmentType.investmentType == 'COINV'
      : false;
  }
  private injectDealFinancialStructure() {
    this.container.detach();
    const DealFinancialStructureFactory = this.componentFactoryResolver.resolveComponentFactory(
      DealFinancialStructureComponent,
    );
    const dealFinancialStructureComponent = DealFinancialStructureFactory.create(this.container.parentInjector);
    let data: any = { ...this.data };
    dealFinancialStructureComponent.instance.isCoInvForkStatus = this.data.deal.coInvForkStatus;
    dealFinancialStructureComponent.instance.data = data;
    dealFinancialStructureComponent.instance.dealOverview = this.dealOverview;
    dealFinancialStructureComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    dealFinancialStructureComponent.instance.overviewFieldsState = this.overviewFieldsState;
    dealFinancialStructureComponent.instance.currentStatusFieldsConfig = this.currentStatusFieldsConfig;
    dealFinancialStructureComponent.instance.dataChangeEvent.subscribe((dealOverview) => {
      this.dealOverview = Util.copy(dealOverview);
      this.dataChangeEvent.emit(this.dealOverview);
    });
    this.container.insert(dealFinancialStructureComponent.hostView);
  }

  insertOverviewSnapComponent = () => {
    this.container.clear();
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const overviewFactory = this.componentFactoryResolver.resolveComponentFactory(DealCompanyDashboardSnapComponent);
    const overviewComponent: ComponentRef<DealCompanyDashboardSnapComponent> = overviewFactory.create(
      this.container.parentInjector,
    );
    let data: any = { ...this.data };
    data.operationOrigin = this.data.operationOrigin;
    overviewComponent.instance.data = data;
    overviewComponent.instance.dealOverview = this.dealOverview;
    overviewComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    overviewComponent.instance.isCoInvForkStatus = this.data.deal.coInvForkStatus;
    overviewComponent.instance.spinnerLoading.subscribe((res) => {
      this.spinnerLoading.emit(false);
    });
    this.container.insert(overviewComponent.hostView);
  };

  private injectMainTerms(isSummaryLegalTerms: boolean) {
    this.container.detach();
    this.mainTermsEditData = {
      ...this.extractCommonData(),
      isSummaryLegalTerms: false,
      keys: {
        ...this.overviewFieldsUtilService.getKeysConfiguration(
          this.fieldSetsWithRelatedFields['MAIN_TERMS']['ALL_FIELDS'],
        ),
      },
    };
    const editMainTermsFactory = this.componentFactoryResolver.resolveComponentFactory(EditMainTermsComponent);
    const editMainTermsComponent = editMainTermsFactory.create(this.container.parentInjector);

    if (this.mainTermsEditData) {
      let data = this.mainTermsEditData;
      editMainTermsComponent.instance.data = data;
      editMainTermsComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
      editMainTermsComponent.instance.dataChangeEvent.subscribe((overviewMainTerms) => {
        this.dealOverview.overviewMainTerms = Util.copy(overviewMainTerms);
      });

      this.container.insert(editMainTermsComponent.hostView);
    }
  }

  private async injectInvestmentTimelineComponent() {
    this.container.detach();
    const investmentTimelineFactory =
      this.componentFactoryResolver.resolveComponentFactory(InvestmentTimelineComponent);
    const investmentTimelineComponent = investmentTimelineFactory.create(this.container.parentInjector);

    let data = {
      ...this.extractCommonData(),
      overviewFieldsState: this.overviewFieldsState,
      dates: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['COMPANY_DATES']['ALL_FIELDS'],
      ),
    };
    data.companyProfile = await this.getOverviewCompanyProfile(this.data.id, this.data.revisionId).toPromise();
    investmentTimelineComponent.instance.data = data;
    investmentTimelineComponent.instance.overviewFieldsState = this.overviewFieldsState;
    investmentTimelineComponent.instance.hasUpdateAccess = this.hasUpdateAccess;
    investmentTimelineComponent.instance.parameters = this.parameters;
    investmentTimelineComponent.instance.currentStatusFieldsConfig = this.currentStatusFieldsConfig;
    investmentTimelineComponent.instance.dataChangeEvent.subscribe((companyProfile) => {
      this.dealOverview.companyProfile = Util.copy(companyProfile);
    });
    this.container.insert(investmentTimelineComponent.hostView);
  }

  async getCompanyKeyDateparameters() {
    const res = await this.dealCompanyOverviewService.getCompanykeyDateParameters().toPromise();
    this.parameters.companyKeyDate = [...res];
    this.parameters.companyKeyDate.map((keyDate) => {
      let conf = this.currentStatusFieldsConfig.find((elt) => elt.label == keyDate.value);
      let obj = { mandatory: conf.mandatory, displayed: conf.displayed };
      this.configurableKeyDatesFieldsMap.set(keyDate.value, obj);
    });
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
    this.getCompanyKeyDateparameters();
  }

  async getDealDetails() {
    try {
      const [currentStatusFieldsConfig, mainTermsParameters] = await forkJoin([
        this.getOverviewFieldsConfigurationByDealCurrentStatus(this.dealOverview?.dealStatusDto?.id),
        this.dealCompanyOverviewService.getMainTermsParams(),
      ]).toPromise();

      this.setOverviewFieldsConfiguration(currentStatusFieldsConfig, mainTermsParameters);
      this.getCustomDealInfoForm(currentStatusFieldsConfig);
      this.mainTermsEditData = {
        ...this.extractCommonData(),
        isSummaryLegalTerms: false,
        keys: {
          ...this.overviewFieldsUtilService.getKeysConfiguration(
            this.fieldSetsWithRelatedFields['MAIN_TERMS']['ALL_FIELDS'],
          ),
        },
      };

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
    } catch (error) {
      console.error('Error fetching deal details:', error);
    }
  }

  getOverviewFieldsConfigurationByDealCurrentStatus(dealStatusId: any): Observable<any> {
    return this.dealCompanyOverviewService.getOverviewFieldsByDealCurrentStatus(dealStatusId);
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

  extractCommonData(): any {
    return {
      field: this.data.field,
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
      readOnly: this.data.readOnly,
      isReadOnlyAccessRights: this.data.isReadOnlyAccessRights,
    };
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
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
  onToggle(event: Event, overlayPanel: any) {
    overlayPanel.toggle(event);
  }
  onPanelShow() {
    this.isGptLoading = true;
    this.analyseDealUsingAi(this.data.deal.id);
  }

  analyseDealUsingAi(dealId: number): void {
    this.dealCompanyOverviewService.getDealAiInsight(dealId).subscribe(
      async (res: AiInsightDTO) => {
        const fixedCharsesult = this.fixParagraphWrongChars(res?.analysisContent);
        const highlightedResult = this.highlightKeywords(fixedCharsesult);
        const rawHtml = await marked(highlightedResult);
        this.dealAiAnalysis = this.sanitizer.bypassSecurityTrustHtml(rawHtml);
        this.isGptLoading = false;
      },
      (error: HttpErrorResponse) => {
        this.showErrorWithNotification(error);
        this.isGptLoading = false;
        this.dealAiAnalysis = null;
      },
    );
  }

  private showErrorWithNotification(error: HttpErrorResponse) {
    console.error('Error fetching deal analysis', error?.error);
    let errorMessage = 'Could not generate insight! Please try again later';
    if (error?.error?.status === 503) {
      errorMessage = 'Oops! The AI service is temporarily unavailable. Please try again later.';
    }
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Error,
      errorMessage,
      'Insight Generation Failed',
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
  getOverviewCompanyProfile(id, revisionId?): Observable<any> {
    if (isNil(revisionId)) {
      return this.dealCompanyOverviewService.getOverviewCompanyProfile(id);
    }
    return this.dealCompanyOverviewService.getOverviewCompanyProfileAtSpecificRevision(id, revisionId);
  }

  copied = false;
  saved = false;

  copyMetrics() {
    const el = document.getElementById('metricsAnalysisContent');
    if (!el) return;

    const text = el.innerText;
    navigator.clipboard
      .writeText(text)
      .then(() => this.showBubble('copied'))
      .catch((err) => console.error(err));
  }
  saveMetrics() {
    const el = document.getElementById('metricsAnalysisContent');
    if (!el) return;

    const text = el.innerText;
    const blob = new Blob([text], { type: 'text/plain;charset=utf-8' });
    const url = window.URL.createObjectURL(blob);

    const a = document.createElement('a');
    a.href = url;
    a.download = 'deal-analysis.txt';
    a.click();

    window.URL.revokeObjectURL(url);
    this.showBubble('saved');
  }

  private showBubble(type: 'copied' | 'saved') {
    if (type === 'copied') this.copied = true;
    if (type === 'saved') this.saved = true;

    setTimeout(() => {
      if (type === 'copied') this.copied = false;
      if (type === 'saved') this.saved = false;
    }, 1500);
  }
}
