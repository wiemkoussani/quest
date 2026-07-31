import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { CashflowFieldsConfiguration } from '../../../models/cashflow-fields-configuration';
import { InvestmentCashflowType } from '../../../models/investment-cashflow-type';
import { CashflowParametersConfiguration } from '../../../models/Cashflow-parameters-configuration';
import {
  CustomWorkflow,
  EntityAuditEnum,
  NotificationStatusEnum,
  OverviewFieldRelatedFieldSetEnum,
  OverviewFields,
  OverviewFieldsStatusConfiguration,
  Status,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { noop, Observable } from 'rxjs';
import { AuditComponent, OverviewFieldsUtilService, PROPERTIES_WINDOWS } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { RevisionsListComponent } from '../../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../../utils/config/audits.config';
import { INTRO_CONFIG_FUNDRAISING, WindowConfigService, WindowService } from 'window-lib';
import { DealService } from 'src/app/deal/services/deal.service';
import { TranslateService } from '@ngx-translate/core';
import { FormBuilderService } from '../../../../custom-form/services/form-builder.service';
import { isNil } from 'lodash';
import { EnvironmentFields } from 'src/app/parameters/models/EnvironmentFields';
import { PositionFieldsConfiguration } from '../../../models/position/position-fields-configuration';
import { PositionFieldsTransactionConfig } from '../../../models/position/position-fields-transaction-config';
import { CashflowPositionFieldsLink } from '../../../models/position/cashflow-position-fields-link';
import { PositionFieldLink } from '../../../models/position/position-fields-link';
import { PositionLinkTypeEnum } from '../../../../investment-cashflows/models/PositionLinkType.enum';
import { ADD_CATEGORY_CONFIG } from '../../../../forum/forum.config';
import { AddCashflowFieldLinkComponent } from '../add-cashflow-field-link/add-cashflow-field-link.component';
import { PositionFieldsConfigurationsMap } from '../../../../investment-cashflows/models/position-fields-map';
import { PositionFormulaEnumMap } from '../../../../investment-cashflows/models/position-formula-map';

@Component({
  selector: 'app-parameters-configuration',
  templateUrl: './parameters-configuration.component.html',
  styleUrls: ['./parameters-configuration.component.css'],
})
export class ParametersConfigurationComponent extends AuditComponent implements OnInit {
  @Input() data;
  @Output() closeEvent = new EventEmitter();
  @Input() overview: any;
  cols: any[];
  cashflowFieldsData: CashflowFieldsConfiguration[] = [];
  overviewFieldsData: OverviewFields[] = [];
  allCustomWorkflow: CustomWorkflow[];
  configurationData: any;

  allWorkflowDefinitions: any;
  currentCustomWorkflow: any;
  currentWorkflowDefinitionId: any;
  selectedWorkflowDefinition: any;
  isWorkflowStructureDialogVisible: boolean;
  ConfigurationType = {
    POSITION: 'position',
    CASHFLOW: 'cashflow',
    OVERVIEW: 'overview',
    ABOUT_COMPANY: 'aboutCompany',
    ABOUT_DEAL: 'aboutDeal',
  };

  exclusiveMCPFields = ['Loan'];
  displayIconList = {
    true: 'fa fa-eye',
    false: 'fa fa-eye-slash',
  };

  responseClassMap = {
    true: 'check',
    false: 'notRequired',
    'rq-false': 'notRequired',
    'rq-true': 'times',
  };

  rowGroupMetadata: any;
  colspan1: any;
  isOverview = false;
  isOverFLow = false;
  isAboutCompany = false;
  isAboutDeal = false;

  displayOverviewConfig: boolean = false;
  displayCashFlowConfig: boolean = false;
  displayPositionConfig: boolean = false;
  displayAboutCompanyConfig: boolean = false;
  displayAboutDealConfig: boolean = false;

  instrumentTypesFilterOptions = ['ACTION', 'LOAN', 'OBLIGATION'];
  instrumentType: string;
  positionFormulaEnumMap: Map<string, string>;
  isPositionConfigUpdated: boolean = false;
  baseRequiredFieldKeysList=['COMPANY.COMPANY_NAME','COMPANY.SHORT_NAME','DEAL.OFFICE_IN_CHARGE','WORKFLOW.MANDATORY_FIELDS.COUNTRY_REGION']

  constructor(
    private dealService: DealService,
    public parameterService: ParametersService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public searchService: SearchService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private translateService: TranslateService,
    private formBuilderService: FormBuilderService,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
  ) {
    super(sharedService);
    this.positionFormulaEnumMap = PositionFormulaEnumMap.PositionFormulaEnumMap;
  }

  ngOnInit() {
    if (this.data?.readOnly) {
      this.overview = this.data.overview;
    }
    switch (this.overview.type) {
      case this.ConfigurationType.OVERVIEW:
        this.displayOverviewConfig = this.isOverviewConfig();
        this.getOverviewConfigurationParameters(this.data.customWorkflowId);
        this.isOverview = true;
        break;
      case this.ConfigurationType.CASHFLOW:
        this.instrumentTypesFilterOptions.unshift('ALL');
        this.instrumentType = this.instrumentTypesFilterOptions[0];
        this.displayCashFlowConfig = this.isCashFlowConfig();
        this.getCashflowConfigurations();
        this.isOverFLow = true;
        break;
      case this.ConfigurationType.POSITION:
        this.instrumentType = this.instrumentTypesFilterOptions[0];
        this.displayPositionConfig = this.isPositionConfig();
        this.getPositionConfigurations();
        this.isOverFLow = true;
        this.instrumentType = this.instrumentTypesFilterOptions[0];
        break;
      case this.ConfigurationType.ABOUT_COMPANY:
        this.displayAboutCompanyConfig = this.isAboutCompanyConfig();
        this.getAboutCompanyConfigurationParameters();
        break;
      case this.ConfigurationType.ABOUT_DEAL:
        this.displayAboutDealConfig = this.isAboutDealConfig();
        this.getAboutDealConfigurationParameters();
        break;
      default:
    }
    this.dealService.getSnapshotFilterParameters().subscribe((res) => {
      this.allCustomWorkflow = res.customWorkflows;
    });
  }
  isOverviewConfig() {
    if (this.ConfigurationType.OVERVIEW == this.overview?.type) {
      return true;
    }
    return false;
  }
  isCashFlowConfig() {
    if (this.ConfigurationType.CASHFLOW == this.overview?.type) {
      return true;
    }
    return false;
  }
  isPositionConfig() {
    if (this.ConfigurationType.POSITION == this.overview?.type) {
      return true;
    }
    return false;
  }
  isAboutCompanyConfig() {
    if (this.ConfigurationType.ABOUT_COMPANY == this.overview?.type) {
      return true;
    }
    return false;
  }
  isAboutDealConfig() {
    if (this.ConfigurationType.ABOUT_DEAL == this.overview?.type) {
      return true;
    }
    return false;
  }

  updateRowGroupMetaData(filtredData?) {
    this.rowGroupMetadata = {};
    let data = filtredData ? filtredData : this.configurationData;
    if (data) {
      for (let i = 0; i < data.length; i++) {
        let rowData = data[i];
        let relatedFieldSet = rowData.relatedFieldSet;
        if (i == 0) {
          this.rowGroupMetadata[relatedFieldSet] = { index: 0, size: 1 };
        } else {
          let previousRowData = data[i - 1];
          let previousRowGroup = previousRowData.relatedFieldSet;
          if (relatedFieldSet === previousRowGroup) this.rowGroupMetadata[relatedFieldSet].size++;
          else {
            this.rowGroupMetadata[relatedFieldSet] = { index: i, size: 1 };
          }
        }
      }
    }
  }

  updatePositionRowGroupMetadata() {
    this.rowGroupMetadata = {};
    this.configurationData.forEach((rowData, index) => {
      const transactionNatureLabel = rowData.transactionNature?.label || 'Unknown';
      if (!this.rowGroupMetadata[transactionNatureLabel]) {
        this.rowGroupMetadata[transactionNatureLabel] = { index };
      }
    });
  }

  getOverviewConfigurationParameters(id) {
    this.parameterService.getOverviewConfigurationParametersByCustomWorkflowId(id).subscribe((res) => {
      this.allWorkflowDefinitions = res.allWorkflowDefinitions;
      this.currentCustomWorkflow = res.selectedWorkflow;
      this.currentWorkflowDefinitionId = res.workflowDefinitionId;
      this.selectedWorkflowDefinition = this.allWorkflowDefinitions.find(
        (workflowDefinition) => workflowDefinition.id == this.currentWorkflowDefinitionId,
      );
      this.getOverviewConfigurations(this.currentWorkflowDefinitionId, this.data.revisionId);
    });
  }

  getOverviewConfigurations(workflowDefinitionId: number, revisionId: number) {
    if (isNil(revisionId)) {
      this.parameterService.getOverviewConfiguration(workflowDefinitionId).subscribe((res) => {
        this.handleOverviewConfiguration(res);
      });
    } else {
      this.parameterService
        .getOverviewConfigurationAtSpecificRevision(workflowDefinitionId, revisionId)
        .subscribe((res) => {
          this.handleOverviewConfiguration(res);
        });
    }
  }

  handleOverviewConfiguration(res: any) {
    let date = Date.now();
    let statusList: Status[] = res.statusList;
    this.cols = statusList;
    this.colspan1 = this.cols.length + 1;
    let overviewFieldsConfigurations: OverviewFields[] = [];
    //if (this.data.readOnly)
    // res.overviewFieldsConfiguration = res.overviewFieldsConfiguration.filter(overview => this.data.overview.id == overview.id);
    res.overviewFieldsConfiguration.map((overviewField) => {
      if (
        !isNil(overviewField.mandatoryFieldsEnum) &&
        !overviewField.mandatoryFieldsEnum.includes('Custom') &&
        !overviewField.mandatoryFieldsEnum.includes('DYNAMIC')
      ) {
        let fieldset = this.overviewFieldsUtilService.getRelatedFieldSetByKey(overviewField.mandatoryFieldsEnum);
        overviewField.relatedFieldSetEnum = fieldset;
        let fieldInfos = this.overviewFieldsUtilService.getOverviewFieldInformationByKey(
          overviewField.mandatoryFieldsEnum,
        );
        overviewField.labelKey = fieldInfos.labelKey;
        overviewField.visibilityKey = fieldInfos.visibilityKey;
      }
      if (overviewField.customField && overviewField.relatedEntityEnum == 'COMPANY') {
        if (overviewField.relatedCustomFieldsetName == 'Region')
          overviewField.relatedCustomFieldsetName = 'Company region';
        else if (overviewField.relatedCustomFieldsetName == 'Main Information')
          overviewField.relatedCustomFieldsetName = 'Company main information';
        else if (overviewField.relatedCustomFieldsetName == 'Activity')
          overviewField.relatedCustomFieldsetName = 'Company activity';
        else if (!overviewField.relatedCustomFieldsetName.toLowerCase().startsWith('company'))
          overviewField.relatedCustomFieldsetName = `Company ${overviewField.relatedCustomFieldsetName.toLowerCase()}`;
      }

      /** display deal and company  main terms in the same section main terms   **/
      if (
        overviewField.relatedFieldSetEnum == 'DEAL_MAIN_TERMS' ||
        overviewField.relatedFieldSetEnum == 'COMPANY_MAIN_TERMS'
      )
        overviewField.relatedFieldSetEnum = 'MAIN_TERMS';
      /** case of new status**/
      let statusMap = new Map<string, OverviewFieldsStatusConfiguration>();
      statusMap = new Map(Object.entries(overviewField.fieldConfigurationByStatus));
      statusList.map((status) => {
        if (!statusMap.has(String(status.id))) {
          let overviewStatusConfig: OverviewFieldsStatusConfiguration = new OverviewFieldsStatusConfiguration();
          overviewStatusConfig.status = status;
          statusMap.set(String(status.id), overviewStatusConfig);
          overviewField.overviewStatusConfigurationList.push(overviewStatusConfig);
        }
      });
      /** ** */
      overviewField.fieldConfigurationByStatus = statusMap;
      overviewField.dataMap = statusMap;
      if (overviewField.relatedFieldSetEnum != null) {
        overviewFieldsConfigurations.push(overviewField);
      }
    });
    overviewFieldsConfigurations.sort((a, b) => {
      return isNil(a.relatedFieldSetEnum) ? 1 : a.relatedFieldSetEnum.localeCompare(b.relatedFieldSetEnum);
    });
    this.overviewFieldsData = overviewFieldsConfigurations;
    this.configurationData = overviewFieldsConfigurations;
    this.configurationData.forEach((element) => {
      if (element.customField) {
        element.relatedFieldSet = element.relatedCustomFieldsetName;
      } else {
        element.relatedFieldSet = OverviewFieldRelatedFieldSetEnum[element.relatedFieldSetEnum];
      }
      this.configurationData.sort((a, b) => {
        return isNil(a.relatedFieldSet) ? 1 : a.relatedFieldSet.localeCompare(b.relatedFieldSet);
      });
      this.applyDealFieldTranslations(element);
    });
    this.updateRowGroupMetaData();
  }

  getAboutCompanyConfigurationParameters() {
    this.parameterService.getAboutCompanyConfigurationParameters().subscribe((res) => {
      let values = res.environmentFields;
      let envList: EnvironmentFields[] = values; // .filter(response=>response.environment!='ERP');
      this.cols = envList;
      this.colspan1 = this.cols.length + 1;
      let overviewFieldsConfigurations: any[] = [];

      res.overviewFieldsConfiguration.map((overviewField) => {
        let envFieldConf = overviewField;
        // console.log("fieldsss "+JSON.stringify(overviewField));

        if (
          !isNil(envFieldConf.mandatoryFieldsEnum) &&
          !envFieldConf.mandatoryFieldsEnum.includes('Custom') &&
          !envFieldConf.mandatoryFieldsEnum.includes('DYNAMIC')
        ) {
          let fieldset = this.overviewFieldsUtilService.getRelatedFieldSetByKey(envFieldConf.mandatoryFieldsEnum);
          overviewField.relatedFieldSetEnum = fieldset;
          let fieldInfos = this.overviewFieldsUtilService.getOverviewFieldInformationByKey(
            envFieldConf.mandatoryFieldsEnum,
          );

          envFieldConf.labelKey = fieldInfos.labelKey;
          envFieldConf.visibilityKey = fieldInfos.visibilityKey;
        }
        /** display deal and company  main terms in the same section main terms   **/
        if (overviewField.relatedFieldSetEnum == 'MAIN_TERMS') {
          if (overviewField.mandatoryFieldsEnum.startsWith('AboutDeal')) {
            overviewField.relatedFieldSetEnum = 'DEAL_MAIN_TERMS';
          } else if (overviewField.mandatoryFieldsEnum.startsWith('AboutCompany')) {
            overviewField.relatedFieldSetEnum = 'COMPANY_MAIN_TERMS';
          }
        }
        if (overviewField.relatedCustomFieldsetName == 'Region')
          overviewField.relatedCustomFieldsetName = 'Company region';
        if (overviewField.relatedCustomFieldsetName == 'Main Information')
          overviewField.relatedCustomFieldsetName = 'Company main information';
        if (overviewField.relatedCustomFieldsetName == 'Activity')
          overviewField.relatedCustomFieldsetName = 'Company activity';
        // /** case of new status**/
        let envMap = new Map<string, any>();
        envMap = new Map(Object.entries(overviewField.fieldConfigurationByEnv));
        envList.map((env) => {
          if (!envMap.has(String(env.id))) {
            let overviewEnvConfig: any;
            overviewEnvConfig.status = status;
            envMap.set(String(env.id), overviewEnvConfig);
            overviewField.environmentConfigurationList.push(overviewEnvConfig);
          }
        });
        // /** ** */
        overviewField.fieldConfigurationByEnv = envMap;
        overviewField.dataMap = envMap;
        overviewFieldsConfigurations.push(overviewField);
      });
      overviewFieldsConfigurations.sort((a, b) => {
        return isNil(a.relatedFieldSetEnum) ? 1 : a.relatedFieldSetEnum.localeCompare(b.relatedFieldSetEnum);
      });
      this.overviewFieldsData = overviewFieldsConfigurations;
      this.configurationData = overviewFieldsConfigurations;

      this.configurationData.forEach((element) => {
        if (element.customField) {
          element.relatedFieldSet = element.relatedCustomFieldsetName;
        } else {
          element.relatedFieldSet = OverviewFieldRelatedFieldSetEnum[element.relatedFieldSetEnum];
        }
        this.configurationData.sort((a, b) => {
          return isNil(a.relatedFieldSet) ? 1 : a.relatedFieldSet.localeCompare(b.relatedFieldSet);
        });
        this.configurationData = this.configurationData.filter(
          (config) => config.relatedFieldSetEnum != null && config.relatedFieldSetEnum.includes('COMPANY'),
        );
        this.applyDealFieldTranslations(element);
      });
      this.updateRowGroupMetaData();
    });
  }

  getAboutDealConfigurationParameters() {
    this.parameterService.getAboutCompanyConfigurationParameters().subscribe((res) => {
      console.log(res);
      let values = res.environmentFields;
      let envList: EnvironmentFields[] = values.filter((response) => response.environment != 'ERP');
      this.cols = envList;
      this.colspan1 = this.cols.length + 1;
      let overviewFieldsConfigurations: any[] = [];

      res.overviewFieldsConfiguration.map((overviewField) => {
        let envFieldConf = overviewField;
        // console.log("fieldsss "+JSON.stringify(overviewField));

        if (
          !isNil(envFieldConf.mandatoryFieldsEnum) &&
          !envFieldConf.mandatoryFieldsEnum.includes('Custom') &&
          !envFieldConf.mandatoryFieldsEnum.includes('DYNAMIC')
        ) {
          let fieldset = this.overviewFieldsUtilService.getRelatedFieldSetByKey(envFieldConf.mandatoryFieldsEnum);
          overviewField.relatedFieldSetEnum = fieldset;
          let fieldInfos = this.overviewFieldsUtilService.getOverviewFieldInformationByKey(
            envFieldConf.mandatoryFieldsEnum,
          );

          envFieldConf.labelKey = fieldInfos.labelKey;
          envFieldConf.visibilityKey = fieldInfos.visibilityKey;
        }
        if (overviewField.relatedFieldSetEnum == 'MAIN_TERMS') {
          if (overviewField.mandatoryFieldsEnum.startsWith('AboutDeal')) {
            overviewField.relatedFieldSetEnum = 'DEAL_MAIN_TERMS';
            overviewField.relatedFieldSet = 'Main terms';
          } else if (overviewField.mandatoryFieldsEnum.startsWith('AboutCompany')) {
            overviewField.relatedFieldSetEnum = 'COMPANY_MAIN_TERMS';
          }
        }
        let envMap = new Map<string, any>();
        envMap = new Map(Object.entries(overviewField.fieldConfigurationByEnv));
        envList.map((env) => {
          if (!envMap.has(String(env.id))) {
            let overviewEnvConfig: any;
            overviewEnvConfig.status = status;
            envMap.set(String(env.id), overviewEnvConfig);
            overviewField.environmentConfigurationList.push(overviewEnvConfig);
          }
        });
        // /** ** */
        overviewField.fieldConfigurationByEnv = envMap;
        overviewField.dataMap = envMap;
        overviewFieldsConfigurations.push(overviewField);
      });
      overviewFieldsConfigurations.sort((a, b) => {
        return isNil(a.relatedFieldSetEnum) ? 1 : a.relatedFieldSetEnum.localeCompare(b.relatedFieldSetEnum);
      });
      this.overviewFieldsData = overviewFieldsConfigurations;
      this.configurationData = overviewFieldsConfigurations;

      this.configurationData.forEach((element) => {
        if (element.customField) {
          element.relatedFieldSet = element.relatedCustomFieldsetName;
        } else {
          element.relatedFieldSet = OverviewFieldRelatedFieldSetEnum[element.relatedFieldSetEnum];
          if (element.relatedFieldSetEnum == 'DEAL_MAIN_TERMS') element.relatedFieldSet = 'Main terms';
        }
        this.configurationData.sort((a, b) => {
          return isNil(a.relatedFieldSet) ? 1 : a.relatedFieldSet.localeCompare(b.relatedFieldSet);
        });
        this.configurationData = this.configurationData.filter(
          (config) => config.relatedFieldSetEnum != null && config.relatedFieldSetEnum.includes('DEAL'),
        );
        this.applyDealFieldTranslations(element);
      });

      this.updateRowGroupMetaData();
    });
  }

  viewHistory() {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    let entity;
    let entityName;
    let isOverview;
    let customWorkflowId;
    switch (this.overview.type) {
      case this.ConfigurationType.OVERVIEW:
        customWorkflowId = this.data.customWorkflowId;
        entity = this.overviewFieldsData[0];
        entityName = EntityAuditEnum.OVERVIEW_FIELDS;
        isOverview = true;
        // entity= { ...this.data, id: this.data.customWorkflowId};
        // entityName=EntityAuditEnum.CUSTOM_WORKFLOW;
        break;
      case this.ConfigurationType.CASHFLOW:
        entity = this.cashflowFieldsData[0];
        entityName = EntityAuditEnum.CASHFLOW_FIELD;
        isOverview = false;
        break;
      default:
    }
    const data = {
      entity,
      customWorkflowId,
      entityName,
      isOverview,
      overview: this.overview,
    };
    console.log('DATA', data);
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  getCashflowConfigurations() {
    this.getCashflowParametersConfiguration().subscribe((res) => {
      let investmentTypes: InvestmentCashflowType[] = res.investementCashflowTypeDtos;
      this.cols = investmentTypes;
      let cashflowFieldsConfigurations: CashflowFieldsConfiguration[] =  res.cashflowFieldsConfiguration;

      cashflowFieldsConfigurations.map((cashflowField) => {
        let investmentTypeMap = new Map<string, CashflowParametersConfiguration>();
        investmentTypeMap = new Map(Object.entries(cashflowField.transactionNatureByParameter));
        investmentTypes.map((invType) => {
          if (!investmentTypeMap.has(String(invType.id))) {
            let cashflowParameter: CashflowParametersConfiguration = new CashflowParametersConfiguration();
            cashflowParameter.transactionNature = invType;
            investmentTypeMap.set(String(invType.id), cashflowParameter);
            cashflowField.transactionNatureParameters.push(cashflowParameter);
          }
        });
        cashflowField.transactionNatureByParameter = investmentTypeMap;
        cashflowField.dataMap = investmentTypeMap;
      });
      this.cashflowFieldsData = cashflowFieldsConfigurations;
      this.configurationData = cashflowFieldsConfigurations;
    });
  }

  getPositionConfigurations() {
    this.getPositionParametersConfiguration().subscribe((res) => {
      let positionFields: any[] = res.positionFields;
      let positionFieldsTransactionConfigs: PositionFieldsTransactionConfig[] = res.positionFieldsTransactionConfigDtos;
      let poitionFieldsConfigurations: PositionFieldsConfiguration[] = [];
      poitionFieldsConfigurations = this.transformTransactionConfigToPositionFieldsConfiguration(
        positionFieldsTransactionConfigs,
      );
      this.cols = positionFields;
      this.configurationData = poitionFieldsConfigurations;
      this.updatePositionRowGroupMetadata();
    });
  }

  addCashflowField() {
    const windowConfig = this.windowConfigService.createConfig(PROPERTIES_WINDOWS, 'add');
    let data: any = { instrumentType: this.instrumentType, configurationData: this.configurationData };
    this.windowService.openWindow(AddCashflowFieldLinkComponent, data, windowConfig).then((window) => {
      window.onDataChange.subscribe((res) => {
        let newPositionConfig: PositionFieldsConfiguration = res;
        this.addNewPositionConfig(this.configurationData, newPositionConfig);
        this.updatePositionRowGroupMetadata();
        this.isPositionConfigUpdated = true;
      });
    });
  }

  addNewPositionConfig(
    positionFieldsConfigurations: PositionFieldsConfiguration[],
    newPositionConfig: PositionFieldsConfiguration,
  ): void {
    // Find the lastIndex index where transactionNature.id matches
    const lastIndex = positionFieldsConfigurations
      .map((config, index) => ({ config, index }))
      .filter(
        ({ config }) =>
          config.transactionNature && config.transactionNature.id === newPositionConfig.transactionNature.id,
      )
      .map(({ index }) => index)
      .pop();
    if (lastIndex !== -1) {
      positionFieldsConfigurations.splice(lastIndex + 1, 0, newPositionConfig);
    } else {
      positionFieldsConfigurations.push(newPositionConfig);
    }
  }

  transformTransactionConfigToPositionFieldsConfiguration(
    positionFieldsTransactionConfigs: PositionFieldsTransactionConfig[],
  ): PositionFieldsConfiguration[] {
    let poitionFieldsConfigurations: PositionFieldsConfiguration[] = [];
    positionFieldsTransactionConfigs.forEach((config) => {
      // Group links by their cashflowField
      const groupedByCashflowField = new Map<string, CashflowPositionFieldsLink[]>();
      config.cashflowPositionFieldsLinks.forEach((link: CashflowPositionFieldsLink) => {
        const key = link.cashflowField.label; // Use label as a key for grouping
        if (!groupedByCashflowField.has(key)) {
          groupedByCashflowField.set(key, []);
        }
        groupedByCashflowField.get(key)!.push(link);
      });
      // Create a PositionFieldsConfiguration for each unique cashflowField
      groupedByCashflowField.forEach((links, _) => {
        const poitionConfig = new PositionFieldsConfiguration();
        // Map positionFieldsTransactionConfig id
        poitionConfig.transactionId = config.id;
        // Map transactionNature
        poitionConfig.transactionNature = config.transactionNature;
        // Set cashflowField using the first link (all links share the same cashflowField in the group)
        poitionConfig.cashflowField = links[0].cashflowField;
        // Collect all positionFieldsLinks for this cashflowField group
        poitionConfig.positionFieldsLinks = links.map((link) => {
          const positionLink = new PositionFieldLink();
          positionLink.cashflowLinkId = link.id;
          positionLink.positionField = link.positionField;
          positionLink.positionLinkTypeEnum = link.positionLinkTypeEnum;
          positionLink.positionFormulaEnum = link.positionFormulaEnum;
          return positionLink;
        });
        poitionFieldsConfigurations.push(poitionConfig);
      });
    });
    return poitionFieldsConfigurations;
  }

  transformPositionFieldsConfigurationToTransactionConfig(
    positionFieldsConfiguration: PositionFieldsConfiguration[],
  ): PositionFieldsTransactionConfig[] {
    const transactionConfigMap = new Map<string, PositionFieldsTransactionConfig>();
    positionFieldsConfiguration.forEach((poitionConfig) => {
      const key = JSON.stringify(poitionConfig.transactionNature); // Use transactionNature as a grouping key
      // Get or create a PositionFieldsTransactionConfig for the current transactionNature
      if (!transactionConfigMap.has(key)) {
        const newTransactionConfig = new PositionFieldsTransactionConfig();
        newTransactionConfig.id = poitionConfig.transactionId;
        newTransactionConfig.transactionNature = poitionConfig.transactionNature;
        newTransactionConfig.cashflowPositionFieldsLinks = [];
        transactionConfigMap.set(key, newTransactionConfig);
      }
      const transactionConfig = transactionConfigMap.get(key)!;
      // Map positionFieldsLinks back to CashflowPositionFieldsLink
      poitionConfig.positionFieldsLinks.forEach((positionLink: PositionFieldLink) => {
        const cashflowLink = new CashflowPositionFieldsLink();
        cashflowLink.id = positionLink.cashflowLinkId;
        cashflowLink.cashflowField = poitionConfig.cashflowField;
        cashflowLink.positionField = positionLink.positionField;
        cashflowLink.positionLinkTypeEnum = positionLink.positionLinkTypeEnum;
        cashflowLink.positionFormulaEnum = positionLink.positionFormulaEnum;
        transactionConfig.cashflowPositionFieldsLinks.push(cashflowLink);
      });
    });
    return Array.from(transactionConfigMap.values());
  }

  getCashflowParametersConfiguration(): Observable<any> {
    if (isNil(this.data.revisionId)) {
      return this.parameterService.getCashflowParametersConfigurationByInstrumentType(this.instrumentType);
    }
    return this.parameterService.getCashflowParametersConfigurationByInstrumentTypeAtSpecificRevision(
      this.data.revisionId,
      this.instrumentType,
    );
  }

  filterPositionLinksByType(positionLinks: PositionFieldLink[], positionField: any, type: string): number {
    return positionLinks.filter(
      (link) => link.positionField?.label == positionField.label && link.positionLinkTypeEnum === type,
    ).length;
  }

  getFormulaTooltip(positionFieldsConfig: PositionFieldsConfiguration, positionField: any): string {
    let positionLink = this.getPositionLink(positionFieldsConfig.positionFieldsLinks, positionField);
    if (positionLink != null && positionLink.positionFormulaEnum != null) {
      return PositionFormulaEnumMap.PositionFormulaEnumMap[positionLink.positionFormulaEnum] || '';
    }
    return '';
  }

  changePositionLink(positionFieldsConfig: PositionFieldsConfiguration, positionField: any, type: string) {
    let positionLinks: PositionFieldLink[] = positionFieldsConfig.positionFieldsLinks;
    // Get positionLink if exists or initialize a new one
    let positionLink = positionLinks.find(
      (link: PositionFieldLink) => link.positionField && link.positionField.label === positionField.label,
    );
    if (!positionLink) {
      positionLink = new PositionFieldLink();
      positionLink.positionField = positionField;
      positionLinks.push(positionLink);
    }
    // Change linkTypeEnum to button type or null on second click
    if (type === 'ADD') {
      positionLink.positionLinkTypeEnum =
        positionLink.positionLinkTypeEnum === PositionLinkTypeEnum.ADD ? null : PositionLinkTypeEnum.ADD;
    } else if (type === 'REDUCE') {
      positionLink.positionLinkTypeEnum =
        positionLink.positionLinkTypeEnum === PositionLinkTypeEnum.REDUCE ? null : PositionLinkTypeEnum.REDUCE;
    }
    this.isPositionConfigUpdated = true;
  }

  getPositionLink(positionLinks: PositionFieldLink[], positionField: any): PositionFieldLink {
    if (positionLinks != null && positionLinks.length > 0) {
      return positionLinks.find(
        (link: PositionFieldLink) => link.positionField && link.positionField.label === positionField.label,
      );
    }
    return null;
  }

  getPositionParametersConfiguration(): Observable<any> {
    return this.parameterService.getPositionParametersConfigurationByInstrumentType(this.instrumentType);
  }

  onChange(rowdata: any, col: any, type: string) {

    rowdata.dataMap.get(String(col.id))[type] = !rowdata.dataMap.get(String(col.id))[type];
    type == 'displayed'
      ? !rowdata.dataMap.get(String(col.id))['displayed']
        ? (rowdata.dataMap.get(String(col.id))['mandatory'] = false)
        : noop
      : noop;
  }

  save() {
    switch (this.overview.type) {
      case this.ConfigurationType.OVERVIEW:
        this.saveOverviewConfiguration();
        break;
      case this.ConfigurationType.CASHFLOW:
        this.saveCashflowConfiguration();
        break;
      case this.ConfigurationType.POSITION:
        this.savePositionConfiguration();
        break;
      case this.ConfigurationType.ABOUT_COMPANY:
        this.saveAboutCompanyConfiguration();
        break;
      case this.ConfigurationType.ABOUT_DEAL:
        this.saveAboutCompanyConfiguration();
        break;
      default:
    }
    // this.data.isOverview ? this.saveOverviewConfiguration() : this.saveCashflowConfiguration();
  }

  saveCashflowConfiguration() {
    this.configurationData.map((cashflowConf) => {
      cashflowConf.transactionNatureParameters = [];
      cashflowConf.dataMap.forEach((v, k) => {
        cashflowConf.transactionNatureParameters.push(v);
      });
    });
    this.parameterService.saveCashflowParametersConfiguration(this.configurationData).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Cashflow configuration saved',
        'Success',
      );
      this.getCashflowConfigurations();
    });
  }

  savePositionConfiguration() {
    if (this.isPositionConfigUpdated) {
      let positionFieldsTransactionConfigs: PositionFieldsTransactionConfig[] =
        this.transformPositionFieldsConfigurationToTransactionConfig(this.configurationData);
      this.parameterService.savePositionParametersConfiguration(positionFieldsTransactionConfigs).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Position configuration saved',
          'Success',
        );
        this.isPositionConfigUpdated = false;
        this.getPositionConfigurations();
      });
    } else {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Position configuration saved',
        'Success',
      );
    }
  }

  saveOverviewConfiguration() {
    this.configurationData.map((conf) => {
      conf.overviewStatusConfigurationList = [];
      conf.dataMap.forEach((v, k) => {
        conf.overviewStatusConfigurationList.push(v);
      });
    });
    this.parameterService.saveOverviewConfiguration(this.configurationData).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Overview configuration saved',
        'Success',
      );
      this.getOverviewConfigurations(this.currentWorkflowDefinitionId, this.data.revisionId);
    });
  }
  saveAboutCompanyConfiguration() {
    this.configurationData.map((conf) => {
      conf.environmentConfigurationList = [];
      conf.dataMap.forEach((v, k) => {
        conf.environmentConfigurationList.push(v);
      });
    });
    this.parameterService.saveAboutCompanyConfiguration(this.configurationData).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'About Company configuration saved',
        'Success',
      );
      // this.getOverviewConfigurations(this.currentWorkflowDefinitionId);
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  applyDealFieldTranslations(element: any) {
    if (this.featureToggleService.isApplicable('COMPANY_DEAL_HEADERS_MODE.IANDP')) {
      if (['IC_APPROVAL', 'DEAL_IC_APPROVAL'].includes(element.relatedFieldSetEnum))
        this.translateService
          .get('DEAL.IC_APPROVAL_HEADER')
          .subscribe((translated) => (element.relatedFieldSet = translated));
      if ('DEAL_KEY_FIGURES' == element.relatedFieldSetEnum)
        this.translateService.get('DEAL.COMPANYSIZE').subscribe((translated) => (element.relatedFieldSet = translated));
      if (element.mandatoryFieldsEnum == 'AboutDeal_currency') element.displayedLabel = 'Deal Currency';
    }
  }
}
