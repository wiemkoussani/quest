import { Component, OnInit, Input } from '@angular/core';
import { PhaseHistoryService } from '../../../../services/phase-history.service';
import { WorkflowDetails } from '../../../../models/workflow-details';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ComponentIdentifierForVisibilityEnum, STableConfig, TableColumn } from 'models-lib';
import { TableColumnPhaseHistoryService } from '../../../../services/table-column-phase-history.service';
import { TableColumnEditorBackendService } from '../../../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-workflow-details',
  templateUrl: './workflow-details.component.html',
  styleUrls: ['./workflow-details.component.css'],
})
export class WorkflowDetailsComponent implements OnInit {
  @Input() data: any;

  columns: string[];
  request: WorkflowDetails = new WorkflowDetails();
  validated: boolean = false;

  workflowDetails: WorkflowDetails[];
  validationClass: { true: string; null: string };
  statusList: any;

  tableColumns = TableColumnPhaseHistoryService.getPhaseHistoryTableColumns();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  constructor(
    private phaseHistoryService: PhaseHistoryService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
  ) {
    this.columns = ['Requested status', 'Date', 'Applicant'];
    this.workflowDetails = [];
    this.validationClass = {
      true: 'check',
      null: 'ban',
    };

    this.statusList = {
      IDENTIFIED: 'Identified',
      SCREENING_COMMITTEE: 'Sc.Committee',
      TERM_SHEET: 'Term Sheet',
      DUE_DILIGENCE: 'Due Diligence',
      SIGNING: 'Signing',
      IN_PORTFOLIO: 'In Portfolio',
      EXITED: 'Exited',
    };
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.PHASE_HISTORY_STABLE,
      this.tableColumns,
    );
    this.phaseHistoryService.getDealWorkflowDetails(this.data.dealId, this.validated).subscribe((res) => {
      this.workflowDetails = res;
    });
  }

  showPanel(event, request: any, overlaypanel: OverlayPanel) {
    this.request = request;
    overlaypanel.toggle(event);
  }
  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.PHASE_HISTORY_STABLE)
      .subscribe();
  }
}
