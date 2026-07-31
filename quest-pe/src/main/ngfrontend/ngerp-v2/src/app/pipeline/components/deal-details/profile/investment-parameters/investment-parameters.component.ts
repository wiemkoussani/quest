import {
  Component,
  ComponentFactoryResolver,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  CustomField,
  CustomFieldValue,
  CustomForm,
  CustomSectionDetails,
  CustomTabView,
  FieldConfigurationShortcut,
  SubmittedForm,
} from 'models-lib';
import { FeatureToggleService } from '../../../../../utils/services/feature-toggle.service';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { MenuItem, MessageService } from 'primeng/api';
import { isNil } from 'lodash';
import { OverviewFieldsState } from '../../../../models/overview-fields-state';
import { DealCompanyOverview } from '../../../../models/deal-company-overview';
import { EditCashInCashOutComponent } from '../overview-sections/edit-cash-in-cash-out/edit-cash-in-cash-out.component';
import { CONFIG } from '../../../../../../environments/overviewFieldsConfig';
import { EditMultiplesComponent } from '../overview-sections/edit-multiples/edit-multiples.component';
import { FormBuilderService } from '../../../../../custom-form/services/form-builder.service';
import { OverviewFieldsUtilService } from 'utils-lib';
import { WindowConfigService, WindowService } from 'window-lib';
import { TranslateService } from '@ngx-translate/core';
import { EditCompanySizeComponent } from '../overview-sections/edit-company-size/edit-company-size.component';
import { MenuItemConfig } from '../../../../../utils/models/menu-item-config';

@Component({
  selector: 'app-investment-parameters',
  templateUrl: './investment-parameters.component.html',
  styleUrls: ['./investment-parameters.component.css'],
})
export class InvestmentParametersComponent implements OnInit {
  @Input() data: any;
  @Input() overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  @Input() dealOverview: DealCompanyOverview;
  @Input() hasUpdateAccess: boolean = true;
  @Input() currentStatusFieldsConfig: FieldConfigurationShortcut[];
  @Output() dataChangeEvent = new EventEmitter();

  @ViewChild('Container', { read: ViewContainerRef, static: false }) container: ViewContainerRef;
  @ViewChild('tabView') tabView: any;
  revenueTitle: string = 'COMPANY.REVENUE';
  ebitdaTitle: string = 'COMPANY.EBITDA';
  dynamicKeyFigures: any[][] = [];
  customKeyFiguresList: CustomField[] = [];
  customValuationAtEntryList: CustomField[] = [];
  customKeyFiguresValuesMap = new Map<number, CustomFieldValue>();
  fieldSetsWithRelatedFields: any = {};
  customValuationAtEntryConfigMap = new Map<number, FieldConfigurationShortcut>();
  customValuationAtEntryValuesMap = new Map<number, CustomFieldValue>();
  valuationParameters: any[] = [];
  customKeyFiguresConfigMap = new Map<number, FieldConfigurationShortcut>();
  configurableKeyDatesFieldsMap = new Map<String, any>();
  itemsMenu: MenuItem[] = [];
  customSection: CustomSectionDetails;
  keyFiguresCustomTabView: CustomTabView;
  valuationAtEntryCustomTabView: CustomTabView;
  constructor(
    public featureToggleService: FeatureToggleService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private formbuilderService: FormBuilderService,
    private overviewFieldsUtilService: OverviewFieldsUtilService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private translateService: TranslateService,
    private messageService: MessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
  ) {
    this.itemsMenu = [
      new MenuItemConfig(
        'Key Figures',
        'DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.KEY_FIGURES',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.KEY_FIGURES'),
        false,
        '',
        () => this.insertKeyFigures(),
      ),
      new MenuItemConfig(
        'Cash In cash Out',
        'DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.CASH_IN_OUT',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.CASH_IN_OUT'),
        false,
        '',
        () => this.insertCashInOut(),
      ),
      new MenuItemConfig(
        'valuation at entry',
        'DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.VALUATION_AT_ENTRY',
        false,
        this.featureToggleService.isVisible('DEAL.DEAL_OVERVIEW_ITEMS.INVESTMENT_PARAMETERS_TAB.VALUATION_AT_ENTRY'),
        false,
        '',
        () => this.insertValuationAtEntry(),
      ),
    ];
    this.fieldSetsWithRelatedFields = CONFIG.FieldSetsConfig;
  }

