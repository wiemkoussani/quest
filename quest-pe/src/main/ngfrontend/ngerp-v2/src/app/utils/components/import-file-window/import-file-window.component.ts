import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { Window, WindowService, WindowConfigService, INTRO_CONFIG_ADMINISTRATION } from 'window-lib';
import { MetricFilter } from '../../../deliverables/models/metric-filter';
import { ImportUtil } from '../../modules/dynamic-file-import/utils/importUtil';
import { ImportService } from '../../services/import.service';
import { DynamicImportData } from '../../modules/dynamic-file-import/models/dynamicImportData';
import { ImportWizardComponent } from '../../modules/dynamic-file-import/components/import-wizard/import-wizard.component';
import { IMPORT_LARGE } from '../import-file/import-window-config';
import { ImportInfoEnum } from '../../modules/dynamic-file-import/models/importInfoEnum';
import { OutlookContactImportComponent } from '../import-contact-from-google-and-outlook/outlook-contact-import/outlook-contact-import.component';
import { GoogleContactImportComponent } from '../import-contact-from-google-and-outlook/google-contact-import/google-contact-import.component';
import { LARGE } from 'utils-lib';
import { TranslateService } from '@ngx-translate/core';

@Component({
  selector: 'app-import-file-window',
  templateUrl: './import-file-window.component.html',
  styleUrls: ['./import-file-window.component.css'],
})
export class ImportFileWindowComponent extends Window implements OnInit {
  @Input() type: string;
  @Input() isDynamic: boolean;
  @Input() category: string;
  @Input() filter: MetricFilter;
  @Input() shareHoldingData: string;
  @Output() refresh: EventEmitter<any> = new EventEmitter<any>();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent: EventEmitter<any> = new EventEmitter();
  importUtil: ImportUtil;
  importFile: any;
  fileName: string;
  progressValue: number;
  isTemplate: boolean = null;
  fileId: number;
  relatedData: string;
  hasBaseDropZoneOver: boolean = false;
  translateItems: any[];
  constructor(
    private translateService: TranslateService,
    public importService: ImportService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    super();
    this.importUtil = new ImportUtil();
  }
  ngOnInit(): void {
    this.translateService.get(['ESG', 'FUND', 'LINKS', 'TABLE', 'CONTACTS', 'FUND_ITEMS', 'DEAL']).subscribe((res) => {
      this.translateItems = res;
    });
  }

  isContactImport() {
    return this.data.importName == 'contacts';
  }
  fileOverBase(event: any): void {
    this.hasBaseDropZoneOver = true;
    event.preventDefault();
  }

  handleDrop(event, isTemplate) {
    this.hasBaseDropZoneOver = false;
    this.onFileDrop(event, isTemplate);
    event.preventDefault();
  }

  onFileDrop(event, isTemplate) {
    this.isTemplate = isTemplate;
    this.importFile = event.dataTransfer.files[0];
    event.dataTransfer.value = '';
    this.progressValue = 0;
  }

  onFileChange(event, isTemplate) {
    this.isTemplate = isTemplate;
    this.importFile = event.target.files[0];
    event.target.value = '';
    this.progressValue = 0;
  }

  deleteImportFile() {
    this.importFile = undefined;
    this.progressValue = 0;
  }

  importUploadedFile() {
    this.relatedData = this.data.type === 'SHAREHOLDING' ? this.shareHoldingData : this.category;
    if (this.isTemplate) {
      this.importService
        .importTemplateFile(this.type, this.importFile, this.relatedData, this.data.relatedId, this.filter)
        .subscribe((res) => {
          this.progressValue = 100;
          setTimeout(() => this.refresh.emit(true), 1500);
          setTimeout(() => this.closeWindow(), 1000);
        });
    } else if (!this.isTemplate) {
      this.importService.importFile(this.importFile).subscribe((res) => {
        this.progressValue = 100;
        setTimeout(() => this.refresh.emit(true), 1500);
        this.fileId = res;
        this.openFileUploadWizardWindow();
      });
    } else {
      return;
    }
  }

  openFileUploadWizardWindow() {
    let data = new DynamicImportData(
      -1,
      '',
      this.fileId,
      -1,
      this.type,
      {
        selectedFileColumns: [],
        selectedTemplateColumns: [],
      },
      [],
      [],
      this.relatedData,
      this.data.relatedId,
      this.filter,
    );
    this.windowService
      .openWindow(
        ImportWizardComponent,
        data,
        this.windowConfigService.createConfig(
          IMPORT_LARGE,
          this.importUtil.getImportInfo(this.type, ImportInfoEnum.WIZARDWINDOWNAME),
        ),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          setTimeout(() => this.closeWindow(), 250);
        });
      });
  }

  closeWindow() {
    this.dataChangeEvent.emit(true);
    this.closeEvent.emit();
  }

  openContactGoogleWindow() {
    let data: any = {};
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.googleContactsImport;
    this.windowService
      .openWindow(
        GoogleContactImportComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Import contact from Google Contact'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res: any) => {
          this.closeWindow();
        });
      });
  }
  openContactoutlookWindow() {
    let windowConf = { ...LARGE };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.outlookContactsImport;
    let data: any = {};
    this.windowService
      .openWindow(
        OutlookContactImportComponent,
        data,
        this.windowConfigService.createConfig(windowConf, 'Import contact from Outlook Contact'),
      )
      .then((window) => {
        window.onDataChange.subscribe((res: any) => {
          this.closeWindow();
        });
      });
  }
}
