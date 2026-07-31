import { Component, ElementRef, EventEmitter, OnInit, Output, Renderer2 } from '@angular/core';
import { MessageService, TreeNode } from 'primeng/api';
import { ParametersService } from '../../services/parameters.service';
import { ConfigurationTree } from '../../models/configuration-tree';
import moment from 'moment';
import { isNil, isUndefined } from 'lodash';
import { ConfirmationDialogService, WindowService, WindowConfigService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { LeafNodes } from '../../models/leaf-nodes';
import { BehaviorSubject, noop, of } from 'rxjs';
import { ParameterTreeMap } from '../../models/parameter-tree-map';
import { EditNodeComponent } from '../edit-node/edit-node.component';
import { ADD_PARAMETER_CONFIG } from '../../parameter-config';
import { TranslateService } from '@ngx-translate/core';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { MeetingCategory } from 'src/app/pipeline/models/meeting-category';
import { InvestmentCashflowType } from '../../models/investment-cashflow-type';
import { DefaultValueComponent } from '../default-value/default-value.component';
import { DefaultParameterConfiguration } from '../../models/default-parameter-config';
import { debounceTime, switchMap, tap } from 'rxjs/operators';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { InvestmentType } from '../../models/investment-type';
import { L } from '@angular/cdk/keycodes';
import cloneDeep from 'lodash/cloneDeep';
import { LanguageService, LARGE } from 'utils-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { InvestorCashflowType } from 'src/app/capital-calls-distributions/models/investor-cashflow-type';
import { ActivityService } from 'src/app/crm-activity/services/activity.service';
import { UsersService } from 'src/app/user-management/services/users.services';
import { OverlayPanel } from 'primeng/overlaypanel';
import { parse } from 'mathjs';

@Component({
  selector: 'app-parameter-new',
  templateUrl: './parameter-new.component.html',
  styleUrls: ['./parameter-new.component.css'],
})
export class ParameterNewComponent implements OnInit {
  authorizedDropRow: number = -1;
  aux: any = [];
  attributesMap: Map<string, string>;
  nodeNameToDtoName: Map<string, string>;
  treeLabelToNodeName: Map<string, string>;
  nodeLabelToDtoDeletedProperty: Map<string, string>;
  configurationTree: ConfigurationTree;
  nodeNameToConversionMethod: Map<string, any>;
  nodeNameToTreeCreationMethod: Map<string, any>;
  readOnlyNodes = [
    'ContactNationality',
    'NatureOfInvestment',
    'ProjectSector',
    'Activity',
    'BenefitName',
    'RegionalDevelopmentGrantType',
    'EconomicPerformanceGrantType',
    'EconomicPerformanceGrantCategory',
    'EconomicPerformanceGrantCompanyType',
    'PrioritySectorsGrantCategory',
    'EconomicSectorsGrantCategory',
    'NationalInterestProjectGrantCategory',
    'SustainableDevelopmentGrantCategory',
  ];
  editOnlyNodes = ['InvestmentRate'];
  readOnlyLabelAttributeByNodesName: Map<string, string[]> = new Map([
    ['OtherCompanyType', ['SICAR', 'Other', 'Investment Fund', 'Management Company', 'Unspecified Type']],
    ['DealCompanyType', ['Management Company', 'Investment Fund', 'Direct Investment Company']],
  ]);

  mapType: Map<string, string> = new Map([
    ['Currency List', EntityAuditEnum.CURRENCY_PARAMETER],
    ['Forex Rates', EntityAuditEnum.FOREX],
    ['Meeting Type', EntityAuditEnum.MEETING_CATEGORY],
    ['Company key dates', EntityAuditEnum.KEY_DATE],
    ['Investment Cashflow Type', EntityAuditEnum.CASHFLOW_TYPE],
    ['Ic Approval Instrument Type', EntityAuditEnum.INSTRUMENT_TYPE],
    ['Investor Cashflow Type', EntityAuditEnum.Investor_Cashflow_TYPE],
    ['Document Category', EntityAuditEnum.DOCUMENT_CATEGORY],
    ['General', EntityAuditEnum.REGION],
    ['Regions', EntityAuditEnum.SUB_REGION],
    ['Country', EntityAuditEnum.COUNTRY],
    ['Offices', EntityAuditEnum.OFFICE],
    ['Sector', EntityAuditEnum.SECTOR],
    ['Group Industry', EntityAuditEnum.GROUP_INDUSTRY],
    ['Industry', EntityAuditEnum.INDUSTRY],
    ['SubIndustry', EntityAuditEnum.SUB_INDUSTRY],
    ['Payable Type', EntityAuditEnum.PAYABLE_TYPE],
    ['Receivable Type', EntityAuditEnum.RECEIVABLE_TYPE],
    ['Financial Type', EntityAuditEnum.FINANCIAL_TYPE],
  ]);

  db_currencies: any[];
  documentsCategories: any;
  referenceNameChecked: string;
  blockedSpinner: boolean;

  nodes: LeafNodes;
  nodesLabelList: string[];
  parentNode: any;

  filter: string = '';
  currentUser: any;
  treeStructure: any[];
  treeStructureMap: Map<string, string[]>;
  fieldsConfigurations: any[] = [];
  defaultParameterConfigurations: DefaultParameterConfiguration[] = [];
  filterChangeSubject: BehaviorSubject<any> = new BehaviorSubject<any>({});
  parameters: ConfigurationTree = new ConfigurationTree();
  scopeCols: any[];
  parameterCols: any[];
  selectedScope: any;
  selectedParameter: any;
  @Output() closeEvent = new EventEmitter();

  selectedScopeIndex: number = 0;
  selectedParameterIndex: number = 0;
  numberOfOpenedEditOrAddWindows: number = 0;
  parametersWithDefaultValue = [
    'Activity type',
    'Other Company Type',
    'Fund Status',
    'Deal Type',
    'Deal Source Type',
    'Fees Classification',
    'Fee subtype',
    'CoInvestor Instrument',
    'Investment Cashflow Type',
    'Investor Cashflow Type',
    'Cashflow Stage',
    'Cashflow Field',
    'Alert Type',
    'Receivable Type',
    'Payable Type',
    'Shareholding Type',
    'Committee Meeting Type',
    'Committee Location',
    'Committee Decision',
    'Deal type',
    'Esg standard Performance',
    'Severity ESG Ap',
    'Action Status',
    'Incident Severity',
    'Enhancement Type',
    'Incident Type',
    'Responsible',
    'Quarter progress',
    'Vehicle Type',
    'Investor category',
    'Fund Type',
    'Legal Form',
    'Closing Type',
    'FundRaising Status',
    'Valuation Methods',
    'Event Type',
    'Fund Meeting Type',
    'Currency List',
    'Position',
    'Category',
    'Scenarios',
    'Category',
    'USER_MANAGER.SUBSIDIARY',
  ];
  responseIconList = {
    null: 'pi pi-ban response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  responseClassMap = {
    null: 'question',
    YES: 'check',
    NO: 'times',
    ONGOING: 'refresh',
    N_A: 'ban',
  };
  value = { response: 'null' };

  constructor(
    private parametersService: ParametersService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedService: SharedAuditService,
    private userService: UsersService,
    private windowService: WindowService,
    private activityService: ActivityService,
    private windowConfigService: WindowConfigService,
    private translate: TranslateService,
    public featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    private languageService: LanguageService,
  ) {
    //super(sharedService);
    this.treeStructure = [];
    this.nodes = new LeafNodes();
    this.nodesLabelList = Object.getOwnPropertyNames(this.nodes);
    this.configurationTree = new ConfigurationTree();
    this.documentsCategories = {
      label: 'Documents Categories',
      expanded: true,
      data: true,
      children: [],
    };
    this.attributesMap = ParameterTreeMap.LABELPROPERTYMAP;
    this.nodeLabelToDtoDeletedProperty = ParameterTreeMap.NODELABELTODTODELETEDPROPERTY;
    this.nodeNameToDtoName = ParameterTreeMap.CONFIGNAME;
    this.treeLabelToNodeName = ParameterTreeMap.TREELABELTONODENAME();
    this.treeStructureMap = ParameterTreeMap.TREESTRUCTUREMAP();
  }

  createTreeStructure() {
    let keys = Object.getOwnPropertyNames(this.treeStructureMap);
    this.treeStructure = [];
    keys.map((key) => {
      if (this.featureToggleService.isEnabledParameter(key)) {
        let parent: TreeNode = {
          label: this.translateWord(key),
          data: { entity: { sortRank: 1 }, label: this.translateWord(key), labelKey: key },
          children: [],
        };
        let childrenLabelList = this.treeStructureMap[key];
        //Can be used to manage parameters visibility using the section "parameters" in config.json
        childrenLabelList.map((childLabel) => {
          if (this.featureToggleService.isEnabledParameter(this.treeLabelToNodeName[childLabel])) {
            let child: TreeNode = {
              label: this.translateWord(childLabel),
              data: {
                entity: { sortRank: 1 },
                label: this.translateWord(childLabel),
                data: true,
                labelKey: childLabel,
              },
              expandedIcon: 'fa fa-region-open',
              collapsedIcon: 'fa fa-region',
              children: [],
            };
            child.data.addable = !(
              childLabel == 'Reference Currency' ||
              childLabel == 'Currency Configuration' ||
              childLabel == 'Investment Rate' ||
              childLabel == 'Maximum Number of Working Hours per day'
            );
            child.data.hasDefaultValue = childLabel == 'CONTACTS.ADD_ACTIVITY_TYPE';
            let nodeName = this.treeLabelToNodeName[childLabel];
            child.children = this.nodes[nodeName];
            parent.children.push(child);
          }
        });
        this.treeStructure.push(parent);
      }
    });
  }

  async ngOnInit() {
    if (this.featureToggleService.isApplicable('GRANTS_ACTIVE.YES')) {
      this.readOnlyNodes.push('CompanyLegalForm');
      if (this.readOnlyLabelAttributeByNodesName.has('ContactJob')) {
        this.readOnlyLabelAttributeByNodesName.get('ContactJob')?.push('Promoteur');
      } else {
        this.readOnlyLabelAttributeByNodesName.set('ContactJob', ['Promoteur']);
      }
    }
    this.scopeCols = [{ field: 'scope', header: 'Scope' }];
    this.parameterCols = [{ field: 'parameter', header: 'Parameter identifier' }];
    this.filterChangeSubject
      .pipe(
        switchMap(() => of(this.filterChangeSubject.getValue())),
        tap(() => this.search()),
      )
      .subscribe();
    this.initializeCreationTreeMap();
    this.initializeConversionConfigMap();
    await this.createFinalTree();
    this.selectedScope = this.treeStructure[0];
    this.selectedParameter = this.selectedScope.children[0];
    this.selectDefaultActivity();
    console.log(this.treeStructure);
  }

  selectDefaultActivity() {
    this.treeStructure.forEach((treeChild) => {
      treeChild.children.forEach((branchChild) => {
        if (this.parametersWithDefaultValue.includes(branchChild.label)) {
          branchChild.children.forEach((child) => {
            const isReceivableOrPayableType = ['Receivable Type', 'Payable Type'].includes(branchChild.label);
            const isCurrency = branchChild.label == 'Currency List';
            const hasDefaultValue = isReceivableOrPayableType
              ? child.data.entity.type.defaultValue
              : isCurrency
              ? child.data.entity.defaultCurrency
              : child.data.entity.defaultValue;

            child.data.defaultOption = { response: hasDefaultValue ? 'YES' : 'null' };
          });
        }
      });
    });
  }

  globalSearch() {
    this.filterChangeSubject.next(this.filter);
  }

  onScopeSelect(event) {
    this.selectedScopeIndex = this.treeStructure.findIndex((scope) => scope == event.data);
    this.selectedParameterIndex = 0;
    this.selectedParameter = this.selectedScope.children[0];
  }

  onParameterSelect(event) {
    this.selectedParameterIndex = this.treeStructure[this.selectedScopeIndex].children.findIndex(
      (param) => param == event.data,
    );
    console.log(event);
    console.log(this.selectedParameter);
  }

  initializeCreationTreeMap() {
    this.nodeNameToTreeCreationMethod = new Map([
      ['DatesTree', this.createDateTree],
      ['Regions', this.createLocationsTree],
      ['Sectors', this.createSectorsTree],
      ['OtherParameter', this.createTreeWithValue],
      ['ReferencesCurrencies', this.createReferencesCurrenciesTree],
      ['CurrencyConfig', this.createCurrencyConfigTree],
      ['DocumentsCategorie', this.createDocumentsTree],
      ['WorkCategory', this.createWorkCategoriesTree],
      ['MeetingType', this.createMeetingTypeTree],
      ['IcApprovalInstrumentType', this.createICApprovalInstrumentTypesTree],
      ['PayableType', this.createPayableTypeTree],
      ['ReceivableType', this.createPayableTypeTree],
      ['MaximumNumberOfWorkingHoursPerDay', this.createTimesheetConfig],
      ['ProjectRegions', this.createProjectLocationsTree],
    ]);
  }

  initializeConversionConfigMap() {
    this.nodeNameToConversionMethod = new Map([
      ['DatesTree', this.setTreeForex],
      ['Regions', this.setTreeRegions],
      ['Sectors', this.setTreeSectors],
      ['CurrencyConfig', this.setCurrencyConfigFromNode],
      ['DocumentsCategorie', this.documentSaveAdapter],
      ['WorkCategory', this.workCategoriesSaveAdapter],
      ['OtherParameter', this.getParametersFromNode],
      ['MeetingType', this.getMeetingTypesFromNode],
      ['IcApprovalInstrumentType', this.getICApprovalTypesFromNode],
      ['MaximumNumberOfWorkingHoursPerDay', this.getTimesheetConfig],
      ['ProjectRegions', this.setProjectRegionsTree],
    ]);
  }

  getDataFromNode(nodeName) {
    let data = this.nodes[nodeName];
    // if (this.featureToggleService.isEnabledParameter(nodeName))
    return (
      isUndefined(this.nodeNameToConversionMethod.get(nodeName))
        ? this.nodeNameToConversionMethod.get('OtherParameter')
        : this.nodeNameToConversionMethod.get(nodeName)
    )(data);
  }

  getConfigurationTree() {
    const data = this.parametersService.getConfigurationTree().toPromise();
    return data.then();
  }

  async createAndFillNodesWithData(res?) {
    let configurationTree = isNil(res) ? await this.getConfigurationTree() : res;

    this.parameters = configurationTree;
    this.db_currencies = configurationTree.currencyTreeDto.currencies;

    this.nodes = new LeafNodes();
    this.nodesLabelList.map((nodeName) => {
      let nodeData =
        configurationTree[this.nodeNameToDtoName[nodeName].dto][this.nodeNameToDtoName[nodeName].attribute];
      console.log(nodeName);
      if (isUndefined(this.nodeNameToTreeCreationMethod.get(nodeName))) {
        this.nodes[nodeName] = this.nodeNameToTreeCreationMethod.get('OtherParameter')(nodeData, nodeName);
      } else {
        this.nodes[nodeName] = this.nodeNameToTreeCreationMethod.get(nodeName)(nodeData, nodeName);
      }
    });
  }

  convertTreeToDto() {
    this.nodesLabelList.map((nodeName) => {
      // if (this.featureToggleService.isEnabledParameter(nodeName)) {
      if (nodeName != 'ReferencesCurrencies') {
        this.configurationTree[this.nodeNameToDtoName[nodeName].dto][this.nodeNameToDtoName[nodeName].attribute] =
          this.getDataFromNode(nodeName);
        //}
      }
    });
    if (this.referenceNameChecked != null) {
      this.configurationTree.currencyTreeDto.currencies.map((curr) => {
        curr.reference = curr.name == this.referenceNameChecked;
      });
    }
  }

  validForexRates() {
    let duplicateDate = false;
    let nullDate = false;
    let nullRate = false;
    let dateSet: Set<number> = new Set();
    let currencyLabel = '';
    if (this.languageService.lang == 'en') {
      currencyLabel = 'Currency';
    } else {
      currencyLabel = 'Devise';
    }
    let currencyNode = this.treeStructure.find((item) => item.label === currencyLabel);
    let forexRates = currencyNode.children.find((item) => item.label === 'Forex Rates');
    forexRates.children.forEach((node) => {
      let date: Date = node.data.entity.date != null ? new Date(node.data.entity.date) : null;
      if (node.children?.map((rate) => rate.data.entity.rate).findIndex((rate) => rate == null) != -1) {
        nullRate = true;
      }
      if (date != null) {
        dateSet.add(date.getTime());
      } else {
        nullDate = true;
      }
    });
    if (dateSet.size < this.treeStructure[14].children[2].children.length) {
      duplicateDate = true;
    }

    if (nullDate) {
      this.translateService
        .get('PARAMETERS.NULL_FOREX_DATE')
        .subscribe((msg) =>
          this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, msg, 'Forex Rates'),
        );
      return false;
    }
    if (duplicateDate) {
      this.translateService
        .get('PARAMETERS.DUPLICATE_FOREX_DATE')
        .subscribe((msg) =>
          this.globalMessageService.customNotificationPopupGenerator(NotificationStatusEnum.Error, msg, 'Forex Rates'),
        );
      return false;
    }
    if (nullRate) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'you must specify forex rate for all currencies',
        'Forex Rates',
      );
      return false;
    }

    return true;
  }

  saveNewTreeStructure() {
    if (!this.validForexRates()) {
      return;
    }
    this.blockedSpinner = true;
    this.convertTreeToDto();
    this.configurationTree.fieldsConfigurations = [...this.fieldsConfigurations];
    this.configurationTree.defaultParameterConfigurations = [...this.defaultParameterConfigurations];
    this.parametersService.saveConfigurationTree(this.configurationTree).subscribe(async (res) => {
      this.blockedSpinner = false;
      await this.createFinalTree(res);
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Parameters saved successfully',
        'Success',
      );
      this.closeWindow();
    });
  }

  closeWindow() {
    this.closeEvent.emit('close');
  }

  async createFinalTree(data?: ConfigurationTree) {
    this.configurationTree = new ConfigurationTree();
    await this.createAndFillNodesWithData(data);
    this.createTreeStructure();
  }

  documentSaveAdapter = (tree): any => {
    let ans: any[] = [];
    let i: number = 1;
    tree.map((node) => {
      let obj: any = {
        name: node.data.label,
        folders: [],
        active: true,
        sortRank: i,
      };
      if (node.data.entity.id != undefined) {
        obj.id = node.data.entity.id;
      }
      obj.active = true;
      obj.folders = this.childrenToFolders(node.children);
      ans.push(obj);
      i += 1;
    });
    return ans;
  };

  childrenToFolders(children: any[]) {
    if (children.length == 0) return children;

    let folders = [];
    let i: number = 1;
    children.map((node) => {
      let obj: any = {
        name: node.data.label,
        folders: [],
        active: true,
        sortRank: i,
      };
      if (node.data.entity.id != undefined) {
        obj.id = node.data.entity.id;
      }
      obj.folders = this.childrenToFolders(node.children);
      folders.push(obj);
      i += 1;
    });
    return folders;
  }

  getMeetingTypesFromNode = (tree, isChildLevel?: boolean): any => {
    let ans: any[] = [];
    let i: number = 1;
    tree.map((node) => {
      let obj: any;
      if (isChildLevel) {
        obj = {
          label: node.data.label,
          meetingTypes: [],
          active: true,
          sortRank: i,
        };
      } else {
        obj = new MeetingCategory();
        obj = node.data.entity;
        obj.sortRank = i;
      }

      isChildLevel ? (obj.value = node.data.label) : noop();
      if (node.data.entity.id != undefined) {
        obj.id = node.data.entity.id;
      }
      obj.active = true;
      obj.meetingTypes = this.getMeetingTypesFromNode(node.children, true);
      ans.push(obj);
      i += 1;
    });
    return ans;
  };
  createICApprovalInstrumentTypesTree = (data: any): TreeNode[] => {
    let instruments: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((instrument) => {
        let item: TreeNode = {
          data: {
            entity: instrument,
            label: instrument.value,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'value',
          },
          children: [],
        };
        item.data.entity.sortRank = i;
        if (instrument.subInstrumentType.length == 0) {
          item.label = instrument.value;
        } else {
          let parent: TreeNode = item;
          parent.children = [];
          let index: number = 1;
          instrument.subInstrumentType
            .filter((entry) => entry.active == true)
            .map((child) => {
              let childF: TreeNode = {
                data: {
                  entity: child,
                  label: child.value,
                  editable: true,
                  addable: false,
                  deletable: true,
                  labelAttribute: 'value',
                },
              };
              childF.data.entity.sortRank = index;
              item.children.push(childF);
              index++;
            });
        }
        instruments.push(item);
        i += 1;
      });
    return instruments;
  };
  workCategoriesSaveAdapter = (tree): any => {
    let ans: any[] = [];
    let i: number = 1;
    tree.map((node) => {
      let obj: any = {
        label: node.data.label,
        subCategories: [],
        active: true,
        sortRank: i,
      };
      if (node.data.entity.id != undefined) {
        obj.id = node.data.entity.id;
      }
      obj.active = true;
      obj.subCategories = this.childrenToSubCategories(node.children);
      ans.push(obj);
      i += 1;
    });
    return ans;
  };

  childrenToSubCategories(children: any[]) {
    if (children.length == 0) return children;

    let subCategories = [];
    let i: number = 1;
    children.map((node) => {
      let obj: any = {
        label: node.data.label,
        subCategories: [],
        active: true,
        sortRank: i,
      };
      if (node.data.entity.id != undefined) {
        obj.id = node.data.entity.id;
      }
      obj.subCategories = this.childrenToSubCategories(node.children);
      subCategories.push(obj);
      i += 1;
    });
    return subCategories;
  }

  getParametersFromNode = (dataList): any[] => {
    console.log(dataList);
    let results: any[] = [];
    let labelAttribute =
      dataList.length > 0 && dataList[0].parent ? this.getAttributeName(dataList[0].parent.data.label) : '';
    dataList.map((param) => {
      let aux: any = { ...param.data.entity };
      aux[labelAttribute] = param.data.label;
      results.push(aux);
    });
    return results;
  };

  setTreeSectors = (parameters): any[] => {
    let sectors: any[] = [];
    parameters.map((sector) => {
      let sect: any = { ...sector.data.entity };
      sect.groupIdustries = [];
      if (sector.children != undefined) {
        sector.children.map((groupIndstry) => {
          let grpInstr: any = { ...groupIndstry.data.entity };
          grpInstr.industries = [];
          if (groupIndstry.children != undefined) {
            groupIndstry.children.map((industry) => {
              let indstry: any = { ...industry.data.entity };
              indstry.subIdustries = [];
              if (industry.children != undefined) {
                industry.children.map((subindustry) => {
                  let subIndstry: any = { ...subindustry.data.entity };
                  indstry.subIdustries.push(subIndstry);
                });
              }
              grpInstr.industries.push(indstry);
            });
          }
          sect.groupIdustries.push(grpInstr);
        });
      }
      sectors.push(sect);
    });
    return sectors;
  };

  setTreeRegions = (parameters): any[] => {
    let regions: any[] = [];
    parameters.map((region) => {
      let reg: any = { ...region.data.entity };
      reg.subRegions = [];
      if (region.children != undefined) {
        region.children.map((subRegion) => {
          let subReg: any = { ...subRegion.data.entity };
          subReg.countries = [];
          if (subRegion.children != undefined) {
            subRegion.children.map((country) => {
              let cntry: any = { ...country.data.entity };
              cntry.governorates = [];
              if (country.children != undefined) {
                country.children.map((governorate) => {
                  let govr: any = { ...governorate.data.entity };
                  govr.delegations = [];
                  if (governorate.children != undefined) {
                    governorate.children.map((delegation) => {
                      let deleg: any = { ...delegation.data.entity };
                      govr.delegations.push(deleg);
                    });
                  }
                  cntry.governorates.push(govr);
                });
              }
              subReg.countries.push(cntry);
            });
          }
          reg.subRegions.push(subReg);
        });
      }
      regions.push(reg);
    });
    return regions;
  };
  setProjectRegionsTree = (parameters): any[] => {
    console.log(parameters);
    let governorates: any[] = [];
    parameters.map((governorate) => {
      let gov: any = { ...governorate.data.entity };
      gov.delegations = [];
      if (governorate.children != undefined) {
        governorate.children.map((delegation) => {
          let deleg: any = { ...delegation.data.entity };
          gov.delegations.push(deleg);
        });
      }
      governorates.push(gov);
    });
    return governorates;
  };

  getICApprovalTypesFromNode = (parameters): any[] => {
    let instruments: any[] = [];
    parameters.map((instrument) => {
      let inst: any = { ...instrument.data.entity };
      inst.subInstrumentType = [];
      if (instrument.children != undefined) {
        instrument.children.map((subInstrument) => {
          let subIns: any = { ...subInstrument.data.entity };
          inst.subInstrumentType.push(subIns);
        });
      }
      instruments.push(inst);
    });
    return instruments;
  };

  getTimesheetConfig = (parameters): any[] => {
    return parameters[0].data.entity;
  };
  setCurrencyConfigFromNode = (data): any[] => {
    if (!isNil(data[0].data.dealCurrencyConfig)) {
      this.fieldsConfigurations.push(data[0].data.dealCurrencyConfig);
    }
    let config: any;
    config = data[0].data.entity;
    return config;
  };

  setTreeForex = (parameters): any[] => {
    console.log('params >>>>>>>>>>>>>>>', parameters);
    let params: any[] = [];
    let i = 0;
    parameters.map((param) => {
      let aux: any = { ...param.data.entity };
      isUndefined(aux.id) ? (aux.currency = this.nodes.CurrencyConfig[0].data.entity.referenceCurrency) : noop();
      aux.date = param.data.entity.date;
      aux.rates = [];
      param.children.map((child) => {
        aux.rates.push(child.data.entity);
      });
      aux.sortRank = ++i;
      params.push(aux);
    });
    console.log('params >>>>>>>>>>>>>>>', params);
    return params;
  };

  createDateTree = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let i: number = 1;
    data.sort((rate1, rate2) => rate2.date - rate1.date);
    data
      .filter((entry) => entry.active == true)
      .map((forex) => {
        let node: TreeNode = {
          data: {
            entity: forex,
            label: '',
            editable: false,
            addable: false,
            deletable: true,
            date: true,
          },
        };
        node.data.entity.sortRank = i;
        node.label = moment(forex.date).format('L').toString();
        node.data.label = moment(forex.date).format('L').toString();
        node.children = [];
        let j: number = 1;
        forex.rates
          .filter((entry) => entry.active == true)
          .map((rate) => {
            let child: TreeNode = { data: { entity: rate, label: '', editable: true } };
            child.data.entity.sortRank = j;
            child.data.label = `${rate.currency.name} ${rate.rate}`;
            child.label = `${rate.currency.name} ${rate.rate}`;
            node.children.push(child);
            j += 1;
          });
        items.push(node);
        i += 1;
      });
    return items;
  };

  createSectorsTree = (data: any): TreeNode[] => {
    let tree: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((sector) => {
        let parent: TreeNode = {
          data: {
            entity: sector,
            label: sector.name,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'name',
          },
          children: [],
        };
        parent.data.entity.sortRank = i;
        parent.label = sector.name;
        if (sector.groupIdustries.length != 0) {
          parent.children = [];
          let j: number = 1;
          sector.groupIdustries
            .filter((entry) => entry.active == true)
            .map((gpIndus) => {
              let child: TreeNode = {
                data: {
                  entity: gpIndus,
                  label: gpIndus.name,
                  editable: true,
                  addable: true,
                  deletable: true,
                  labelAttribute: 'name',
                },
                children: [],
                type: 'Group Industry',
              };
              child.data.entity.sortRank = j;
              child.label = gpIndus.name;
              if (gpIndus.industries.length != 0) {
                child.children = [];
                let k: number = 1;
                gpIndus.industries
                  .filter((entry) => entry.active == true)
                  .map((indus) => {
                    let c: TreeNode = {
                      data: {
                        entity: indus,
                        label: indus.name,
                        editable: true,
                        addable: true,
                        deletable: true,
                        labelAttribute: 'name',
                      },
                      children: [],
                      type: 'Industry',
                    };
                    c.data.entity.sortRank = k;
                    c.label = indus.name;
                    if (indus.subIdustries.length != 0) {
                      c.children = [];
                      let l: number = 1;
                      indus.subIdustries
                        .filter((entry) => entry.active == true)
                        .map((subIndus) => {
                          let ch: TreeNode = {
                            data: {
                              entity: subIndus,
                              label: subIndus.name,
                              editable: true,
                              addable: false,
                              deletable: true,
                              labelAttribute: 'name',
                            },
                            type: 'SubIndustry',
                          };
                          ch.data.entity.sortRank = l;
                          ch.label = subIndus.name;
                          ch.parent = c;
                          c.children.push(ch);
                          l += 1;
                        });
                    }
                    c.parent = child;
                    child.children.push(c);
                    k += 1;
                  });
              }
              child.parent = parent;
              parent.children.push(child);
              j += 1;
            });
        }
        tree.push(parent);
        i += 1;
      });
    return tree;
  };

  createLocationsTree = (data: any): TreeNode[] => {
    let locations: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((region) => {
        let item: TreeNode = {
          data: {
            entity: region,
            label: region.name,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'name',
          },
          children: [],
        };
        item.data.entity.sortRank = i;
        if (region.subRegions.length == 0) {
          item.label = region.name;
        } else {
          item = this.getChildCountries(region, i);
          item.data.label = region.name;
        }
        locations.push(item);
        i += 1;
      });
    return locations;
  };
  createProjectLocationsTree = (data: any): TreeNode[] => {
    console.log(data);
    let locations: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((governorate) => {
        let item: TreeNode = {
          data: {
            entity: governorate,
            label: governorate.name,
            editable: false,
            addable: true,
            deletable: false,
            labelAttribute: 'name',
          },
          children: [],
        };
        item.data.entity.sortRank = i;
        if (governorate.delegations.length == 0) {
          item.label = governorate.name;
        } else {
          item = this.getProjectChildDelegations(governorate, i);
          item.data.label = governorate.name;
        }
        locations.push(item);
        i += 1;
      });
    return locations;
  };
  hasKeyWithValue(map: Map<string, string[]>, key: string, value: string): boolean {
    console.log(map, key, value);
    return map.has(key) && map.get(key).includes(value);
  }
  createTreeWithValue = (data: any, nodeName: string): TreeNode[] => {
    console.log(data, nodeName);
    let items: TreeNode[] = [];
    let labelAttribute = this.getAttributeName(nodeName);
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((d) => {
        let item: TreeNode;
        if (
          this.hasKeyWithValue(this.readOnlyLabelAttributeByNodesName, nodeName, d[labelAttribute]) ||
          this.readOnlyNodes.includes(nodeName)
        )
          item = {
            data: {
              entity: d,
              label: d[labelAttribute],
              editable: false,
              addable: false,
              hasDefaultValue: false,
              deletable: false,
              labelAttribute,
              nodeName,
            },
          };
        else if (this.editOnlyNodes.includes(nodeName))
          item = {
            data: {
              entity: d,
              label: d[labelAttribute],
              editable: true,
              addable: false,
              hasDefaultValue: false,
              deletable: false,
              labelAttribute,
              nodeName,
            },
          };
        else
          item = {
            data: {
              entity: d,
              label: d[labelAttribute],
              editable: true,
              addable: false,
              hasDefaultValue: false,
              deletable: true,
              labelAttribute,
              nodeName,
            },
          };
        item.data.entity.sortRank = i;
        console.log(item);
        item.label = d[labelAttribute];
        items.push(item);
        i += 1;
      });
    return items;
  };

  createDocumentsTree = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((doc) => {
        let parent: TreeNode = {
          data: {
            entity: doc,
            label: doc.name,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'name',
          },
        };
        parent.data.entity.sortRank = i;
        parent.label = doc.name;
        parent.children = [];
        if (doc.folders.length != 0) {
          parent.children = this.createDocumentsTree(doc.folders);
        }
        items.push(parent);
        i += 1;
      });
    return items;
  };

  createWorkCategoriesTree = (data: any): TreeNode[] => {
    let items: any[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((workCategory) => {
        let parent: TreeNode = {
          data: {
            entity: workCategory,
            label: workCategory.label,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'label',
          },
        };
        parent.data.entity.sortRank = i;
        parent.label = workCategory.label;
        parent.children = [];
        if (workCategory.subCategories.length != 0) {
          parent.children = this.createWorkCategoriesTree(workCategory.subCategories);
        }
        items.push(parent);
        i += 1;
      });
    return items;
  };

  createMeetingTypeTree = (data: any): TreeNode[] => {
    let items: any[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((meetingCategory) => {
        let parent: TreeNode = {
          data: {
            entity: meetingCategory,
            label: isNil(meetingCategory.label) ? meetingCategory.value : meetingCategory.label,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'label',
          },
        };
        parent.data.entity.sortRank = i;
        parent.label = meetingCategory.label;
        parent.children = [];
        if (!isNil(meetingCategory.meetingTypes && meetingCategory.meetingTypes.length != 0)) {
          parent.children = this.createMeetingTypeTree(meetingCategory.meetingTypes);
        }
        items.push(parent);
        i += 1;
      });
    return items;
  };

  createPayableTypeTree = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.type.active == true)
      .map((d) => {
        let item: TreeNode = {
          data: {
            entity: d,
            label: d.type.value,
            editable: true,
            addable: false,
            deletable: true,
            labelAttribute: 'value',
          },
        };
        item.data.entity.sortRank = i;
        item.label = d.type.value;
        items.push(item);
        i += 1;
      });
    return items;
  };

  createReferencesCurrenciesTree = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let i: number = 1;
    data
      .filter((entry) => entry.active == true)
      .map((d) => {
        let item: TreeNode = {
          data: {
            entity: d,
            label: d.name,
            editable: false,
            addable: false,
            deletable: false,
            data: 'reference',
            labelAttribute: 'name',
          },
        };
        item.data.entity.sortRank = i;
        item.label = d.name;
        item.data.reference = d.reference;
        items.push(item);
        i += 1;
      });
    return items;
  };

  createTimesheetConfig = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let item: TreeNode = {
      data: {
        entity: data,
        label: data.value,
        editable: true,
        addable: false,
        deletable: false,
        data: 'timesheetConfig',
        labelAttribute: 'value',
      },
    };
    items.push(item);
    return items;
  };
  createCurrencyConfigTree = (data: any): TreeNode[] => {
    let items: TreeNode[] = [];
    let item: TreeNode = {
      data: {
        entity: data,
        label: 'Configuration',
        editable: true,
        addable: false,
        deletable: false,
      },
    };
    item.data.entity.sortRank = 1;
    item.label = 'Configuration';
    items.push(item);
    return items;
  };

  getChildCountries(region, index: number) {
    let parent: TreeNode = {
      data: {
        entity: region,
        label: '',
        editable: true,
        addable: true,
        deletable: true,
        labelAttribute: 'name',
      },
    };
    parent.children = [];
    parent.data.entity.sortRank = index;
    let i: number = 1;
    region.subRegions
      .filter((entry) => entry.active == true)
      .map((child) => {
        let childF: TreeNode = {
          data: {
            entity: child,
            label: child.name,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'name',
          },
          type: 'SubRegion',
        };
        childF.data.entity.sortRank = i;
        childF.children = [];
        if (child.countries.length == 0) {
          childF.label = child.name;
        } else {
          let j: number = 1;
          child.countries
            .filter((entry) => entry.active == true)
            .map((subCountry) => {
              let aux: TreeNode = {
                data: {
                  entity: subCountry,
                  label: subCountry.name,
                  editable: true,
                  addable: true,
                  deletable: true,
                  labelAttribute: 'name',
                },
                type: 'Country',
              };
              aux.label = subCountry.name;
              aux.children = [];
              aux.parent = childF;
              aux.data.entity.sortRank = j;
              //to add subCountries statment
              if (subCountry.governorates.length == 0) {
                aux.label = subCountry.name;
              } else {
                aux = this.getChildDelegations(subCountry, j);
                aux.data.label = subCountry.name;
              }
              childF.children.push(aux);
              j += 1;
            });
          childF.label = child.name;
        }
        childF.parent = parent;
        parent.children.push(childF);
        i += 1;
      });
    return parent;
  }

  getChildDelegations(country, index: number) {
    let parent: TreeNode = {
      data: {
        entity: country,
        label: '',
        editable: true,
        addable: true,
        deletable: true,
        labelAttribute: 'name',
      },
      type: 'Country',
    };
    parent.children = [];
    parent.data.entity.sortRank = index;
    let i: number = 1;
    country.governorates
      .filter((entry) => entry.active == true)
      .map((governorate) => {
        let childF: TreeNode = {
          data: {
            entity: governorate,
            label: governorate.name,
            editable: true,
            addable: true,
            deletable: true,
            labelAttribute: 'name',
          },
          type: 'Governorate',
        };
        childF.data.entity.sortRank = i;
        childF.children = [];
        if (governorate.delegations.length == 0) {
          childF.label = governorate.name;
        } else {
          let j: number = 1;
          governorate.delegations
            .filter((entry) => entry.active == true)
            .map((delegation) => {
              let aux: TreeNode = {
                data: {
                  entity: delegation,
                  label: delegation.name,
                  editable: true,
                  addable: false,
                  deletable: true,
                  labelAttribute: 'name',
                },
                type: 'Delegation',
              };
              aux.label = delegation.name;
              aux.parent = childF;
              aux.data.entity.sortRank = j;
              childF.children.push(aux);
              j += 1;
            });
          childF.label = governorate.name;
        }
        childF.parent = parent;
        parent.children.push(childF);
        i += 1;
      });
    return parent;
  }

  getProjectChildDelegations(governorate, index: number) {
    let parent: TreeNode = {
      data: {
        entity: governorate,
        label: '',
        editable: false,
        addable: true,
        deletable: false,
        labelAttribute: 'name',
      },
      type: 'Governorate',
    };
    parent.children = [];
    parent.data.entity.sortRank = index;
    let i: number = 1;
    governorate.delegations
      .filter((entry) => entry.active == true)
      .map((delegation) => {
        let childF: TreeNode = {
          data: {
            entity: delegation,
            label: delegation.name,
            editable: false,
            addable: false,
            deletable: false,
            labelAttribute: 'name',
          },
          type: 'Delegation',
        };
        childF.label = delegation.name;
        childF.parent = parent;
        childF.data.entity.sortRank = i;
        i += 1;
        parent.children.push(childF);
        parent.label = governorate.name;
      });

    return parent;
  }

  editNode(node) {
    console.log(node);
    node.level += 1;
    if (node.parent == null) {
      console.log('hi');
      node.parent = this.selectedParameter;
      node.node.parent = this.selectedParameter;
      node.parent.parent = this.selectedScope;
      node.node.parent.parent = this.selectedScope;
    } else if (node.parent.parent == null) {
      node.parent.parent = this.selectedParameter;
      node.node.parent.parent = this.selectedParameter;
    }
    let data = {
      node,
      isEditMode: true,
      currencies: this.db_currencies,
      investmentCashflowTypes: null,
      investorCashflowTypes: null,
      tree: this.treeStructure,
    };
    // let labels = ["Currency Configuration", "Financial Type", "Company key dates", "Meeting Type", "FundRaising Temperature", "Deal Temperature", "Investment Type", "Investor Cashflow Type", "Scenarios", "Completion Indicator", "Ic Approval Instrument Type", "Receivable Type", "Payable Type"];
    let labels = [
      'Currency Configuration',
      'Financial Type',
      'FUND.FUND_STATUS',
      'DEAL.COMPANY_KEY_DATES',
      'COMMITTEE.MEETING_TPE',
      'FUNDRAISING.FUNDRAISING_TEMP',
      'DEAL.DEAL_TEMPERATURE',
      'DEAL.INVESTMENT_TYPE',
      'Investor Cashflow Type',
      'FILTER.SCENARIOS',
      'TABLE.COMPLETION_INDICATOR',
      'PARAMETERS.IC_APPROVAL_HEADER',
      'Receivable Type',
      'Payable Type',
      'Investment Cashflow Type',
      'Position Field',
      'Cashflow Field',
      'ESG.ACTION_PLAN_CATEGORY',
      'Committee Decision',
      'PARAMETERS.BIDIRECTIONAL_RELATIONS',
      'USER_MANAGER.SUBSIDIARY',
    ];
    let windowConf = { ...ADD_PARAMETER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addNode;
    if (['Receivable Type', 'Payable Type'].includes(node.parent.data.label)) {
      data.investmentCashflowTypes = this.getInvestmentCashflowTypes();
      data.investorCashflowTypes = this.getInvestorCashflowTypes();
    }
    let relatedToCountry: boolean = node.parent.parent.type == 'Country';
    if (
      labels.includes(node.parent.data.labelKey) ||
      node.parent.parent.data.label == 'Forex Rates' ||
      relatedToCountry
    ) {
      let title = `Edit ${labels.includes(node.parent.data.labelKey) ? node.parent.data.label : 'Rate Value'}`;
      this.windowService
        .openWindowDeprecated(EditNodeComponent, data, this.windowConfigService.createConfig(windowConf, title))
        .then((editWindow) => {
          this.numberOfOpenedEditOrAddWindows++;
          editWindow.onDataChange.subscribe((res) => {
            this.numberOfOpenedEditOrAddWindows--;
            node.node.data = { ...res.node.data };
          });
          editWindow.onClose.subscribe((res) => {
            this.numberOfOpenedEditOrAddWindows--;
          });
          editWindow.defaultClose.subscribe((res) => {
            this.numberOfOpenedEditOrAddWindows--;
          });
        });
    } else if (node.node.data.data == 'timesheetConfig') {
      node.node.data.showEditNumber = true;
      node.node.data.editedLabel = node.node.data.label;
    } else {
      node.node.data.showEdit = true;
      node.node.data.editedLabel = node.node.data.label;
    }
  }

  viewHistory(node?) {
    let type = node.node.parent.label;
    let subType = node.node.parent.parent.label;
    let data: any;
    let title = 'Revisions';
    if (subType == 'General' && type != 'Offices')
      data = { entity: node.node.data.entity, entityName: this.mapType.get(subType) };
    else if (subType == 'Regions') data = { entity: node.node.data.entity, entityName: this.mapType.get(subType) };
    else if (node.node.type == 'Country')
      data = { entity: node.node.data.entity, entityName: this.mapType.get('Country') };
    else if (node.node.type == 'Group Industry')
      data = { entity: node.node.data.entity, entityName: this.mapType.get('Group Industry') };
    else if (node.node.type == 'Industry')
      data = { entity: node.node.data.entity, entityName: this.mapType.get('Industry') };
    else if (node.node.type == 'SubIndustry')
      data = { entity: node.node.data.entity, entityName: this.mapType.get('SubIndustry') };
    else if (type == 'Payable Type' || type == 'Receivable Type')
      data = {
        entity: node.node.data.entity.type,
        entityName: this.mapType.get(type),
        correspondantCashflowType: node.node.data.entity.correspondantCashflowType,
      };
    else {
      if (this.mapType.has(type) || this.mapType.has(subType))
        data = {
          entity: node.node.data.entity,
          entityName: this.mapType.has(type) ? this.mapType.get(type) : this.mapType.get(subType),
        };
      else data = { entity: node.node.data.entity, entityName: EntityAuditEnum.PARAMETER };
    }
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  getInvestmentCashflowTypes(): InvestmentCashflowType[] {
    let cashflowTypes: InvestmentCashflowType[] = [];
    var dealSectionOptions: any[] = this.treeStructure.find((node) => node.label == 'Cashflow').children;
    dealSectionOptions
      .filter((option) => option.label == 'Investment Cashflow Type')
      .map((child) => {
        child.children.map((cashflowType) => {
          cashflowTypes.push(cashflowType.data.entity);
        });
      });
    return cashflowTypes;
  }
  getInvestorCashflowTypes(): InvestorCashflowType[] {
    let cashflowTypes: InvestorCashflowType[] = [];
    var dealSectionOptions: any[] = this.treeStructure.find((node) => node.label == 'Cashflow').children;
    dealSectionOptions
      .filter((option) => option.label == 'Investor Cashflow Type')
      .map((child) => {
        child.children.map((cashflowType) => {
          cashflowTypes.push(cashflowType.data.entity);
        });
      });
    return cashflowTypes;
  }

  showAddDialogForTree(node: any) {
    let windowConf = { ...ADD_PARAMETER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addNode;
    node.level += 1;
    if (node.parent == null) {
      node.parent = this.selectedParameter;
      node.node.parent = this.selectedParameter;
      node.parent.parent = this.selectedScope;
      node.node.parent.parent = this.selectedScope;
    } else if (node.parent.parent == null) {
      node.parent.parent = this.selectedParameter;
      node.node.parent.parent = this.selectedParameter;
    } else if (node.parent.parent.parent == null) {
      node.parent.parent.parent = this.selectedParameter;
      node.node.parent.parent.parent = this.selectedParameter;
    }
    this.parentNode = node;
    let data = {
      node,
      isEditMode: false,
      currencies: this.db_currencies,
      investmentCashflowTypes: null,
      investorCashflowTypes: null,
      tree: this.treeStructure,
    };
    let title = `Add new ${node.node.data.label != 'Forex Rates' ? node.node.data.label : 'Rate Value'}`;
    if (['Receivable Type', 'Payable Type'].includes(node.node.data.label)) {
      data.investmentCashflowTypes = this.getInvestmentCashflowTypes();
      data.investorCashflowTypes = this.getInvestorCashflowTypes();
    }
    this.windowService
      .openWindowDeprecated(EditNodeComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        this.numberOfOpenedEditOrAddWindows++;
        editWindow.onDataChange.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
          if (isUndefined(this.parentNode.node.children)) this.parentNode.node.children = [];
          this.parentNode.node.children.push(res);
          this.treeStructure = [...this.treeStructure];
          if (this.parentNode.level === 1) {
            this.selectedParameter.children = [...this.parentNode.node.parent.children];
          } else if (this.parentNode.level === 2) {
            this.selectedParameter.children = [...this.parentNode.node.parent.parent.children];
          } else if (this.parentNode.level === 3) {
            this.selectedParameter.children = [...this.parentNode.node.parent.parent.parent.children];
          }
        });
        editWindow.onClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
        editWindow.defaultClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
      });
  }

  addForexRate(localSelectedParameter) {
    this.selectedParameterIndex = 2;
    this.selectedParameter = this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex];

    let currencyRef = this.nodes.CurrencyConfig[0].data.entity.referenceCurrency;
    console.log(currencyRef);

    let currencyRates: Map<string, number> = new Map();
    if (this.parentNode.node.children == null || this.parentNode.node.children) {
      this.parentNode.node.children = [];
    } else {
      this.parentNode.node.children[0].children.forEach((currencyRate) => {
        console.log(currencyRate);
        currencyRates.set(currencyRate.data.entity.currency.name, currencyRate.data.entity.rate);
      });
    }
    let addnode: TreeNode = {
      data: {
        entity: {
          currency: currencyRef,
          date: null,
          active: true,
        },
        label: null,
        addable: false,
        date: true,
        deletable: true,
        editable: false,
      },
      children: [],
      label: null,
    };

    this.db_currencies.map((currency) => {
      let ccy: TreeNode = { data: { entity: { active: true }, editable: true } };
      if (currency.name == currencyRef.name) {
        ccy.data.entity.rate = 1;
      } else if (currencyRates.has(currency.name)) {
        ccy.data.entity.rate = currencyRates.get(currency.name);
      } else {
        ccy.data.entity.rate = 0;
      }
      ccy.label = `${currency.name} ${currency.value}`;
      ccy.data.label = `${currency.name} ${currency.value}`;
      ccy.data.entity.currency = currency;
      addnode.children.push(ccy);
    });
    this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex].children.push(addnode);
    this.selectedScope = this.treeStructure[this.selectedScopeIndex];
    this.selectedParameter = this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex];
    this.selectedParameter.children = [...this.selectedParameter.children];
    this.treeStructure = [...this.treeStructure];
    if (!this.checkNodedatesTreeExistance(addnode)) this.nodes.DatesTree.push(addnode);
    return addnode;
  }

  checkNodedatesTreeExistance(addnode: any) {
    return this.nodes.DatesTree.some((node) => node?.data?.entity?.date === addnode?.data?.entity?.date);
  }

  sortForex(items: any[]) {
    items.sort((nodeA, nodeB) => nodeB.data.entity.date - nodeA.data.entity.date);
  }

  onDefaultOptionChange(selectedRow: any) {
    console.log(selectedRow);
    if (isNil(selectedRow.defaultOption)) {
      selectedRow.defaultOption = { response: null };
    }
    const isDefaultResponseNull = selectedRow.defaultOption.response === 'null';
    const entityType = selectedRow.entity?.type?.type;
    const isReceivableOrPayableType = ['RECEIVABLE_TYPE', 'PAYABLE_TYPE'].includes(entityType);
    const isCurrency = this.selectedParameter?.label === 'Currency List';

    this.selectedParameter.children.forEach((child) => {
      if (child.data !== selectedRow) {
        child.data.defaultOption.response = 'null';
        child.data.entity.defaultValue = false;

        if (['RECEIVABLE_TYPE', 'PAYABLE_TYPE'].includes(child.data.entity?.type?.type)) {
          child.data.entity.type.defaultValue = false;
        }

        if (isCurrency) {
          child.data.entity.defaultCurrency = false;
        }
      }
    });

    selectedRow.defaultOption.response = isDefaultResponseNull ? 'YES' : 'null';
    selectedRow.entity.defaultValue = isDefaultResponseNull;

    if (isReceivableOrPayableType) {
      selectedRow.entity.type.defaultValue = isDefaultResponseNull;
    }

    if (isCurrency) {
      selectedRow.entity.defaultCurrency = isDefaultResponseNull;
      this.treeStructure[13]?.children[1]?.children.forEach((node) => {
        node.data.entity.defaultCurrency = selectedRow.entity;
        if (node.data.entity.referenceCurrency.id === selectedRow.entity.id) {
          node.data.entity.referenceCurrency.defaultCurrency = isDefaultResponseNull;
        } else if (node.data.entity.referenceCurrency.id !== selectedRow.entity.id && isDefaultResponseNull) {
          node.data.entity.referenceCurrency.defaultCurrency = false;
        }
      });
    }
  }

  showAddDialogParameter(node: any) {
    console.log(node);
    this.selectedParameter = cloneDeep(node);
    let localSelectedParameter = node;
    let newNode = {
      parent: this.selectedScope,
      node: {
        data: node.data,
        children: node.children,
        collapsedIcon: node.collapsedIcon,
        expandedIcon: node.expandedIcon,
        label: node.label,
        parent: this.selectedScope,
      },
      level: 1,
      visible: true,
    };
    node = newNode;
    this.parentNode = node;
    if (this.parentNode.node.data.labelKey == 'Forex Rates') {
      this.addForexRate(localSelectedParameter);
      return;
    }
    let windowConf = { ...ADD_PARAMETER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addNode;
    let data = {
      node,
      isEditMode: false,
      currencies: this.db_currencies,
      investmentCashflowTypes: null,
      investorCashflowTypes: null,
      tree: this.treeStructure,
    };
    let title = `Add new ${node.node.data.label != 'Forex Rates' ? node.node.data.label : 'Rate Value'}`;
    if (['Receivable Type', 'Payable Type'].includes(node.node.data.label)) {
      data.investmentCashflowTypes = this.getInvestmentCashflowTypes();
      data.investorCashflowTypes = this.getInvestorCashflowTypes();
    }
    this.windowService
      .openWindowDeprecated(EditNodeComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        this.numberOfOpenedEditOrAddWindows++;
        editWindow.onDataChange.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
          if (isUndefined(this.parentNode.node.children)) this.parentNode.node.children = [];
          this.parentNode.node.children.push(res);
          console.log('this.selectedParameter', this.selectedParameter);
          this.selectedParameter = this.parentNode.node;
          this.treeStructure = [...this.treeStructure];
          // to be checked(unused code)
          /*  if (localSelectedParameter.label == this.selectedParameter.label)
                   this.selectedParameter.children = [...this.parentNode.node.children]
                 */
        });
        editWindow.onClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
        editWindow.defaultClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
      });
  }

  showDefaultValueDialog(node) {
    this.parentNode = node;
    let data = { node, parameters: this.parameters };
    let title = 'Default value';
    this.windowService
      .openWindowDeprecated(
        DefaultValueComponent,
        data,
        this.windowConfigService.createConfig(ADD_PARAMETER_CONFIG, title),
      )
      .then((editWindow) => {
        this.numberOfOpenedEditOrAddWindows++;
        editWindow.onDataChange.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
          this.defaultParameterConfigurations.push(res);
        });
        editWindow.onClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
        editWindow.defaultClose.subscribe((res) => {
          this.numberOfOpenedEditOrAddWindows--;
        });
      });
  }

  saveNode(node: any, invalidLabel: boolean) {
    if (invalidLabel) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    node.node.data.entity[node.node.data.labelAttribute] = node.node.data.editedLabel;
    node.node.data.label = node.node.data.editedLabel;
    node.node.data.showEdit = false;
    node.node.data.showEditNumber = false;
    if (node.node.data.data == 'timesheetConfig')
      node.node.data.entity[node.node.data.labelAttribute] = node.node.data.editedLabel.toString();
  }

  getAttributeName(label: string) {
    let attributeName = this.attributesMap[label];
    return isUndefined(attributeName) ? 'value' : attributeName;
  }

  deleteNode(node: any) {
    this.confirmationDialogService
      .displayConfirmModal('This value might be used in another Module ! Are you sure you want to delete it?')
      .subscribe(() => {
        this.confirmNodeDelete(node);
      });
  }

  deleteForexRateNode(node: any) {
    let rowNode = {
      level: 0,
      node,
      parent: node.parent,
    };
    this.deleteNode(rowNode);
  }
  getDependenciesList(labelKey: string) {
    let cashflowFieldList = [];
    let cashflowSubTree = this.treeStructure.filter((node) => node?.label == 'Cashflow');
    if (cashflowSubTree.length > 0) {
      let cashflowFieldSubTree = cashflowSubTree[0].children.filter((node) => node?.label == 'Cashflow Field');
      if (cashflowFieldSubTree.length > 0) {
        cashflowFieldList = cashflowFieldSubTree[0].children.map((node) => {
          return node.data.entity;
        });
      }
    }
    let dependentFieldList = [];
    cashflowFieldList.forEach(async (cashflowField) => {
      if (!isNil(cashflowField.formula) && cashflowField.formula != '') {
        if (this.formulaContainsKey(cashflowField.formula, labelKey)) {
          dependentFieldList.push(cashflowField);
        }
      }
    });
    return dependentFieldList;
  }
  formulaContainsKey(formula, labelKey: string) {
    const safeFormula = formula.replace(/\./g, '__');
    const node = parse(safeFormula);
    let exists = false;
    node.traverse((n: any) => {
      if (n.isSymbolNode) {
        let key = n.name.replace(/__/g, '.');
        if (labelKey == key) {
          exists = true;
        }
      }
    });
    return exists;
  }

  confirmNodeDelete(node: any) {
    let dependenciesList = this.getDependenciesList(node.node.data.entity?.labelKey);
    if (node.node.data.nodeName == 'CashflowField' && dependenciesList.length > 0) {
      const labels = dependenciesList.map((field) => field.label);
      const msg = `${labels.join(', ')} depend(s) on that field`;
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        msg,
        'Cannot delete field',
      );
      return;
    }
    if (node.parent == null) {
      node.parent = this.selectedParameter;
      node.node.parent = this.selectedParameter;
      node.parent.parent = this.selectedScope;
      node.node.parent.parent = this.selectedScope;
    } else if (node.parent.parent == null) {
      node.parent.parent = this.selectedParameter;
      node.node.parent.parent = this.selectedParameter;
    }
    let isDocumentCategory = false;
    let isWorkCategory = false;
    let currNode = node;
    while (currNode.parent != null) {
      currNode = currNode.parent;
      if (currNode.data.label == 'Document Category') {
        isDocumentCategory = true;
        this.configurationTree.deletedDocumentCategories.push(node.node.data.entity.id);
        break;
      }

      if (currNode.data.label == 'Work Category') {
        isWorkCategory = true;
        this.configurationTree.deletedWorkCategories.push(node.node.data.entity.id);
        break;
      }
    }
    if (!isDocumentCategory && !isWorkCategory) {
      if (
        !isNil(node.node.data.entity.id) ||
        (!isNil(node.node.data.entity['type']) && !isNil(node.node.data.entity['type'].id))
      ) {
        let type = isUndefined(node.node.type) ? node.parent.data.labelKey : node.node.type;
        let property = this.nodeLabelToDtoDeletedProperty[type];
        if (property) {
          this.configurationTree[property].push(node.node.data.entity.id);
        } else if (node.parent.data.label == 'Currency List') {
          this.deleteCurrency(node);
          this.configurationTree.deletedCurrencies.push(node.node.data.entity.id);
        } /*  else if (node.parent.data.labelKey == "Committee Meeting Type") {
          this.configurationTree.deletedCommitteeMeetingParameters.push(node.node.data.entity.id);
        } */ else {
          this.configurationTree.deletedParameters.push(
            !isNil(node.node.data.entity.id) ? node.node.data.entity.id : node.node.data.entity['type'].id,
          );
        }
      }

      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Parameter will be be deleted on save',
        'Success',
      );
    }
    let parent = this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex];
    let index = this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex].children.findIndex(
      (o) => o.data == node.node.data,
    );
    parent.children.splice(index, 1);
    for (let i = node.node.data.entity.sortRank - 1; i < parent.children.length; i++) {
      parent.children[i].data.entity.sortRank -= 1;
    }
    for (let i = node.node.data.entity.sortRank - 1; i < node.node.parent.children.length; i++) {
      node.node.parent.children[i].data.entity.sortRank -= 1;
    }
    if (node.node.data.nodeName == 'BenefitName') {
      this.configurationTree.deletedBenefitNameParameters.push(node.node.data.entity.id);
    }
    this.treeStructure = [...this.treeStructure];
    this.selectedScope = this.treeStructure[this.selectedScopeIndex];
    this.selectedParameter = cloneDeep(
      this.treeStructure[this.selectedScopeIndex].children[this.selectedParameterIndex],
    );
    this.selectedParameter.children = [...this.selectedParameter.children];
  }

  deleteCurrency(node: any) {
    node.parent.parent.children[1].children.map((refCurrency) => {
      if (refCurrency.data.entity.id == node.node.data.entity.id) {
        node.parent.parent.children[1].children.splice(node.parent.parent.children[1].children.indexOf(refCurrency), 1);
      }
    });
    node.parent.parent.children[2].children.map((entry) => {
      entry.children.map((ccy) => {
        if (ccy.data.entity.currency.id == node.node.data.entity.id) {
          entry.children.splice(entry.children.indexOf(ccy), 1);
        }
      });
    });
  }

  search() {
    this.initTree(this.treeStructure);
    if (this.filter.length != 0) {
      this.treeStructure.map((node) => {
        let aux: boolean = false;
        aux = this.searchChildren(node);
        if (!aux) {
          node.data.styleClass = 'hide';
        } else {
          node.data.styleClass = '';
          node.data.expanded = true;
        }
      });
    } else {
      this.initTree(this.treeStructure);
    }
    this.treeStructure = [...this.treeStructure];
  }

  searchChildren(node: TreeNode): boolean {
    let aux: boolean = false;
    if (
      !aux &&
      node.data.label != null &&
      this.normalizeString(node.data.label.toLowerCase()).includes(this.normalizeString(this.filter.toLowerCase()))
    ) {
      node.data.styleClass = '';
      node.data.expanded = false;
      aux = true;
      this.treeStructure = [...this.treeStructure];
    } else {
      if (node.children == undefined) {
        if (
          !this.normalizeString(node.data.label.toLowerCase()).includes(this.normalizeString(this.filter.toLowerCase()))
        ) {
          node.data.styleClass = 'hide';
        } else {
          node.data.styleClass = '';
          aux = true;
        }
      } else {
        let bool: boolean = false;
        node.children.map((child) => {
          aux = this.searchChildren(child);
          if (aux) {
            bool = true;
          }
        });
        if (!bool) {
          node.data.styleClass = 'hide';
        } else {
          node.data.styleClass = '';
          node.data.expanded = true;
          aux = true;
        }
      }
    }
    return aux;
  }

  normalizeString(str: string): string {
    return str
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .toLowerCase();
  }
  initTree(tree: TreeNode[]) {
    tree.map((node) => {
      node.data.styleClass = '';
      if (node.children != undefined) {
        node.data.expanded = false;
        this.initTree(node.children);
      }
    });
  }

  onCurrencyCheck(event, name, node) {
    node.parent.children.map((ccy) => {
      if (ccy.data.label == name && event) {
        ccy.data.entity.reference = true;
        ccy.data.reference = true;
      } else {
        ccy.data.entity.reference = false;
        ccy.data.reference = false;
      }
    });
    this.referenceNameChecked = name;
  }

  /* createNodesWithData(data) {
      this.nodes = new LeafNodes();
      this.nodesLabelList.map(
        nodeName => {
          let nodeData = data[this.nodeNameToDtoName[nodeName]];

          if (isUndefined(this.nodeNameToTreeCreationMethod.get(nodeName))) {
            this.nodes[nodeName] = (this.nodeNameToTreeCreationMethod.get('OtherParameter'))(nodeData, nodeName);
          } else {
            this.nodes[nodeName] = (this.nodeNameToTreeCreationMethod.get(nodeName))(nodeData, nodeName);
          }
        }
      )
    } */

  logger(obj) {
    console.log(obj);
  }

  onDragStart(rowNode: any) {
    this.aux = rowNode;
  }

  onDragEnter(rowNode: any) {
    if (rowNode.parent == this.aux.parent && rowNode.level > 1) {
      this.authorizedDropRow = rowNode.node.data.entity.sortRank;
    }
  }

  onDropHandler(rowData: any) {
    console.log(rowData);
    if (rowData.parent == null) {
      rowData.parent = this.selectedParameter;
    }
    this.authorizedDropRow = -1;
    //if (rowData.parent != null && rowData.level > 1) {
    __suffleArray(rowData.parent.children, this.aux.node.data.entity.sortRank, rowData.node.data.entity.sortRank);
    this.treeStructure = [...this.treeStructure];
    this.selectedParameter.children = [...this.selectedParameter.children];
    //}
  }

  translateWord(key: string) {
    let translation: string = key;
    if (!key.includes('.')) return translation;

    this.translate.get(key).subscribe((tr) => {
      console.log(tr);

      translation = tr;
    });
    return translation;
  }

  getRate(rateList: any[], currencyName: string) {
    let rate = rateList.find((value) => value.data.entity.currency.name == currencyName);
    return rate;
  }

  private expandRecursive(node: TreeNode, isExpand: boolean) {
    node.expanded = isExpand;
    if (node.children) {
      node.children.map((childNode) => {
        this.expandRecursive(childNode, isExpand);
      });
    }
  }
}

function __suffleArray(array: any, start: number, end: number) {
  let aux2: any = array[start - 1];
  if (start < end) {
    for (let i = start - 1; i < end - 1; i++) {
      array[i] = array[i + 1];
      array[i].data.entity.sortRank = i + 1;
    }
    array[end - 1] = aux2;
    array[end - 1].data.entity.sortRank = end;
  } else if (start > end) {
    for (let i = start - 1; i > end - 1; i--) {
      array[i] = array[i - 1];
      array[i].data.entity.sortRank = i + 1;
    }
    array[end - 1] = aux2;
    array[end - 1].data.entity.sortRank = end;
  }
  return array;
}
