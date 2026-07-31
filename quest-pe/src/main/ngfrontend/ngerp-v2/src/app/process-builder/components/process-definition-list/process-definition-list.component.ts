import { Component, OnInit } from '@angular/core';
import { TableUtil } from 'src/app/utils/models/table-util';
import { TableConfig } from '../../process-builder.config';
import { ProcessBuilderService } from '../../services/process-builder.service';
import { TableDirective, LARGE, MEDIUM } from 'utils-lib';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  INTRO_CONFIG_FUNDRAISING,
} from 'window-lib';
import { ProcessDefinitionDetailsComponent } from '../process-definition-details/process-definition-details.component';
import { ProcessDefinition } from '../../models/process-definition';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { TranslateService } from '@ngx-translate/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-process-definition-list',
  templateUrl: './process-definition-list.component.html',
  styleUrls: ['./process-definition-list.component.css'],
})
export class ProcessDefinitionListComponent implements OnInit {
  tableUtil = new TableUtil(
    this.processService.loadProcessDefinition,
    TableConfig.getProcessTableColumns,
    null,
    TableConfig.getFieldMapping(),
  );
  tableDirective: TableDirective;
  processDefinitionList: ProcessDefinition[] = [];
  processDefinition: ProcessDefinition;
  processLabel: string;
  translateData: any;
  translateDataWorkflow: any;
  processTranslation: any;
  constructor(
    private processService: ProcessBuilderService,
    private windowService: WindowService,
    private confirmationDialogService: ConfirmationDialogService,
    private windowConfigService: WindowConfigService,
    private featureToggleService: FeatureToggleService,
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
  ) {
    this.translateService.get('WORKFLOW').subscribe((res) => {
      this.translateDataWorkflow = res;
    });
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
    this.translateService.get('PROCESS_DEFINITION_DETAIL').subscribe((res) => {
      this.processTranslation = res;
    });
  }

  ngOnInit() {
    this.processLabel = this.translateDataWorkflow.WORKFLOW_PROCESS;
  }

  remove(process) {
    this.confirmationDialogService
      .displayConfirmModal(`${this.translateData.DELETE_THIS}${this.processLabel} ?`)
      .subscribe(() => {
        this.processService.removeProcessDefinition(process.id).subscribe(() => this.tableDirective.reloadPage());
      });
  }

  openAddProcessWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addProcessBuilder;
    this.windowService
      .openWindowDeprecated(
        ProcessDefinitionDetailsComponent,
        null,
        this.windowConfigService.createConfig(windowConf, `New ${this.processLabel}`),
      )
      .then((window) => {
        window.onDataChange.subscribe((addedProcess) => {
          if (addedProcess) {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              this.processTranslation.ADD_PROCESS,
              'pocessToastr',
            );
          }
        });
        window.onClose.subscribe(() => {
          this.tableDirective.reloadPage();
        });
      });
  }

  openEditProcessWindow(processDefinition: ProcessDefinition) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.addProcessBuilder;
    this.processService.getProcessDefinitionById(processDefinition.id).subscribe((res) => {
      this.processDefinition = res;
      if (!isNil(this.processDefinition)) {
        this.windowService
          .openWindowDeprecated(
            ProcessDefinitionDetailsComponent,
            { processDefinition: res },
            this.windowConfigService.createConfig(windowConf, `Edit ${this.processLabel}`),
          )
          .then((window) => {
            window.onDataChange.subscribe((editedProcess) => {
              if (editedProcess) {
                console.log(editedProcess);
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  this.processTranslation.EDIT_PROCESS,
                );
              }
            });
            window.onClose.subscribe(() => {
              this.tableDirective.reloadPage();
            });
          });
      }
    });
  }

  viewHistory(processDefinition: ProcessDefinition) {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: processDefinition, entityName: EntityAuditEnum.PROCESS_DEFINITION };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  showPanel(event, overlaypanel: OverlayPanel) {
    overlaypanel.toggle(event);
  }
}
