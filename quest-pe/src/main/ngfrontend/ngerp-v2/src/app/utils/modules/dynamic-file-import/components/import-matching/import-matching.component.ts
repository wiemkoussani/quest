import { Component, ElementRef, Input, OnInit, ViewChild } from '@angular/core';
import { CdkDragDrop, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { DynamicImportService } from '../../services/dynamic-import.service';
import { SheetsAndColumns } from '../../models/sheetsAndColumns';
import { DynamicImportData } from '../../models/dynamicImportData';
import { MatchingConfig } from '../../models/matchingConfig';
import { ConfirmationDialogService } from 'window-lib';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-import-matching',
  templateUrl: './import-matching.component.html',
  styleUrls: ['./import-matching.component.css'],
})
export class ImportMatchingComponent implements OnInit {
  @Input() data: DynamicImportData;
  @ViewChild('fileColumnsScroll') fileColumnsScroll: ElementRef;
  @ViewChild('templateColumnsScroll') templateColumnsScroll: ElementRef;

  importType: string;

  sheets: { name: string; active: boolean }[] = [];
  selectedSheets: string[] = [];
  sheetsAndColumns: SheetsAndColumns = new SheetsAndColumns();

  allFileColumns: Map<string, string[]> = new Map<string, string[]>();
  activeFileColumns: string[] = [];
  selectedFileColumns: string[] = [];

  templateColumns: string[] = [];
  templateRequiredColumns: string[] = [];
  selectedTemplateColumns: string[] = [];

  matchingColumns: { selectedFileColumns: string[]; selectedTemplateColumns: string[] } = {
    selectedFileColumns: [],
    selectedTemplateColumns: [],
  };

  fileName: string;

  matchingConfigs: MatchingConfig[] = [];

  isChanged: boolean;
  initialized: boolean;

  constructor(
    public dynamicImportService: DynamicImportService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.importType = this.data.type;
    this.isChanged = false;
    this.initialized = this.data.taskId === -1;
    this.getMatchingData();
  }

  ngAfterViewInit() {
    this.attachScrollListeners();
  }

  attachScrollListeners() {
    this.fileColumnsScroll.nativeElement.addEventListener('scroll', () => {
      this.templateColumnsScroll.nativeElement.scrollTop = this.fileColumnsScroll.nativeElement.scrollTop;
    });

    this.templateColumnsScroll.nativeElement.addEventListener('scroll', () => {
      this.fileColumnsScroll.nativeElement.scrollTop = this.templateColumnsScroll.nativeElement.scrollTop;
    });
  }

  getMatchingData() {
    this.selectedSheets = this.data.selectedSheets;
    this.matchingColumns = this.data.matchingColumns;
    this.selectedFileColumns = this.matchingColumns.selectedFileColumns;
    this.selectedTemplateColumns = this.matchingColumns.selectedTemplateColumns;
    this.getTemplateColumns(this.templateColumns);
    this.getSheetsAndColumns(this.data.fileId);
  }

  getTemplateColumns(templateColumns: string[]) {
    this.dynamicImportService.getTemplateColumns(this.data.type).subscribe(
      (data) => {
        this.templateRequiredColumns = data.requiredFields;
        for (let field of data.fields) {
          if (this.selectedTemplateColumns.includes(field)) continue;
          if (this.templateColumns.includes(field)) continue;
          templateColumns.push(field);
        }
      },
      (error) => {},
    );
  }

  isColumnRequired(field: string): boolean {
    return this.templateRequiredColumns.includes(field);
  }

  getSheetsAndColumns(fileId: number) {
    this.dynamicImportService.getSheetsAndColumnsFromFile(fileId).subscribe(
      (res) => {
        this.sheetsAndColumns = res;
        this.sheets = this.getFileSheets(this.sheetsAndColumns.sheets);
        this.allFileColumns = this.sheetsAndColumns.columns;
        this.getFileColumns(this.activeFileColumns, this.selectedFileColumns, this.selectedSheets, this.allFileColumns);
        this.getMatchingConfigsTable();
      },
      (error) => {},
    );
  }

