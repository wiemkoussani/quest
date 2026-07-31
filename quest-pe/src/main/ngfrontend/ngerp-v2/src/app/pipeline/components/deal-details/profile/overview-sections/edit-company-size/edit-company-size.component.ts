import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import {
  EntityEnum,
  FieldConfigurationShortcut,
  NotificationStatusEnum,
  NotificationTypeEnum,
  OverviewFieldsConfigurationsMap,
  SubmittedForm,
} from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CompanyCustomIndicator } from 'src/app/pipeline/models/company-custom-indicator';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { isNil } from 'lodash';

import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-company-size',
  templateUrl: './edit-company-size.component.html',
  styleUrls: ['./edit-company-size.component.css'],
})
export class EditCompanySizeComponent extends OverviewFieldsUtilComponent implements OnInit {
  isCoInvestedDeal: boolean;
  parameters: OverviewParameters = new OverviewParameters();
  revenueTitle: string = 'COMPANY.REVENUE';
  ebitdaTitle: string = 'COMPANY.EBITDA';
  newIndicator: CompanyCustomIndicator = new CompanyCustomIndicator();
  newIndicatorLabel: string;
  displayAddIndicator: boolean;
  indicatorSubmitted: boolean;
  validCustomKeyFigures: boolean = true;
  customKeyFiguresConfig = new Map<number, FieldConfigurationShortcut>();

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    public parameterStorageService: ParameterStorageService,
    sharedService: SharedAuditService,
    public renderer: Renderer2,
    public elementRef: ElementRef,
  ) {
    super(
      globalMessageService,
      featureToggleService,
      overviewService,
      dealCompanyOverviewService,
      parameterStorageService,
      sharedService,
      renderer,
      elementRef,
    );
  }

  ngOnInit(): void {
    this.getParameters();
    this.extractAllData();
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
  }

  extractAllData() {
    this.extractData();
    this.revenueTitle = this.data.revenueTitle;
    this.ebitdaTitle = this.data.ebitdaTitle;
    this.customKeyFiguresConfig = this.data.customKeyFiguresConfig;
    this.getCustomKeyFigures(this.dealId);
  }

  getCustomKeyFigures(dealId: number) {
    this.dealCompanyOverviewService.getCustomKeyFigures(dealId).subscribe((res) => {
      if (res) {
        this.companySize.customKeyFigures = res;
      } else {
        this.companySize.customKeyFigures = new SubmittedForm();
      }
    });
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  saveIndicator(invalidForm) {
    this.indicatorSubmitted = true;
    if (isNil(this.newIndicatorLabel) || this.newIndicatorLabel.length == 0) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Label may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.newIndicator.label = this.newIndicatorLabel;
    this.companySize.companyCustomIndicators.push(this.newIndicator);
    this.displayAddIndicator = false;
    this.indicatorSubmitted = false;
  }

  save() {
    this.submitted = true;
    if (!this.validCustomKeyFigures || !this.validateCompanySize()) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.overviewService.saveCompanySize(this.dealId, this.companySize).subscribe((res) => {
      this.dataChangeEvent.emit(this.companySize);
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.SECTION,
      );
      this.closeEvent.emit();
    });
  }
  getDealId() {
    return this.data != null ? this.data.dealId : null;
  }

  cancel() {
    this.closeEvent.emit();
  }
}
