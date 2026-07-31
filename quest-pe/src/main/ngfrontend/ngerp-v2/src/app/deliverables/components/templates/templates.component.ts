import { Component, OnInit, ViewChild } from '@angular/core';
import { ConfirmationDialogService, INTRO_CONFIG_DELIVERABLE, WindowConfigService, WindowService } from 'window-lib';
import { NotificationStatusEnum, PageQuery } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { Table } from 'primeng/table';
import { isNil } from 'lodash';
import { LARGE, MEDIUM, TableDirective } from 'utils-lib';
import { TemplateService } from '../../services/template.service';
import { Template } from '../../models/template';
import { AlterTemplateComponent } from './alter-template/alter-template.component';
import { TemplateBuilderComponent } from './template-builder/template-builder.component';
import { PermissionService } from 'src/app/utils/services/permission.service';
import { TranslateService } from '@ngx-translate/core';
import { TableUtil } from '../../../utils/models/table-util';
import { switchMap } from 'rxjs/operators';
import { Observable, Subject } from 'rxjs';
import { QTableConfig } from '../../QTableConfig';

@Component({
  selector: 'app-templates',
  templateUrl: './templates.component.html',
  styleUrls: ['./templates.component.css'],
})
export class TemplatesComponent implements OnInit {
  @ViewChild('table', { static: true }) table: Table;
  totalRecords: number;
  itemPerPage: number = 20;
  templateList: Template[] = [];
  cols: any[] = [];
  componentName: any;
  headers: any;
  currentPage: number = 1;
  tableDirective: TableDirective;
  tableUtil = new TableUtil(
    this.templateService.getTemplatePage,
    this.templateService.getTemplateTableColumns,
    null,
    QTableConfig.getFieldMapping(),
  );

  constructor(
    private globalMessageService: GlobalMessageService,
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private permissionService: PermissionService,
    private templateService: TemplateService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
    this.translateService.get('TABLE').subscribe((res) => {
      this.headers = res;
    });
  }

  ngOnInit() {
    this.loadTemplatePage();
  }

  loadTemplatePage(indexFirstItemPage?) {
    this.templateService.getTemplatePage(new PageQuery(this.currentPage, 20, this.currentPage)).subscribe((res) => {
      this.totalRecords = res['count'];
      this.setPage(res['results'], indexFirstItemPage / this.itemPerPage + 1);
    });
  }

  setPage(results, page) {
    let index: number = (page - 1) * this.itemPerPage;
    results.map((template) => {
      this.templateList[index] = template;
      index++;
    });
  }

  openAddTemplateWindow() {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.addTemplate;
    this.windowService
      .openWindowDeprecated(
        AlterTemplateComponent,
        null,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_NEW_TEMPLATE),
      )
      .then((window) =>
        window.onDataChange.subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'New template saved',
            'Success',
          );
          this.tableDirective.reloadTable();
        }),
      );
  }

  openTemplateWindow(template: Template) {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.templateWindow;
    this.windowService.openWindowDeprecated(
      TemplateBuilderComponent,
      { template },
      this.windowConfigService.createConfig(windowConf, `Template: ${template.name}`),
    );
  }

  openEditTemplateWindow(template: Template, isClone?: boolean) {
    let windowConf = { ...MEDIUM };
    windowConf.tutoInfo = INTRO_CONFIG_DELIVERABLE.cloneTemplate;
    this.windowService
      .openWindowDeprecated(
        AlterTemplateComponent,
        { template, isClone: !isNil(isClone) ? isClone : false },
        this.windowConfigService.createConfig(
          windowConf,
          isClone ? this.componentName.CLONE_TEMPLATE : this.componentName.EDIT_NEW_TEMPLATE,
        ),
      )
      .then((window) =>
        window.onDataChange.subscribe(() => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            isClone ? 'Template Cloned' : 'Template updated',
            'Success',
          );
          this.tableDirective.reloadTable();
        }),
      );
  }

  hasPermission(operation: string) {
    return this.permissionService.hasPermission(operation);
  }

  deleteTemplate(template: Template) {
    this.confirmationDialogService.displayConfirmModal('Do you want really to delete this template').subscribe(() => {
      this.templateService.deleteTemplate(template.id).subscribe((res) => {
        this.globalMessageService.customNotificationPopupGenerator(
          NotificationStatusEnum.Success,
          'Template had been successfully deleted',
          'Success',
        );
        this.tableDirective.reloadTable();
        let index = this.templateList.findIndex((a) => a.id == template.id);
        this.templateList.splice(index, 1);
      });
    });
  }
}