  getFileSheets(fileSheets: string[]): { name: string; active: boolean }[] {
    fileSheets.forEach((sheet) => {
      if (!this.isSheetIncluded(sheet, this.sheets)) {
        if (this.selectedSheets.includes(sheet)) {
          this.sheets.push({ name: sheet, active: true });
        } else {
          if (this.initialized && this.isFirstSheet(fileSheets, sheet)) {
            this.sheets.push({ name: sheet, active: true });
            this.selectedSheets.push(sheet);
            this.initialized = false;
          } else {
            this.sheets.push({ name: sheet, active: false });
          }
        }
      }
    });
    return this.sheets;
  }

  isFirstSheet(sheets: string[], sheet: string): boolean {
    return sheets.indexOf(sheet) === 0;
  }

  isSheetIncluded(sheetName: string, sheets: any): boolean {
    for (let sheet of sheets) {
      if (sheet.name != sheetName) continue;
      return true;
    }
    return false;
  }

  getFileColumns(
    activeFileColumns: string[],
    selectedFileColumns: string[],
    selectedSheets: string[],
    allFileColumns: Map<string, string[]>,
  ) {
    for (let sheet of selectedSheets) {
      for (let sheetColumn of allFileColumns[sheet]) {
        if (selectedFileColumns.includes(sheetColumn)) continue;
        if (activeFileColumns.includes(sheetColumn)) continue;
        activeFileColumns.push(sheetColumn);
      }
    }
  }

  selectSheetsAndColumns(sheet) {
    if (sheet.active && !this.selectedSheets.includes(sheet.name)) {
      this.selectedSheets.push(sheet.name);
      Array.prototype.push.apply(this.activeFileColumns, this.allFileColumns[sheet.name]);
    } else if (!sheet.active && this.selectedSheets.includes(sheet.name)) {
      this.selectedSheets.splice(this.selectedSheets.indexOf(sheet.name), 1);
      this.allFileColumns[sheet.name].forEach((column) => {
        if (this.activeFileColumns.includes(column)) {
          this.activeFileColumns.splice(this.activeFileColumns.indexOf(column), 1);
        }
        if (this.selectedFileColumns.includes(column)) {
          this.selectedFileColumns.splice(this.selectedFileColumns.indexOf(column), 1);
        }
      });
    }
    this.getMatchingColumns();
  }

  getMatchingColumns() {
    this.matchingColumns.selectedFileColumns = this.selectedFileColumns;
    this.matchingColumns.selectedTemplateColumns = this.selectedTemplateColumns;
    this.data.matchingColumns = this.matchingColumns;
  }

  getMatchingInfo() {
    this.data.selectedSheets = this.selectedSheets;
    this.getMatchingColumns();
  }

  getMatchingChanged(): boolean {
    return this.isChanged;
  }

  setMatchingChanged(isChanged: boolean) {
    this.isChanged = false;
  }

  isMatchingCorrect(): boolean {
    this.getMatchingColumns();
    return this.matchingColumns.selectedFileColumns.length === this.matchingColumns.selectedTemplateColumns.length;
  }

