import { Component, ElementRef, OnInit, Output, Renderer2 } from '@angular/core';
import { CompanyStatusDefinition } from '../../models/company-status-definition';
import { WorkflowService } from '../../services/workflow.service';
import { SelectItem } from 'primeng/api';
import { isNil, isUndefined } from 'lodash';
import { CompanyStatusConfig, EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { WindowService, WindowConfigService } from 'window-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';

@Component({
  selector: 'app-company-status',
  templateUrl: './company-status.component.html',
  styleUrls: ['./company-status.component.css'],
})
export class CompanyStatusComponent extends AuditComponent implements OnInit {
  @Output() closeEvent;
  cols = [
    { field: 'Company Status', header: 'Company Status', width: '30%' },
    { field: 'Statuses', header: 'Statuses', width: '45%' },
    { field: 'Deal Cardinality', header: 'Deal Cardinality', width: '25%' },
  ];
  dealCardinalityList: SelectItem[] = [
    { label: 'All deals', value: 'ALL' },
    { label: 'At least one deal', value: 'ONE' },
  ];
  companyStatusDefinition: CompanyStatusDefinition = new CompanyStatusDefinition();
  statusesOptions: SelectItem[] = [];
  statusList: any;
  customWorkflowId: number;
  workflowDefinitionId: number;
  concreteStatusList: any[] = [
    { label: 'Pipeline', value: 'PIPELINE' },
    { label: 'In Portfolio', value: 'IN_PORTFOLIO' },
    { label: 'Exited', value: 'EXITED' },
    { label: 'Dead', value: 'DEAD' },
  ];
  companyStatusList: any[] = [
    { label: 'Identified', value: 'IDENTIFIED' },
    { label: 'Pipeline', value: 'PIPELINE' },
    { label: 'In Portfolio', value: 'IN_PORTFOLIO' },
    { label: 'Exited', value: 'EXITED' },
  ];

  constructor(
    private workflowService: WorkflowService,
    private globalMessageService: GlobalMessageService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
  }
  addCompanyStatusConfig() {
    this.companyStatusDefinition.companyStatusConfigList.push(new CompanyStatusConfig());
  }

  ngOnInit() {
    this.workflowService.getLastCompanyStatusDefinition().subscribe((res) => (this.companyStatusDefinition = res));
  }

  viewHistory() {
    let title = 'Revisions';
    var data = {
      entity: this.companyStatusDefinition,
      entityName: EntityAuditEnum.COMPANY_STATUS_DEFINITION,
      statusesOptions: this.statusesOptions,
    };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  save() {
    this.companyStatusDefinition.companyStatusConfigList.forEach((config, index) => {
      config.priority = index;
    });
    this.workflowService.updateCompanyStatusDefinition(this.companyStatusDefinition).subscribe((res) => {
      this.companyStatusDefinition = res;
      this.workflowService.emitWorkflowVersionChange();
      this.workflowService.refreshNewSnapshot();
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Company status saved',
        'Success',
      );
    });
  }

  cancel() {
    this.closeEvent.emit();
  }

  dropConfig(event: CdkDragDrop<any>) {
    if (event.container === event.previousContainer) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }
  }
  removeCompanyStatusConfig(index) {
    this.companyStatusDefinition.companyStatusConfigList.splice(index, 1);
  }
}
