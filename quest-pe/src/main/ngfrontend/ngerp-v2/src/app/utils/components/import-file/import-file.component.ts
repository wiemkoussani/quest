import { Component, Input, Output, EventEmitter } from '@angular/core';
import { ImportService } from '../../services/import.service';
import { MetricFilter } from 'src/app/deliverables/models/metric-filter';
import { WindowService, WindowConfigService } from 'window-lib';
import { IMPORT_LARGE } from './import-window-config';
import { DynamicImportData } from '../../modules/dynamic-file-import/models/dynamicImportData';
import { ImportWizardComponent } from '../../modules/dynamic-file-import/components/import-wizard/import-wizard.component';
import { ImportUtil } from '../../modules/dynamic-file-import/utils/importUtil';
import { ImportInfoEnum } from '../../modules/dynamic-file-import/models/importInfoEnum';

@Component({
  selector: 'app-import-file',
  templateUrl: './import-file.component.html',
  styleUrls: ['./import-file.component.css'],
})

//Deprecated see import-file-window.component
export class ImportFileComponent {
  @Input() type: string;
  @Input() isDynamic: boolean;
  @Input() category: string;
  @Input() companyId: number;
  @Input() filter: MetricFilter;
  @Input() shareHoldingData: string;
  @Output() refresh: EventEmitter<any> = new EventEmitter<any>();

  importUtil: ImportUtil;
  importFile: any;
  fileName: string;
  progressValue: number;
  isTemplate: boolean = null;
  fileId: number;

  constructor(
    public importService: ImportService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.importUtil = new ImportUtil();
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
    if (this.isTemplate) {
      this.importService
        .importTemplateFile(this.type, this.importFile, this.category, this.companyId, this.filter)
        .subscribe((res) => {
          this.progressValue = 100;
          setTimeout(() => this.refresh.emit(true), 1500);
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
      this.category,
      this.companyId,
      this.filter,
    );
    this.windowService.openWindow(
      ImportWizardComponent,
      data,
      this.windowConfigService.createConfig(
        IMPORT_LARGE,
        this.importUtil.getImportInfo(this.type, ImportInfoEnum.WIZARDWINDOWNAME),
      ),
    );
  }
}
