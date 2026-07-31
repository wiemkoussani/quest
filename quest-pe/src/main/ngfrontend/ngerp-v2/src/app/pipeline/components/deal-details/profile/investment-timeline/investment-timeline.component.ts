import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { DealCompanyOverviewService } from '../../../../services/deal-company-overview.service';
import { isNil } from 'lodash';
import {
  CompanyKeyDate,
  EntityEnum,
  FieldConfigurationShortcut,
  NotificationStatusEnum,
  NotificationTypeEnum,
  OverviewFieldsConfigurationsMap,
} from 'models-lib';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { OverviewFieldsUtilService } from 'utils-lib';
import { OverviewFieldsUtilComponent } from '../overview-fields/overview-fields-util/overview-fields-util.component';
import { GlobalMessageService } from '../../../../../utils/services/global-message.service';
import { OverviewService } from '../../../../services/overview.service';
import { ParameterStorageService } from '../../../../../utils/services/parameter-storage.service';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-investment-timeline',
  templateUrl: './investment-timeline.component.html',
  styleUrls: ['./investment-timeline.component.css'],
})
export class InvestmentTimelineComponent extends OverviewFieldsUtilComponent implements OnInit {
  @Input() overviewFieldsState: OverviewFieldsState;
  @Input() currentStatusFieldsConfig: FieldConfigurationShortcut[];

  items = [];
  hasUpdateAccess: boolean = true;
  configurableKeyDatesFieldsMap = new Map<String, any>();
  submitted: boolean = false;
  overviewFieldsKeysConfiguration: Map<string, string>;

  constructor(
    public featureToggleService: FeatureToggleService,
    public globalMessageService: GlobalMessageService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
    public parameterStorageService: ParameterStorageService,
    public overviewFieldsUtilService: OverviewFieldsUtilService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
  ) {
    super(
      globalMessageService,
      featureToggleService,
      overviewService,
      dealOverviewService,
      parameterStorageService,
      sharedService,
      renderer,
      elementRef,
    );
  }

  async ngOnInit() {
    this.overviewFieldsState = this.data.overviewFieldsState;
    this.isCompanyProfile = true;
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
    this.extractData();
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.getCompanyClosingDate();
    this.getCompanyKeyDate();
  }
  filterKeyDatesByCompanyCategory(companyKeyDateList: any[]) {
    return companyKeyDateList.filter((keydate) => keydate.enabledCompanyCategories?.includes('DEAL'));
  }

  getCompanyKeyDate() {
    this.dealOverviewService.getCompanykeyDateParameters().subscribe((res) => {
      this.companyKeyDates = [];
      this.parameters.companyKeyDate = [...this.filterKeyDatesByCompanyCategory(res)];

      this.parameters.companyKeyDate.map((keyDate) => {
        if (
          this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
          this.configurableKeyDatesFieldsMap.get(keyDate.value).displayed
        ) {
          let companyKeys = this.companyProfile.companyKeys.filter((elt) => elt.companyKeyParameter.id == keyDate.id);
          if (companyKeys.length == 0) {
            let companyKeyDate = new CompanyKeyDate();
            companyKeyDate.companyKeyParameter = keyDate;
            companyKeyDate.companyKeyParameter.mandatory =
              this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
              this.configurableKeyDatesFieldsMap.get(keyDate.value).mandatory;
            this.companyKeyDates.push(companyKeyDate);
          } else {
            if (!isNil(companyKeys[0].date))
              companyKeys[0].date = companyKeys[0].companyKeyParameter.yearDate
                ? new Date(companyKeys[0].date).getFullYear()
                : new Date(companyKeys[0].date);
            companyKeys[0].companyKeyParameter.mandatory =
              this.configurableKeyDatesFieldsMap.has(keyDate.value) &&
              this.configurableKeyDatesFieldsMap.get(keyDate.value).mandatory;
            this.companyKeyDates.push(companyKeys[0]);
          }
        }
      });
      this.setCompanyKeyDates();
    });
  }

  setCompanyKeyDates() {
    this.items = [];
    this.companyKeyDates.map((keyDate) => {
      let obj = {
        id: keyDate.companyKeyParameter.id,
        label: keyDate.companyKeyParameter.value,
        value: keyDate.date ?? null,
        type: keyDate.companyKeyParameter.yearDate ? 'Number' : 'Date',
        mandatory: keyDate.companyKeyParameter.mandatory,
      };
      this.items.push(obj);
    });
  }

  updateKeyDates() {
    this.companyKeyDates.forEach((elt) => {
      const matchedItem = this.items.find((item) => item.id === elt.companyKeyParameter.id);
      if (matchedItem) {
        elt.date = isNil(matchedItem.value) || matchedItem.value?.length == 0 ? null : matchedItem.value;
      }
    });
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  save() {
    this.submitted = true;
    this.updateKeyDates();
    if (this.validateInvestmentTimeLine()) {
      this.extractCompanyKeyDates();
      this.overviewService.saveOverviewCompanyProfile(this.dealId, this.companyProfile).subscribe((res) => {
        this.dataChangeEvent.emit(this.companyProfile);
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.SECTION,
        );
        this.closeEvent.emit();
      });
    }
  }

  validateInvestmentTimeLine() {
    let validateClosingDate = true;
    if (
      this.isMandatoryField('closingDate') &&
      !isNil(this.overviewFieldsKeysConfiguration.get('closingDate')) &&
      this.data?.dates[this.overviewFieldsKeysConfiguration.get('closingDate')]
    ) {
      validateClosingDate = !isNil(this.companyProfile['closingDate']);
    }
    return validateClosingDate && this.validateKeyDates();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
