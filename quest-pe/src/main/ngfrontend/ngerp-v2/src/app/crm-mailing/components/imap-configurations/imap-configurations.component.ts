import { Component, OnInit } from '@angular/core';
import { ConfirmationDialogService, WindowConfigService, WindowService } from 'window-lib';
import { TableConfig } from '../../services/imap-config/imap-config.config';
import { TableUtil } from 'models-lib';
import { ImapConfigService } from '../../services/imap-config/imap-config.service';
import { ADD_DOCUMENT_CONFIG, ADD_DOCUMENT_CONFIG_GED, TableDirective } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';
import { AddImapConfigurationComponent } from '../add-imap-configuration/add-imap-configuration.component';
import { ImapConfig } from '../../models/ImapConfig';

@Component({
  selector: 'app-imap-configurations',
  templateUrl: './imap-configurations.component.html',
  styleUrls: ['./imap-configurations.component.css'],
})
export class ImapConfigurationsComponent implements OnInit {
  configurationsList: ImapConfig[] = [];
  tableUtil;
  tableDirective: TableDirective;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private imapConfigService: ImapConfigService,
    private translateService: TranslateService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.getConfigurationsList();
  }

  getConfigurationsList() {
    this.tableUtil = new TableUtil(
      this.imapConfigService.getConfigurationsList,
      this.imapConfigService.getConfigTableColumns,
      null,
      TableConfig.getFieldMapping(),
    );
  }
  add() {
    this.editConfig();
  }
  editConfig(item?) {
    let windowConf = item != null ? { ...ADD_DOCUMENT_CONFIG } : { ...ADD_DOCUMENT_CONFIG_GED };
    let translateData;
    this.translateService.get('IMAP_CONFIG').subscribe((res) => {
      translateData = res;
    });
    let title = item != null ? translateData.EDIT_IMAP_CONFIG : translateData.ADD_IMAP_CONFIG;
    let data: ImapConfig = item ? item : null;

    this.windowService
      .openWindow(AddImapConfigurationComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((res) => {
          this.tableDirective.reloadPage();
        });
      });
  }

  onDefaultConfigChange(value: boolean, item: any): void {
    item.defaultConfig = value;
    this.imapConfigService.saveConfig(item).subscribe((res) => {
      this.tableDirective.reloadTable();
    });
  }

  deleteConfig(item) {
    this.confirmationDialogService.displayConfirmModal('Are you sure you want to proceed delete ?').subscribe(() => {
      this.imapConfigService.deleteConfig(item.id).subscribe(() => {
        this.tableDirective.reloadTable();
      });
    });
  }
}
