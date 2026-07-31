import { Component, ElementRef, Input, OnInit, Renderer2 } from '@angular/core';
import { ProcessArtifact } from '../../models/process-artifact';
import { WindowService, WindowConfigService, ConfirmationDialogService } from 'window-lib';
import { ProcessArtifactsDetailsComponent } from '../process-artifacts-details/process-artifacts-details.component';
import { ProcessArtifactParameters } from '../../models/process-artifact-parameters';
import { Portfolio } from '../../../portfolio-company/models/portfolio';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ComponentIdentifierForVisibilityEnum, STableConfig, TableColumn, TeamMember } from 'models-lib';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { TranslateService } from '@ngx-translate/core';
import { TableColumnsProcessBuilderService } from '../../services/table-columns-process-builder.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';

@Component({
  selector: 'app-process-artifact-details',
  templateUrl: './process-artifacts-list.component.html',
  styleUrls: ['./process-artifacts-list.component.css'],
})
export class ProcessArtifactsListComponent extends AuditComponent implements OnInit {
  @Input() artifacts: ProcessArtifact[] = [];
  @Input() parameters: ProcessArtifactParameters = new ProcessArtifactParameters();
  overlayPanelArtifact: ProcessArtifact;
  translateData: any;

  tableColumns = TableColumnsProcessBuilderService.getTableColumns();
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  constructor(
    private translateService: TranslateService,
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('DELETION').subscribe((res) => {
      this.translateData = res;
    });
  }

  ngOnInit() {
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.PROCESS_BUILDER_STABLE,
      this.tableColumns,
    );
  }
  openAddArtifactWindow() {
    this.windowService
      .openWindowDeprecated(
        ProcessArtifactsDetailsComponent,
        { parameters: this.parameters },
        this.windowConfigService.createConfig({ width: 550 }, 'New Document'),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          this.artifacts.push(res);
        }),
      );
  }

  showPanel($event: MouseEvent, artifact: ProcessArtifact, op: OverlayPanel) {
    this.overlayPanelArtifact = artifact;
    op.toggle(event);
  }
  openEditArtifactWindow(artifact: ProcessArtifact) {
    this.windowService
      .openWindowDeprecated(
        ProcessArtifactsDetailsComponent,
        { parameters: this.parameters, artifact },
        this.windowConfigService.createConfig({ width: 550 }, 'New Document'),
      )
      .then((window) =>
        window.onDataChange.subscribe((res) => {
          Object.assign(artifact, res);
        }),
      );
  }
  deleteArtifact(artifact: ProcessArtifact) {
    this.confirmationDialogService.displayConfirmModal(this.translateData.DELETE_DOCUMENT_DEFINITION).subscribe(() => {
      this.artifacts.splice(this.artifacts.indexOf(artifact), 1);
    });
  }
  extractRolesLabelList(teamMembers: TeamMember[], type: 'uploader' | 'validator') {
    if (teamMembers != null) {
      const labelValidators = teamMembers.map((member) => `${this.generateUserIcon(type)} ${member.label}`);
      return labelValidators.join('<br>');
    }
  }
  generateUserIcon(type: 'uploader' | 'validator') {
    if (type == 'uploader') return "<i class='fas fa-user-edit' style='color: #62696b'></i> ";
    return "<i class='fas fa-user-check' style='color: #62696b'></i> ";
  }
  updateTableColumnVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.PROCESS_BUILDER_STABLE)
      .subscribe();
  }
}