  drop(event: CdkDragDrop<string[]>) {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);
    }
    this.isChanged = true;
  }

  getMatchingConfigsTable() {
    this.dynamicImportService.getImportMatchingsByType(this.data.type).subscribe(
      (res: MatchingConfig[]) => {
        this.matchingConfigs = [];
        for (let match of res) {
          if (!this.isMatchingCompatible(match, this.allFileColumns)) continue;
          if (this.matchingConfigs.includes(match)) continue;
          this.matchingConfigs.push(match);
        }
      },
      (err) => {},
    );
  }

  isMatchingCompatible(match: MatchingConfig, allFileColumns: Map<string, string[]>): boolean {
    for (let matchColumn of match.allFileSheetsAndColumns) {
      if (!this.getAllFileSheetsAndColumns(allFileColumns).includes(matchColumn)) {
        return false;
      }
    }
    return true;
  }

  getMatchingConfig(match: MatchingConfig) {
    this.initMatchingConfig();
    this.data.selectedSheets = match.selectedSheets;
    this.data.matchingColumns = {
      selectedFileColumns: match.selectedFileColumns,
      selectedTemplateColumns: match.selectedTemplateColumns,
    };
    this.getMatchingData();
    this.isChanged = true;
  }

  saveMatchingConfig() {
    this.getMatchingInfo();
    this.dynamicImportService
      .getImportFileName(this.data.fileId)
      .toPromise()
      .then(
        (fileName: string) => {
          let matchingConfig = new MatchingConfig(
            0,
            fileName,
            this.data.type,
            this.selectedSheets,
            this.selectedFileColumns,
            this.selectedTemplateColumns,
            this.getAllFileSheetsAndColumns(this.allFileColumns),
          );
          this.dynamicImportService.saveImportMatching(matchingConfig).subscribe(
            (res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                `Matching config ${fileName} has been saved successfully`,
                'Success',
              );
              this.getMatchingConfigsTable();
            },
            (err) => {},
          );
        },
        (error) => {},
      );
  }

  deleteMatchingConfig(id: number) {
    this.confirmationDialogService
      .displayConfirmModal('Do you really want to delete this matching config ?')
      .subscribe(() => {
        this.dynamicImportService.deleteImportMatching(id).subscribe(
          (res) => {
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Matching config deleted.',
              'Success',
            );
            this.getMatchingConfigsTable();
          },
          (err) => {},
        );
      });
  }

  initialize() {
    this.initialized = true;
    this.initMatchingConfig();
    this.getSheetsAndColumns(this.data.fileId);
  }

  initMatchingConfig() {
    this.sheets = [];
    this.allFileColumns = new Map<string, string[]>();
    this.activeFileColumns = [];
    this.templateColumns = [];
    this.sheetsAndColumns = new SheetsAndColumns();
    this.selectedSheets = [];
    this.matchingColumns = { selectedFileColumns: [], selectedTemplateColumns: [] };
    this.selectedFileColumns = [];
    this.selectedTemplateColumns = [];
    this.getTemplateColumns(this.templateColumns);
    this.getSheetsAndColumns(this.data.fileId);
    this.isChanged = true;
  }

  stringSimilarity(str1: string, str2: string): number {
    str1 = str1.replace(/\s+/g, '').toLowerCase();
    str2 = str2.replace(/\s+/g, '').toLowerCase();
    const distance = this.levenshteinDistance(str1, str2);
    const longestLength = Math.max(str1.length, str2.length);
    if (longestLength === 0) return 1.0; // both strings are empty
    return (longestLength - distance) / longestLength;
  }

  levenshteinDistance(a: string, b: string): number {
    const matrix: number[][] = [];
    for (let i = 0; i <= b.length; i++) {
      matrix[i] = [i];
    }
    for (let j = 0; j <= a.length; j++) {
      matrix[0][j] = j;
    }
    for (let i = 1; i <= b.length; i++) {
      for (let j = 1; j <= a.length; j++) {
        if (b.charAt(i - 1) == a.charAt(j - 1)) {
          matrix[i][j] = matrix[i - 1][j - 1];
        } else {
          matrix[i][j] = Math.min(
            matrix[i - 1][j - 1] + 1, // substitution
            Math.min(
              matrix[i][j - 1] + 1, // insertion
              matrix[i - 1][j] + 1,
            ),
          ); // deletion
        }
      }
    }
    return matrix[b.length][a.length];
  }

  // Auto match activeFileColumns and templateColumns using Levenshtein Distance
  autoMatch() {
    let threshold: number = 0.4;
    this.activeFileColumns.forEach((item1, index1) => {
      this.templateColumns.forEach((item2, index2) => {
        if (this.stringSimilarity(item1, item2) >= threshold) {
          // Ensure each string in list1 and list2 only appears once in the result
          if (!this.selectedFileColumns.includes(item1) && !this.selectedTemplateColumns.includes(item2)) {
            this.selectedFileColumns.push(item1);
            this.selectedTemplateColumns.push(item2);
          }
        }
      });
    });
    this.activeFileColumns = this.removeStringsFromArray(this.activeFileColumns, this.selectedFileColumns);
    this.templateColumns = this.removeStringsFromArray(this.templateColumns, this.selectedTemplateColumns);
    this.isChanged = true;
  }

  removeStringsFromArray(sourceArray: string[], stringsToRemove: string[]): string[] {
    return sourceArray.filter((item) => !stringsToRemove.includes(item));
  }

  private getAllFileSheetsAndColumns(allFileColumns: Map<string, string[]>): string[] {
    let allFileSheetsAndColumns = [];
    Array.from(new Map(Object.entries(allFileColumns)).keys()).forEach((sheet) => {
      allFileColumns[sheet].forEach((column) => {
        allFileSheetsAndColumns.push(`${sheet}_${column}`);
      });
    });
    return allFileSheetsAndColumns;
  }
}
