import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { MonitoringActionPlanComponent } from '../monitoring-action-plan/monitoring-action-plan.component';
import { isNil } from 'lodash';
import { Util, WindowService } from 'window-lib';
import { AuditComponent, CustomSearchEntityEnum, TextEditorComponent } from 'utils-lib';
import { EsgActionPlan } from 'src/app/esg/models/esg-action-plan';
import { EsgService } from '../../../services/esg.service';
import { SearchService } from 'src/app/utils/services/search.service';
import { CompanyService } from 'src/app/company/services/company.service';
import { NotificationStatusEnum, WindowDisplayConfiguration } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ACTION_PLAN_HISTORY_DIALOG_CONFIG } from '../esg-config';
import { FeatureToggleService } from '../../../../utils/services/feature-toggle.service';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { ActionPlanCategoryParameterDto } from 'src/app/parameters/models/ActionPlanCategoryParameter';
import { Parameter } from '../../../models/parameter';

@Component({
  selector: 'app-add-action-plan',
  templateUrl: './add-action-plan.component.html',
  styleUrls: ['./add-action-plan.component.css'],
})
export class AddActionPlanComponent extends AuditComponent implements OnInit {
  @ViewChild('documentActionPlan', {
    read: ViewContainerRef,
    static: true,
  })
  documentActionContainerRef: ViewContainerRef;
  @ViewChild('Monitoring', { read: ViewContainerRef, static: true }) monotringContainerRef: ViewContainerRef;

  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  correctiveAction: TextEditorComponent;
  plannedCompletionDateStateValue: String;
  display: boolean = false;
  dataEsg: EsgActionPlan;
  conf: any;
  actionPlanEdit: EsgActionPlan = new EsgActionPlan();
  filteredStandardPerformance: any[];
  plannedStartDate: Date;
  plannedCompletionDate: Date;
  reviewDate: Date;
  title: String;
  dealId: number;
  companyId: number;
  isGlobal: boolean = false;
  filteredCompanies: any[];
  submitted: boolean;
  disabledCompany: boolean;
  data: any;
  requiredDeadLineField = false;
  isEsgActionPlan: boolean = true;
  hideOtherResponsible: boolean = true;
  windowDisplayConfig: WindowDisplayConfiguration = new WindowDisplayConfiguration();
  searchDealCompany: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.COMPANY];
  searchContactUser: CustomSearchEntityEnum[] = [CustomSearchEntityEnum.CONTACT, CustomSearchEntityEnum.USER];
  isPlannedStartDateBeforePlannedEndDate = true;
  isPlannedEndDateAfterPlannedStartDate = true;
  isRealStartDateBeforeRealEndDate = true;
  isRealEndDateAfterRealStartDate = true;

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private esgService: EsgService,
    private componentFactoryResolver: ComponentFactoryResolver,
    public searchService: SearchService,
    private companyService: CompanyService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    private windowService: WindowService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    console.log(this.data);
    if (this.data) {
      this.dataEsg = this.data.readOnly ? this.data.actionPlanEdit : this.data.data;
      this.dealId = this.data.dealId;
      this.companyId = this.data.companyId;
      this.isGlobal = this.data.isGlobal;
      this.isEsgActionPlan = this.data.isEsgActionPlan;
    }
    if (!isNil(this.dealId))
      this.esgService.getCompanyName(this.dealId).subscribe((res) => {
        this.actionPlanEdit.company = res;
        this.disabledCompany = true;
      });
    if (!isNil(this.companyId))
      this.companyService.getCompanyName(this.companyId).subscribe((res) => {
        this.actionPlanEdit.company = res;
        this.disabledCompany = true;
      });

    this.esgService.getActionPlanParameter().subscribe((res) => {
      this.conf = res;
      this.conf.concernedCountries = this.getCountryHQ(res.countries);
      if (isNil(this.data.data)) this.selectDefaultValues();
      this.display = true;
      if (this.isEsgActionPlan) {
        if (!this.actionPlanEdit.actionPlanCategory) {
          this.actionPlanEdit.actionPlanCategory = this.conf.actionPlanCategories.find(
            (categ) => categ.actionPlanCategoryEnum === 'ESG',
          );
        }
      }
    });
    if (this.dataEsg) {
      this.title = 'Edit Action Plan';
      this.actionPlanEdit = Util.copy(this.dataEsg);
      this.plannedStartDate = new Date(this.dataEsg.plannedStartDate);
      this.plannedCompletionDate = new Date(this.dataEsg.plannedCompletionDate);
      this.reviewDate = new Date(this.dataEsg.reviewDate);
      this.plannedCompletionDateStateValue = this.dataEsg.plannedCompletionDateState;
      this.actionPlanEdit.documents = [...this.dataEsg.documents];
      this.actionPlanEdit.history = [...this.dataEsg.history];
      this.hideOtherResponsibleInput(this.actionPlanEdit.responsibleCategory);
    } else {
      this.title = 'Add Action Plan';
      this.actionPlanEdit = new EsgActionPlan();
      this.actionPlanEdit.progress = 50;
      this.actionPlanEdit.documents = [];
      this.actionPlanEdit.history = [];
      this.plannedCompletionDateStateValue = '';
    }
    this.requiredDeadLineField = this.featureToggleService.isApplicable('ACTION_PLAN_REQUIRED_DEADLINE.YES');
  }

  filter(event) {
    let query = event.query;
    return this.conf;
  }

  selectDefaultValues() {
    this.conf.standardPerformance.forEach((standardPerformance: any) => {
      if (standardPerformance.defaultValue) {
        this.actionPlanEdit.standardPerformance = standardPerformance;
      }
    });

    this.conf.severityList.forEach((severity: any) => {
      if (severity.defaultValue) {
        this.actionPlanEdit.severity = severity;
      }
    });

    this.conf.completionIndicatorList.forEach((completionIndicator: any) => {
      if (completionIndicator.defaultValue) {
        this.actionPlanEdit.completionIndicator = completionIndicator;
      }
    });

    this.conf.responsibles.forEach((responsible: any) => {
      if (responsible.defaultValue) {
        this.actionPlanEdit.responsibleCategory = responsible;
      }
    });

    this.conf.quarterProgressList.forEach((quarterProgress: any) => {
      if (quarterProgress.defaultValue) {
        this.actionPlanEdit.quarterProgress = quarterProgress;
      }
    });
    if (!this.isEsgActionPlan) {
      this.conf.actionPlanCategories.forEach((actionPlanCategory: any) => {
        if (actionPlanCategory.defaultValue) {
          this.actionPlanEdit.actionPlanCategory = actionPlanCategory;
        }
      });
    }
  }

  searchCompanies(event) {
    this.searchService.searchInPortfolioCompanies(event.query.toLowerCase()).subscribe((results) => {
      this.filteredCompanies = [...results];
    });
  }

  search(event) {
    let res: any[] = [];
    console.log(this.conf);
    this.conf.standardPerformance
      .filter((param) => param.value.toLowerCase().includes(event.query.toLowerCase()))
      .map((filtredParam) => {
        res.push(filtredParam);
      });
    this.filteredStandardPerformance = [...res];
  }

  insertMonitoring() {
    let data: any = {};
    data.actionPlanHistorys = Util.copy(this.actionPlanEdit.history);
    this.windowService
      .openWindowDeprecated(MonitoringActionPlanComponent, data, ACTION_PLAN_HISTORY_DIALOG_CONFIG)
      .then((actionPlanHistoryWindow) => {
        actionPlanHistoryWindow.onDataChange.subscribe((res) => {
          this.actionPlanEdit.history = res;
        });
      });
  }

  validSave() {
    const isPlannedCompletionDateValid = this.requiredDeadLineField
      ? this.actionPlanEdit.plannedCompletionDate != null
      : true;
    const isPlanCategoryValid: boolean =
      this.featureToggleService.isApplicable('ACTION_PLAN_MODE.DEFAULT') ||
      !isNil(this.actionPlanEdit.actionPlanCategory);
    const isCountryValid: boolean =
      this.featureToggleService.isApplicable('ACTION_PLAN_MODE.ESG') || !isNil(this.actionPlanEdit.concernedCountry);
    let isStandardPerformanceValid: boolean;
    if (this.featureToggleService.isApplicable('ACTION_PLAN_MODE.ESG')) {
      isStandardPerformanceValid =
        this.actionPlanEdit.actionPlanCategory && this.actionPlanEdit.actionPlanCategory.actionPlanCategoryEnum == 'ESG'
          ? !isNil(this.actionPlanEdit.standardPerformance)
          : true;
    } else {
      isStandardPerformanceValid = !isNil(this.actionPlanEdit.standardPerformance);
    }

    return (
      !isNil(this.actionPlanEdit.company) &&
      isPlanCategoryValid &&
      isCountryValid &&
      isStandardPerformanceValid &&
      isPlannedCompletionDateValid
    );
  }

  save(invalidForm: boolean) {
    this.submitted = true;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.actionPlanEdit.plannedCompletionDateState = this.plannedCompletionDateStateValue;
    if (!this.isGlobal) {
      if (!isNil(this.dealId)) {
        this.esgService.saveEsgActionPlan(this.actionPlanEdit, this.dealId).subscribe((res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit('close');
        });
      } else {
        this.esgService.saveCompanyEsgActionPlan(this.actionPlanEdit, this.companyId).subscribe((res) => {
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit('close');
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'ESG Action Plan has been updated successfully',
            'Success',
          );
        });
      }
    } else {
      this.esgService.saveESGActionPlan(this.actionPlanEdit).subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit('close');
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'ESG Action Plan has been updated successfully',
          'Success',
        );
      });
    }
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
              let subCopy: any = { ...subRegion };
              delete subCopy.countries;
              cntryHq.push(subCopy);
            }
          });
        }
        let aux: any = { ...region };
        delete aux.subRegions;
        cntryHq.push(aux);
      }
    });
    return cntryHq;
  }

  monitoring() {
    this.display = true;
    this.insertMonitoring();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  cancel() {
    this.closeEvent.emit('close');
  }

  requiredIfNotPlanned() {
    if (this.actionPlanEdit.completionIndicator != null) {
      if (
        (this.actionPlanEdit.completionIndicator.synonym != 'Planned' &&
          this.featureToggleService.isApplicable('ACTION_PLAN_MODE.ESG')) ||
        this.requiredDeadLineField
      ) {
        return 'required';
      }
    } else if (this.requiredDeadLineField) {
      return 'required';
    }
  }

  getGridCol() {
    return 'form-group p-col-6';
  }

  hideOtherResponsibleInput(event: Parameter) {
    this.hideOtherResponsible = event.value !== 'Other';
  }

  checkPerformanceStandard(event: ActionPlanCategoryParameterDto) {
    if (!isNil(event) && event.actionPlanCategoryEnum !== 'ESG') {
      this.actionPlanEdit.standardPerformance = null;
    }
  }
  onDateSelect(
    event,
    dateType: 'START' | 'END',
    startDateField: string,
    endDateField: string,
    beforeBooleanField: string,
    afterBooleanField: string,
  ) {
    // Reset the specified booleans
    this[beforeBooleanField] = true;
    this[afterBooleanField] = true;

    // Check if the type is 'start' and validate against the corresponding end date
    if (dateType === 'START' && this.actionPlanEdit[endDateField]) {
      if (this.actionPlanEdit[startDateField] > this.actionPlanEdit[endDateField]) {
        this[beforeBooleanField] = false; // Update the corresponding before boolean
      }
    }

    // Check if the type is 'end' and validate against the corresponding start date
    if (dateType === 'END' && this.actionPlanEdit[startDateField]) {
      if (this.actionPlanEdit[endDateField] < this.actionPlanEdit[startDateField]) {
        this[afterBooleanField] = false; // Update the corresponding after boolean
      }
    }
  }

  onSearchClick() {
    console.log('clicking ... ');
  }
}
