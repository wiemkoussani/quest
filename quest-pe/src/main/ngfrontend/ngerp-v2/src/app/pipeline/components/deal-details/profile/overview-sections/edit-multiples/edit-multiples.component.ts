import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import {
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  OverviewFieldsConfigurationsMap,
  SubmittedForm,
  FieldConfigurationShortcut,
} from 'models-lib';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { GlobalMessageService } from '../../../../../../utils/services/global-message.service';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { isNil } from 'lodash';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-multiples',
  templateUrl: './edit-multiples.component.html',
  styleUrls: ['./edit-multiples.component.css'],
})
export class EditMultiplesComponent extends OverviewFieldsUtilComponent implements OnInit {
  valuationParameters: any[] = [];
  dealvaluationAtEntry: any[] = [];
  customValuationAtEntryConfig = new Map<number, FieldConfigurationShortcut>();
  validCustomValuation: boolean = true;

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public overviewService: OverviewService,
    public dealCompanyOverviewService: DealCompanyOverviewService,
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
    this.extractData();
    this.customValuationAtEntryConfig = this.data.customValuationAtEntryConfig;
    this.getValuation();
    this.getCustomValuationAtEntry(this.dealId);
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  getValuation() {
    this.dealCompanyOverviewService.getValuationParams().subscribe((res) => {
      this.valuationParameters = [...res];
      this.valuationParameters.forEach((p) => {
        let valuation = undefined;
        if (this.multiples.valuationAtEntry != null)
          valuation = this.multiples.valuationAtEntry.find((el) => el.parameter.id == p.id);
        if (valuation != undefined) {
          this.dealvaluationAtEntry.push({
            id: valuation.id,
            label: p.value,
            parameter: p,
            value: valuation.value,
          });
        } else {
          this.dealvaluationAtEntry.push({
            label: p.value,
            parameter: p,
            value: 0,
          });
        }
      });
    });
  }

  getCustomValuationAtEntry(dealId: number) {
    this.dealCompanyOverviewService.getCustomValuationAtEntry(dealId).subscribe((res) => {
      if (res) {
        this.multiples.customValuationAtEntry = res;
      } else {
        this.multiples.customValuationAtEntry = new SubmittedForm();
      }
    });
  }

  save() {
    this.submitted = true;
    if (!this.validCustomValuation) return;
    if (this.invalidMultiplesSave) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.multiples.valuationAtEntry = [];
    this.overviewService.saveOverviewMultiples(this.dealId, this.multiples).subscribe((res) => {
      this.dataChangeEvent.emit(this.multiples);
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.SECTION,
      );
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
