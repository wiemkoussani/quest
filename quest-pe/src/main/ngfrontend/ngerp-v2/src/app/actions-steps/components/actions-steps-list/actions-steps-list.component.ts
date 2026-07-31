import { AfterViewInit, Component, ElementRef, Input, OnInit, Renderer2, ViewChild } from '@angular/core';
import { Action } from 'src/app/actions-steps/models/action';
import { ActionsStepsDialogComponent } from '../actions-steps-dialog/actions-steps-dialog.component';
import { isNil } from 'lodash';
import { ActionsStepsService } from '../../services/actions-steps.service';
import { NotificationStatusEnum, EntityAuditEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_PIPELINE,
  WindowConfigService,
  WindowService,
} from 'window-lib';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { Table } from 'primeng/table';
import { AuditComponent, FilterService } from 'utils-lib';
import { noop, Observable } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { REVISIONS_LIST_CONFIG } from 'src/app/utils/config/audits.config';
import { RevisionsListComponent } from 'src/app/utils/components/revisions-list/revisions-list.component';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';

@Component({
  selector: 'app-actions-steps-list',
  templateUrl: './actions-steps-list.component.html',
  styleUrls: ['./actions-steps-list.component.css'],
})
export class ActionsStepsListComponent extends AuditComponent implements OnInit, AfterViewInit {
  @ViewChild('ActionTable') table: Table;
  @Input() data: any;
  @Input() actions: Action[];
  hasUpdateAccess: boolean = true;
  filterWord: string;
  filterFields: any[] = ['actionDate', 'note', 'comment', 'owner', 'progress'];
  componentName: any;
  revisionId = 0;

  constructor(
    private actionsStepsService: ActionsStepsService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private filterService: FilterService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    public featureToggleService: FeatureToggleService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    console.log(this.data);

    !isNil(this.data.isDeleted) && this.data.entityName == 'company'
      ? this.getDeletedActions()
      : !isNil(this.data.dealId) || !isNil(this.data.companyId)
      ? this.getActions()
      : noop();
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  getActions() {
    console.log(this.data);
    this.actions = [];
    (!isNil(this.data.dealId)
      ? this.getDealActionsAtSpecificRevision(this.data.dealId, this.data.revisionId)
      : this.getCompanyActionsAtSpecificRevision(this.data.companyId, this.data.revisionId)
    ).subscribe((res) => {
      this.actions = [...res];
    });
  }
  getCompanyActionsAtSpecificRevision(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.actionsStepsService.getCompanyActions(id);
    }
    return this.actionsStepsService.getCompanyActionsAtSpecificRevision(id, revisionId);
  }
  getDealActionsAtSpecificRevision(id, revisionId): Observable<any> {
    if (isNil(revisionId)) {
      return this.actionsStepsService.getActions(this.data.dealId);
    }
    return this.actionsStepsService.getActionsAtSpecificRevision(this.data.dealId, this.data.revisionId);
  }

  addAction() {
    let windowConf = { ...ACTIONS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addAction;
    let data: any = { dealId: this.data.dealId, companyId: this.data.companyId, isAddMode: true };
    this.windowService
      .openWindowDeprecated(
        ActionsStepsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_ACTION),
      )
      .then((addActionWindow) => {
        addActionWindow.onDataChange.subscribe((res) => {
          this.actions.push(res);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Action saved',
            'Success',
          );
        });
      });
  }

  editAction(action) {
    let windowConf = { ...ACTIONS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addAction;
    let editIndex = this.actions.indexOf(action);
    let data: any = {
      ...this.data,
      dealId: this.data.dealId,
      compayId: this.data.companyId,
      isEditMode: true,
      action: Object.assign(new Action(), action),
    };
    this.windowService
      .openWindowDeprecated(
        ActionsStepsDialogComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_ACTION),
      )
      .then((editActionWindow) => {
        editActionWindow.onDataChange.subscribe((res) => {
          this.actions[editIndex] = res;
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Action saved',
            'Success',
          );
        });
      });
  }

  deleteAction(action: any, index: number) {
    this.confirmationDialogService.displayConfirmModal('Do you really want to delete this action ?').subscribe(() => {
      if (!isNil(action.id)) {
        this.actionsStepsService.deleteAction(action.id).subscribe((res) => {
          if (!isNil(this.data.dealId) || !isNil(this.data.companyId)) this.getActions();
          else this.actions.splice(index, 1);

          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Action deleted',
            'Success',
          );
        });
      } else {
        this.actions.splice(index, 1);
      }
    });
  }

  filterDataPage() {
    if (this.filterWord.length != 0) {
      let duplicateInvestors: Action[] = this.table.first != 0 ? this.actions.slice(0, this.table.first) : [];
      let page: Action[] = this.actions.slice(this.table.first, this.table.first + 5);
      let filteredObjects: any[] = this.filterService.filter(page, this.filterFields, this.filterWord);
      filteredObjects.map((entry) => {
        duplicateInvestors.push(entry);
      });
      this.table.value = duplicateInvestors;
      this.table.totalRecords = this.actions.length;
    } else {
      this.table.value = this.actions;
      this.table.totalRecords = this.actions.length;
    }
  }

  onPageChange(event) {
    if (!isNil(this.filterWord)) {
      this.filterWord = null;
      this.table.value = this.actions;
      this.table.totalRecords = this.actions.length;
    }
  }

  editDblClickEventHandler(action) {
    this.hasUpdateAccessOperation() ? this.editAction(action) : noop();
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }
  viewHistory(action?) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    const data = { entity: action, entityName: EntityAuditEnum.ACTION };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  private getDeletedActions() {
    this.actions = [];
    this.actionsStepsService.getDeletedCompanyActions(this.data.companyId, this.data.revisionId).subscribe((res) => {
      this.actions = [...res];
    });
  }
}
