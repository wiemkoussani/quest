import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { DealCompanyOverviewService } from 'src/app/pipeline/services/deal-company-overview.service';
import { OverviewService } from 'src/app/pipeline/services/overview.service';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { OverviewFieldsUtilComponent } from '../../overview-fields/overview-fields-util/overview-fields-util.component';
import { ParameterStorageService } from 'src/app/utils/services/parameter-storage.service';
import { isNil } from 'lodash';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-edit-main-terms',
  templateUrl: './edit-main-terms.component.html',
  styleUrls: ['./edit-main-terms.component.css'],
})
export class EditMainTermsComponent extends OverviewFieldsUtilComponent implements OnInit {
  hasUpdateAccess: boolean = true;
  isSaving: boolean = false;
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
    this.getCompanyProfileFields();
  }

  async save() {
    if (this.isSaving) {
      return;
    }
    this.submitted = true;
    if (!this.validateDynamicMainTerms() || !this.validateMainTerms()) return;
    this.isSaving = true;
    await this.overviewService.saveOverviewMainTerms(this.companyId, this.dealId, this.overviewMainTerms).subscribe(
      (res) => {
        this.isSaving = false;
        this.overviewMainTerms = res;
        this.dataChangeEvent.emit(this.overviewMainTerms);
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Save,
          EntityEnum.SECTION,
        );
        this.closeEvent.emit();
      },
      (error) => {
        this.isSaving = false;
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Error,
          NotificationTypeEnum.Save,
          EntityEnum.SECTION,
        );
      },
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  hasUpdateOperationAccess(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
}
