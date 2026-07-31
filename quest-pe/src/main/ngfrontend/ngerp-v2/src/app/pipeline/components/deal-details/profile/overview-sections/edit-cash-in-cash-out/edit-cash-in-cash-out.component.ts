import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { EntityEnum, NotificationTypeEnum, OverviewFieldsConfigurationsMap, NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-cash-in-cash-out',
  templateUrl: './edit-cash-in-cash-out.component.html',
  styleUrls: ['./edit-cash-in-cash-out.component.css'],
})
export class EditCashInCashOutComponent extends OverviewFieldsUtilComponent implements OnInit {
  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public overviewService: OverviewService,
    public dealOverviewService: DealCompanyOverviewService,
    public parameterStorageService: ParameterStorageService,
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
  ngOnInit(): void {
    this.getParameters();
    this.extractData();
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  save() {
    if (!this.validCashInOutSave()) return;
    this.overviewService.saveOverviewCashIn(this.dealId, this.cashInOut).subscribe((res) => {
      this.dataChangeEvent.emit(this.cashInOut);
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
