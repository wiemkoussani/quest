import { Component, ElementRef, OnInit, Renderer2 } from '@angular/core';
import { Stakeholder } from '../../../../../models/stakeholder';
import {
  CustomFormVisibilityMap,
  Parameter,
  SubModuleScopeEnum,
  WindowDisplayConfiguration,
  NotificationStatusEnum,
  NotificationTypeEnum,
  EntityEnum,
} from 'models-lib';
import { SearchService } from '../../../../../../utils/services/search.service';
import { DealCompanyOverviewService } from '../../../../../services/deal-company-overview.service';
import { isNil } from 'lodash';
import { PipelineService } from '../../../../../services/pipeline.service';
import { TranslateService } from '@ngx-translate/core';
import { UploadService } from '../../../../../../utils/services/upload.service';
import { CustomSearchEntityEnum, AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../../utils/services/shared-audit.service';
import { GlobalMessageService } from '../../../../../../utils/services/global-message.service';
import { FormBuilderService } from 'src/app/custom-form/services/form-builder.service';
import { CustomFormVisibilityService } from 'src/app/custom-form/services/custom-form-visiblity.service';

@Component({
  selector: 'app-deal-stakeholder',
  templateUrl: './deal-stakeholder.component.html',
  styleUrls: ['./deal-stakeholder.component.css'],
  providers: [CustomFormVisibilityService],
})
export class DealStakeholderComponent extends AuditComponent implements OnInit {
  stakeholder: Stakeholder = new Stakeholder();
  dealStakeholderRoles: Parameter[] = [];
  dealId: number;
  windowDisplayConfig: WindowDisplayConfiguration;
  submitted = false;
  entries: any[] = [];
  translation: any;
  profilePicture: string | ArrayBuffer;
  searchingList: CustomSearchEntityEnum[] = [
    CustomSearchEntityEnum.COMPANY,
    CustomSearchEntityEnum.USER,
    CustomSearchEntityEnum.CONTACT,
    CustomSearchEntityEnum.INVESTOR,
  ];

  validCustomFields: boolean = true;
  customFormVisibilityMap: CustomFormVisibilityMap = new CustomFormVisibilityMap();
  constructor(
    public searchService: SearchService,
    private dealCompanyOverviewService: DealCompanyOverviewService,
    private globalMessageService: GlobalMessageService,
    public pipelineService: PipelineService,
    private translationService: TranslateService,
    private uploadService: UploadService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private formBuilderService: FormBuilderService,
    private customFormVisibilityService: CustomFormVisibilityService,
  ) {
    super(sharedService);
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }

  ngOnInit() {
    this.dealId = this.data.dealId;

    if (!isNil(this.data.stakeholder)) this.stakeholder = this.data.stakeholder;

    if (!isNil(this.data.role)) this.stakeholder.role = this.data.role;

    this.initVisibilityMap();

    this.getDealStakeholderRoles();
    this.translationService.get('COMPANY').subscribe((tr) => (this.translation = tr));
  }

  getDealStakeholderRoles() {
    this.dealCompanyOverviewService.getDealStakeholderRoles().subscribe((res) => {
      this.dealStakeholderRoles = [...res];
    });
  }

  isValidSave() {
    if (
      !isNil(this.stakeholder.role) &&
      !isNil(this.stakeholder.stakeholderInfo) &&
      this.validCustomFields
    )
      return true;
    return false;
  }

  save(invalidForm: Boolean) {
    this.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    if (this.isValidSave()) {
      this.pipelineService.saveDealStakeholders(this.dealId, this.stakeholder).subscribe(
        (res) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Success,
            NotificationTypeEnum.Save,
            EntityEnum.STAKEHOLDER,
          );
          this.dataChangeEvent.emit(res);
          this.closeEvent.emit();
        },
        (error) => {
          this.globalMessageService.NotificationPopupGenerator(
            NotificationStatusEnum.Error,
            NotificationTypeEnum.Save,
            EntityEnum.STAKEHOLDER,
          );
        },
      );
    }
  }
  onModelChange(value) {
    this.stakeholder.stakeholderInfo = value;
  }

  cancel() {
    this.closeEvent.emit();
  }

  initVisibilityMap() {
    let stakeholder = new Stakeholder();
    stakeholder.submittedForm = this.stakeholder.submittedForm;
    stakeholder.role = this.stakeholder.role;
    this.customFormVisibilityService
      .getUpdatedCustomFormVisibilityMapInstantlyByCustomTabViewId(this.data.customTabView.id, stakeholder)
      .subscribe(
        (res) => (this.customFormVisibilityMap = res),
        (error) => console.log(error),
      );
  }

  updateVisibilityMap() {
    let stakeholder = new Stakeholder();
    stakeholder.submittedForm = this.stakeholder.submittedForm;
    stakeholder.role = this.stakeholder.role;
    this.customFormVisibilityService.getUpdatedCustomFormVisibilityMapBuCustomTabViewId(
      this.data.customTabView.id,
      stakeholder,
      (res) => (this.customFormVisibilityMap = res),
    );
  }
}
