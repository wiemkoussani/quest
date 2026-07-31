import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { IgxSpreadsheetComponent } from 'igniteui-angular-spreadsheet';
import { ExcelUtility } from './ExcelUtility';
import { DynamicImportData } from '../../models/dynamicImportData';
import { MatchingInfo } from '../../models/matchingInfo';
import { DynamicImportService } from '../../services/dynamic-import.service';
import { ImportTemplateService } from '../../../../services/import-template.service';
import { ImportService } from '../../../../services/import.service';
import { ImportUtil } from '../../utils/importUtil';
import { ImportInfoEnum } from '../../models/importInfoEnum';
import { CultureInfo, DateTimeFormat } from 'igniteui-angular-core';
import { Workbook } from 'igniteui-angular-excel';
import { NoticeInfo } from '../../models/noticeInfo';
import { delay, switchMap } from 'rxjs/operators';

@Component({
  selector: 'app-import-preview',
  templateUrl: './import-preview.component.html',
  styleUrls: ['./import-preview.component.css'],
})
export class ImportPreviewComponent implements OnInit {
  @ViewChild('spreadsheet', { read: IgxSpreadsheetComponent, static: true }) spreadsheet: IgxSpreadsheetComponent;
  @Input() data: DynamicImportData;
  matchingInfo: MatchingInfo;
  noticeInfo: NoticeInfo;
  importUtil: ImportUtil;
  templateName: string;

  constructor(
    private dynamicImportService: DynamicImportService,
    private templateImportService: ImportTemplateService,
    private importService: ImportService,
  ) {
    this.importUtil = new ImportUtil();
  }

  ngOnInit() {
    this.templateName = this.importUtil.getImportInfo(this.data.type, ImportInfoEnum.TEMPLATENAME);
    // this.downloadTemplate();
  }

  public getTemplate(matchingChanged: boolean) {
    if (this.data.templateId == -1) {
      this.getTemplateFromFile();
    } else {
      if (matchingChanged) {
        this.getTemplateFromFile();
      } else {
        this.downloadTemplate();
      }
    }
  }

  initialize() {
    if (this.data.type === 'NOTICE') {
      this.getNoticeTemplateFromFile();
    } else {
      this.getTemplateFromFile();
    }
  }

  public getNoticeTemplateFromFile() {
    this.noticeInfo = new NoticeInfo(this.data.fileId, this.data.templateId, this.data.relatedId, this.data.type);
    this.dynamicImportService.getNoticeTemplateFromFile(this.noticeInfo).subscribe(
      (data) => {
        this.data.templateId = data.id;
        this.templateImportService.downloadFile(data.id).subscribe(
          (data) => {
            this.filePreview(data);
          },
          (error) => {},
        );
      },
      (error) => {},
    );
  }

  public getShareHoldingTemplate() {
    this.dynamicImportService.getShareholdingTemplate(this.data.fileId).subscribe(
      (data) => {
        this.data.templateId = data.id;
        this.templateImportService.downloadFile(data.id).subscribe(
          (data) => {
            this.filePreview(data);
          },
          (error) => {},
        );
      },
      (error) => {},
    );
  }

  public getTemplateFromFile() {
    this.matchingInfo = new MatchingInfo(
      this.data.fileId,
      this.data.templateId,
      this.data.type,
      this.data.selectedSheets,
      this.data.matchingColumns.selectedFileColumns,
      this.data.matchingColumns.selectedTemplateColumns,
    );
    this.sendFileExcessRowsNotification(this.matchingInfo);
    this.dynamicImportService
      .getTemplateFromFile(this.matchingInfo)
      .pipe(
        switchMap((data) => {
          this.data.templateId = data.id;
          return this.templateImportService.downloadFile(data.id);
        }),
      )
      .subscribe(
        (fileData) => {
          this.filePreview(fileData);
        },
        (error) => {
          console.error('Error downloading file:', error);
        },
      );
  }

  public sendFileExcessRowsNotification(matchingInfo: MatchingInfo) {
    this.dynamicImportService.sendFileExcessRowsNotification(matchingInfo).subscribe(
      (res) => {},
      (error) => {},
    );
  }

  public downloadTemplate() {
    this.templateImportService.downloadFile(this.data.templateId).subscribe(
      (data) => {
        this.filePreview(data);
      },
      (error) => {},
    );
  }

  public setWorkbookCulture(w: Workbook): Workbook {
    let cultureInfo = new CultureInfo('fr-FR');
    let dateTimeFormat = new DateTimeFormat('fr-FR', true);
    dateTimeFormat.dateSeparator = '/';
    dateTimeFormat.shortDatePattern = 'dd/MM/yyyy';
    dateTimeFormat.longDatePattern = 'dd/MM/yyyy';
    cultureInfo.dateTimeFormat = dateTimeFormat;
    w.editingCulture = cultureInfo;
    w.culture = cultureInfo;
    w._culture$i = cultureInfo;
    w._editingCulture$i = cultureInfo;
    w.validateFormatStrings = false;
    return w;
  }

  public filePreview(file: any) {
    ExcelUtility.load(file).then((w) => {
      this.spreadsheet.workbook = this.setWorkbookCulture(w);
    });
  }



  // save file in server with id
  public saveTemplateFromWorkbook(): Promise<any> {
    return new Promise<void>((resolve, reject) => {
      ExcelUtility.getFile(this.spreadsheet.workbook, this.templateName).then((file) => {
        this.dynamicImportService.importGeneratedTemplate(file, this.data.templateId).subscribe(
          (res) => {
            this.filePreview(file);
            resolve();
          },
          (error) => {
            reject();
          },
        );
      });
    });
  }

  public workbookSave(): void {
    // ExcelUtility.save(this.spreadsheet.workbook, this.data.importFile.name.split('.')[0]);
    ExcelUtility.save(this.spreadsheet.workbook, this.templateName);
  }

}
