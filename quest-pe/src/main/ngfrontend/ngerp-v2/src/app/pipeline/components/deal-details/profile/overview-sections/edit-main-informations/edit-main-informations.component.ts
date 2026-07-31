import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { NotificationStatusEnum, OverviewFieldsConfigurationsMap } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { OverviewFieldsState } from 'src/app/pipeline/models/overview-fields-state';
import { OverviewParameters } from 'src/app/pipeline/models/overview-parameters';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { DealOverviewIndicatorsDialogComponent } from '../../deal-overview-indicators-dialog/deal-overview-indicators-dialog.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-main-informations',
  templateUrl: './edit-main-informations.component.html',
  styleUrls: ['./edit-main-informations.component.css'],
})
export class EditMainInformationsComponent extends OverviewFieldsUtilComponent implements OnInit {
  @ViewChild('overview') overviewComponent: DealOverviewIndicatorsDialogComponent;
  dealId: number;
  overviewFieldsState: OverviewFieldsState = new OverviewFieldsState();
  parameters: OverviewParameters = new OverviewParameters();
  submitted: boolean;

  constructor(
    public globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    public dealOverviewService: DealCompanyOverviewService,
    public overviewService: OverviewService,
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
    console.log('***data***', this.data);
    this.isMainInformtions = true;
    this.getParameters();
    this.extractData();
    this.overviewFieldsKeysConfiguration = OverviewFieldsConfigurationsMap.FieldPROPERTYTOKEY;
    this.configurableKeyDatesFieldsMap = this.data.configurableKeyDatesFieldsMap;
    this.getCompanyKeyDate();
    this.getCompanyProfileFields();
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  async save() {
    if (!this.validateAllSections()) return;
    let overview = await this.overviewComponent.getOverview();
    if (overview == null) {
      return;
    }
    await this.saveAllSectionsWithoutEmitting();
    this.dealOverviewService.saveOverviewIndicators(overview).subscribe((res) => {
      this.dataChangeEvent.emit(this.overviewComponent.dealShortcut);
      this.closeEvent.emit();
    });
  }

  updateDealShortcut() {
    this.overviewComponent.dealShortcut.firstInvestmentEntity = this.mainInformations.firstInvestmentEntity;
  }
}
