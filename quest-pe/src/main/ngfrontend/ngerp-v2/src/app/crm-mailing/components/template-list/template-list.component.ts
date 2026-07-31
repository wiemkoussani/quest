import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { TemplateService } from '../../services/template/template.service';
import { Template } from '../../models/template';
import {
  ConfirmationDialogService,
  INTRO_CONFIG_ADMINISTRATION,
  WindowConfigService,
  WindowService,
  WindowUtil,
} from 'window-lib';
import { TemplateEditorComponent } from '../template-editor/template-editor.component';
import { LARGE, MEDIUM, X_SMALL } from 'utils-lib';
import { TemplateGalleryComponent } from '../template-gallery/template-gallery.component';
import { TemplatePreviewComponent } from '../template-preview/template-preview.component';
import { ComponentIdentifierForVisibilityEnum, NotificationStatusEnum, STableConfig, TableColumn } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { TableColumnMassMailingService } from '../../services/template/table-column-mass-mailing.service';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnFilterUtilService } from '../../../utils/services/table/TableColumnFilterUtilService';
import { TEMPLATE_GALLERY_CONFIG } from '../../crm-mailing-config';

@Component({
  selector: 'app-template-list',
  templateUrl: './template-list.component.html',
  styleUrls: ['./template-list.component.css'],
})
export class TemplateListComponent implements OnInit {
  templates: Template[] = [];
  readOnly: boolean = false;
  selectedTemplateId: number;

  CUSTOMIZED_TYPE = 'CUSTOMIZED';

  tableColumns = TableColumnMassMailingService.getMassMailingTableColumns();

  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };
  @Input() data: any;
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  constructor(
    private tableColumnEditorBackendService: TableColumnEditorBackendService,
    private tableColumnFilterUtilService: TableColumnFilterUtilService,
    private templateService: TemplateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
  ) {}

  ngOnInit(): void {
    this.tableColumns = this.getTableColumnsDynamically();
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.MASS_MAILING_STABLE,
      this.tableColumns,
    );
    this.loadTemplates();
  }
  getTableColumnsDynamically() {
    if (this.data?.readOnly) {
      this.readOnly = this.data?.readOnly;
      return this.tableColumnFilterUtilService.removeElementWithKeyEqual(this.tableColumns, 'header', [
        'Update',
        'Delete',
      ]);
    }

    return this.tableColumnFilterUtilService.removeElementWithKeyEqual(this.tableColumns, 'header', ['Select ']);
  }

  loadTemplates() {
    this.templateService.getTemplatesNotGalleryByType(this.CUSTOMIZED_TYPE).subscribe((templates) => {
      this.templates = templates;
    });
  }

  OnDeleteTemplate(id: any, templateName: any): void {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete this template('${templateName}') ?`)
      .subscribe(() => {
        this.templateService.OnDeleteTemplate(id).subscribe(() => {
          const idx = this.templates.findIndex((c) => c.id === id);
          this.templates.splice(idx, 1);
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            `Template ${templateName} deleted`,
          );
          this.dataChangeEvent.emit({ change: true });
          this.closeEvent.emit();
        });
      });
  }

  preview(id: any) {
    this.windowService.openWindow(
      TemplatePreviewComponent,
      { templateId: id },
      this.windowConfigService.createConfig(X_SMALL, 'save'),
    );
  }

  updateTemplate(template: Template) {
    let data = { templateId: template.id, type: 'CUSTOMIZED' };
    this.windowService
      .openWindow(TemplateEditorComponent, data, this.windowConfigService.createConfig(LARGE, 'save'))
      .then((editorWindow) => {
        editorWindow.onDataChange.subscribe(() => {
          this.loadTemplates();
          this.dataChangeEvent.emit({ change: true });
          this.closeEvent.emit();
        });
      });
  }

  addNewTemplate() {
    let windowConf = { ...TEMPLATE_GALLERY_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.templateGallery;
    this.windowService
      .openWindow(
        TemplateGalleryComponent,
        this.CUSTOMIZED_TYPE,
        this.windowConfigService.createConfig(windowConf, 'save'),
      )
      .then((galleryWindow) => {
        galleryWindow.onDataChange.subscribe(() => {
          this.loadTemplates();
          this.dataChangeEvent.emit({ change: true });
          galleryWindow.close(true);
        });
      });
  }

  handleSelect2(templateId: number) {
    this.selectedTemplateId = templateId;
  }

  selectInWizard() {
    if (this.selectedTemplateId) {
      return this.selectedTemplateId;
    }
  }

  openTemplateListEditMode() {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.templateList;
    this.windowService
      .openWindow(TemplateListComponent, null, this.windowConfigService.createConfig(windowConf, 'Template List'))
      .then((templateListEditMode) => {
        templateListEditMode.onDataChange.subscribe(() => {
          this.loadTemplates();
        });
      });
  }

  updateVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.MASS_MAILING_STABLE)
      .subscribe();
  }
}