  async ngOnInit(): Promise<void> {
    this.keyFiguresCustomTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Key Figures',
    );
    this.valuationAtEntryCustomTabView = this.customSection.customTabViews.find(
      (tabView) => tabView.isDynamicTabView == false && tabView.tabViewName === 'Valuation at entry',
    );

    await this.getInvestmentParametersDetails();
  }

  async getInvestmentParametersDetails() {
    this.setDynamicKeyFigures();
    this.getValuation();
    this.getCustomKeyFiguresForm(this.currentStatusFieldsConfig);
    this.getCustomValuationAtEntryForm(this.currentStatusFieldsConfig);
    this.getCustomKeyFigures(this.data.deal.id);
    this.getCustomValuationAtEntry(this.data.deal.id);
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
      .getFormByCustomTabViewId(this.keyFiguresCustomTabView.id, this.dealOverview.id)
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
        this.insertKeyFigures();
      });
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

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  extractCommonData(): any {
    return {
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
      field: this.data.field,
      customSectionName: this.data.customSectionName,
    };
  }

  getCustomValuationAtEntryForm(currentStatusFieldsConfig: FieldConfigurationShortcut[]) {
    this.formbuilderService
      .getFormByCustomTabViewId(this.valuationAtEntryCustomTabView.id, this.dealOverview.id)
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
  insertKeyFigures() {
    this.container.clear();
    const editCompanySizeFactory = this.componentFactoryResolver.resolveComponentFactory(EditCompanySizeComponent);
    const editCompanySizeComponent = editCompanySizeFactory.create(this.container.parentInjector);
    let data = {
      ...this.extractCommonData(),
      revenueTitle: this.revenueTitle,
      ebitdaTitle: this.ebitdaTitle,
      hasUpdateAccess: this.hasUpdateAccess,
      customKeyFiguresConfig: this.customKeyFiguresConfigMap,
      customTabView: this.keyFiguresCustomTabView,
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_KEY_FIGURES']['ALL_FIELDS'],
      ),
      relatedToEntity: this.data?.relatedToEntity,
    };
    editCompanySizeComponent.instance.data = data;
    editCompanySizeComponent.instance.dataChangeEvent.subscribe((next) => {
      this.dealOverview.companySize = next;
      this.dataChangeEvent.emit(this.dealOverview);
    });
    this.container.insert(editCompanySizeComponent.hostView);
  }

  insertCashInOut() {
    this.container.clear();
    const editCashInCashOutFactory = this.componentFactoryResolver.resolveComponentFactory(EditCashInCashOutComponent);
    const editCashInCashOutComponent = editCashInCashOutFactory.create(this.container.parentInjector);
    let data = {
      dealId: this.dealOverview.id,
      hasUpdateAccess: this.hasUpdateAccess,
      ...this.extractCommonData(),
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_CASH_IN_OUT']['ALL_FIELDS'],
      ),
    };
    editCashInCashOutComponent.instance.data = data;
    editCashInCashOutComponent.instance.dataChangeEvent.subscribe((cashInOut) => {
      this.dealOverview.cashInOut = cashInOut;
      this.dataChangeEvent.emit(this.dealOverview);
    });
    this.container.insert(editCashInCashOutComponent.hostView);
  }

  insertValuationAtEntry() {
    this.container.clear();
    const editMultiplesFactory = this.componentFactoryResolver.resolveComponentFactory(EditMultiplesComponent);
    const editMultiplesComponent = editMultiplesFactory.create(this.container.parentInjector);
    let data = {
      ...this.extractCommonData(),
      hasUpdateAccess: this.hasUpdateAccess,
      customValuationAtEntryConfig: this.customValuationAtEntryConfigMap,
      customTabView: this.valuationAtEntryCustomTabView,
      keys: this.overviewFieldsUtilService.getKeysConfiguration(
        this.fieldSetsWithRelatedFields['DEAL_MULTIPLES_AT_ENTRY']['ALL_FIELDS'],
      ),
      relatedToEntity: this.data?.relatedToEntity,
    };
    editMultiplesComponent.instance.data = data;
    editMultiplesComponent.instance.dataChangeEvent.subscribe((multiples) => {
      this.dealOverview.multiples = multiples;
      this.dataChangeEvent.emit(this.dealOverview);
    });
    this.container.insert(editMultiplesComponent.hostView);
  }

  executeCommand(item: MenuItem) {
    !item.disabled && item.command !== undefined ? item.command(null) : null;
  }
}
