import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { DynamicImportService } from '../../services/dynamic-import.service';
import { DynamicImportData } from '../../models/dynamicImportData';
import { Table } from 'primeng/table';
import { ImportError } from '../../models/importError';
import { EntitiesToSave } from '../../models/entitiesToSave';
import { X_SMALL } from 'utils-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { ImportSaveComponent } from '../import-save/import-save.component';
import { SaveData } from '../../models/saveData';
import { ImportTask } from '../../models/importTask';
import { ImportUtil } from '../../utils/importUtil';
import { TableAndInfoMapping } from '../../models/tableAndInfoMapping';
import { ImportInfoEnum } from '../../models/importInfoEnum';
import { NotificationStatusEnum, SubModuleScopeEnum } from 'models-lib';
import { FormBuilderService } from '../../../../../custom-form/services/form-builder.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { isNil } from 'lodash';
import { InvestmentCashflowsService } from '../../../../../investment-cashflows/services/investment-cashflows.service';
import { CashflowFieldsService } from '../../../../../investment-cashflows/services/cashflow-fields.service';
import { FeatureToggleService } from '../../../../services/feature-toggle.service';
import { CashflowFields } from '../../../../../investment-cashflows/models/cashflow-fields';
import { CashflowFieldSingularValue } from '../../../../../investment-cashflows/models/CashflowFieldSingularValue';
import { Cashflow } from '../../../../../investment-cashflows/models/cashflow';

@Component({
  selector: 'app-import-validation',
  templateUrl: './import-validation.component.html',
  styleUrls: ['./import-validation.component.css'],
})
export class ImportValidationComponent implements OnInit {
  importUtil: ImportUtil;
  @Input() data: DynamicImportData;
  @ViewChild('Table', { static: true }) table: Table;
  totalRecords: number;
  disabled: boolean = false;
  nbOfRows: number = 20;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  event: any;
  entity: any;
  dynamicCustomFieldKey: string = null;
  entitiesType: string;

  validatedImports: { entity: any[]; row: number; sheetName: string; enabled: boolean }[];
  pendingImports: { entity: any[]; row: number; sheetName: string; errors: any[][] }[];

  tableColumnsMapping: { columnName: string; fieldAccessor: string }[];
  infoMapping: { fieldName: string; fieldAccessor: any }[];
  cashflowFieldsByTransactionType: Map<number, any>;
  cashflowFieldValuesMap = new Map<string, CashflowFieldSingularValue[]>();

  // tableDirective: TableDirective;
  // tableUtil = new TableUtil(() => {}, this.contactService.getContactsTableColumns, null, TableConfig.getFieldMapping());

  public constructor(
    private globalMessageService: GlobalMessageService,
    private dynamicImportService: DynamicImportService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private formBuilderService: FormBuilderService,
    private cashflowFieldsService: CashflowFieldsService,
    private featureToggleService: FeatureToggleService,
  ) {
    this.importUtil = new ImportUtil();
  }

  ngOnInit(): void {
    this.dynamicCustomFieldKey = this.importUtil.getDynamicCustomFieldKeyByType(this.data.type);
    this.entitiesType = this.importUtil.getImportInfo(this.data.type, ImportInfoEnum.IMPORTNAME);
    this.data.enabledEntities = [];
    this.getTableAndInfoMapping(this.data.type);
    if (this.data.type == 'FUNDCASHFLOW' || this.data.type == 'VALUATION') {
      this.cashflowFieldsService.getCashflowFieldsByTransactionType().subscribe((res) => {
        this.cashflowFieldsByTransactionType = res;
      });
    }
    console.log(this.entity);
  }
  initializeCashflowValuesMap(cashflow: Cashflow) {
    cashflow.cashflowFieldValues.forEach((fieldValue) => {
      let field = fieldValue.cashflowField;
      if (field.active) {
        this.cashflowFieldValuesMap.set(field.labelKey, fieldValue.values);
      }
    });
  }

  getTableAndInfoMapping(type: string) {
    let tableAndInfoMapping: TableAndInfoMapping = this.importUtil.getTableAndInfoMapping(type);
    this.tableColumnsMapping = tableAndInfoMapping.tableColumnsMapping;
    this.infoMapping = tableAndInfoMapping.infoMapping;
  }

  getFirstFieldAccessor(type: string): string {
    return this.importUtil.getImportInfo(type, ImportInfoEnum.FIRSTFIELDACCESSOR);
  }

  getEntities(): void {
    this.validatedImports = [];
    this.pendingImports = [];
    this.data.enabledEntities = [];
    if (this.data.type !== 'SHAREHOLDING') {
      this.dynamicImportService.getEntitiesDynamic(this.data.templateId, this.data.type).subscribe((res) => {
        res.forEach((res) => {
          this.handleEntities(res);
        });
      });
    } else {
      this.dynamicImportService
        .getShareHoldingDynamic(this.data.templateId, this.data.type, this.data.relatedData, this.data.relatedId)
        .subscribe((res) => {
          res.forEach((res) => {
            this.handleEntities(res);
          });
        });
    }
  }

  handleEntities(res: any): void {
    if (res.errors.length === 0) {
      const i = this.data.enabledEntities.findIndex((e) => e.row === res.row);
      if (this.data.enabledEntities.findIndex((e) => e.row === res.row) > -1) {
        this.validatedImports.push({
          entity: res.entity,
          row: res.row,
          sheetName: res.sheetName,
          enabled: this.data.enabledEntities[i].enabled,
        });
      } else {
        this.validatedImports.push({ entity: res.entity, row: res.row, sheetName: res.sheetName, enabled: true });
        this.data.enabledEntities.push({ row: res.row, sheetName: res.sheetName, enabled: true });
      }
    } else {
      this.pendingImports.push({ entity: res.entity, row: res.row, sheetName: res.sheetName, errors: res.errors });
    }
  }

  handleEnable(event, element: any): void {
    element.enabled = !element.enabled;
    const i = this.data.enabledEntities.findIndex((e) => e.row === element.row);
    this.data.enabledEntities[i].enabled = element.enabled;
  }

  capitalize(str: string): string {
    return str.charAt(0).toUpperCase() + str.slice(1);
  }

  getFieldValue(entity: any, fieldAccessor: string, fieldName: string): any {
    if (entity === undefined) {
      return '';
    }
    fieldAccessor.split('.').forEach((field) => {
      let key = field as keyof typeof entity;
      entity = entity?.[key]; //optional chaining
    });
    return this.importUtil.formatValue(entity, fieldName, this.data.type);
  }

  isFieldValueNotEmpty(value: any): boolean {
    if (value === undefined || value === null || value === '' || value === 'null' || value === 'undefined') {
      return false;
    }
    if (Array.isArray(value)) {
      return value.length > 0;
    }
    if (typeof value === 'object') {
      return Object.keys(value).length > 0;
    }
    return true;
  }

  openSaveWindow(): Promise<boolean> {
    return new Promise<boolean>((resolve, reject) => {
      this.windowService
        .openWindow(ImportSaveComponent, this.data, this.windowConfigService.createConfig(X_SMALL, 'save'))
        .then((saveWindow) => {
          saveWindow.onDataChange.subscribe((saveRes: { taskName: string; saveData: SaveData }) => {
            switch (saveRes.saveData) {
              case 'saveAndContinue':
                this.saveEntities().then((res) => {
                  resolve(!res);
                });
                break;
              case 'saveAndDiscard':
                this.saveEntities().then((res) => {
                  if (res) {
                    this.deleteImportFiles(this.data.fileId, this.data.templateId);
                    if (this.data.taskId !== -1) {
                      this.deleteTask(this.data.taskId);
                    }
                    resolve(res);
                  } else {
                    resolve(res);
                  }
                });
                break;
              case 'saveAndSaveTask':
                this.saveEntities().then((res) => {
                  if (res) {
                    this.saveTask(saveRes.taskName);
                    resolve(res);
                  } else {
                    resolve(res);
                  }
                });
                break;
              case 'saveTask':
                this.saveTask(saveRes.taskName);
                resolve(true);
                break;
            }
          });
        });
    });
  }

  saveEntities(): Promise<boolean> {
    let entitiesInfo: EntitiesToSave = new EntitiesToSave(
      this.data.templateId,
      this.data.fileId,
      this.getValidatedEntities(this.validatedImports),
      this.data.enabledEntities,
      this.data.selectedSheets,
      this.data.matchingColumns.selectedFileColumns,
    );
    return new Promise<boolean>((resolve, reject) => {
      this.dynamicImportService.importEntitiesDynamic(entitiesInfo, this.data.type).subscribe(
        (res) => {
          this.data.enabledEntities = res;
          this.validatedImports = this.validatedImports.filter((element) => !element.enabled);
          this.getValidatedImports(this.validatedImports);
          resolve(true);
        },
        (error) => {
          resolve(false);
        },
      );
    });
  }

  getValidatedEntities(
    validatedImports: { entity: any[]; row: number; enabled: boolean }[],
  ): { entity: any; row: number }[] {
    let validatedEntities = [];
    for (let ele of validatedImports) {
      if (!ele.enabled) continue;
      validatedEntities.push({ entity: ele.entity, row: ele.row });
    }
    return validatedEntities;
  }

  getValidatedImports(validatedImports: any) {
    validatedImports.forEach((imp) => {
      const i = this.data.enabledEntities.findIndex((e) => e.row === imp.row);
      if (i > -1) {
        imp.enabled = this.data.enabledEntities[i].enabled;
      }
    });
  }

  saveTask(taskName: string): void {
    const task = new ImportTask(
      this.data.taskId,
      taskName,
      this.data.fileId,
      this.data.templateId,
      this.data.relatedId,
      this.data.relatedData,
      this.data.type,
      this.data.selectedSheets,
      this.data.matchingColumns.selectedFileColumns,
      this.data.matchingColumns.selectedTemplateColumns,
      this.data.enabledEntities,
      new Date(),
    );
    this.dynamicImportService.saveImportTask(task).subscribe(
      (res) => {
        this.sendSaveNotification(taskName);
      },
      (error) => {},
    );
  }

  sendSaveNotification(taskName: string) {
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      `Task ${taskName} has been saved successfully`,
      'Success',
    );
  }

  deleteImportFiles(fileId: number, templateId: number) {
    this.dynamicImportService.deleteImportFiles(fileId, templateId).subscribe(
      (res) => {},
      (err) => {},
    );
  }

  deleteTask(id) {
    this.dynamicImportService.deleteImportTask(id).subscribe((res: ImportTask) => {
      this.deleteImportFiles(res.fileId, res.templateId);
    });
  }

  getErrorDescription(error: ImportError): string {
    let column = this.importUtil.columnToLetter(error.cell + 1);
    switch (error.type) {
      case 'REQUIRED':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} is required! (row: ${
          error.row
        } column: ${column})`;
      case 'DUPLICATED':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} already exists! (row: ${
          error.row
        } column: ${column})`;
      case 'INVALID':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} is invalid! (row: ${
          error.row
        } column: ${column})`;
      case 'NUMBER':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} must be numeric! (row: ${
          error.row
        } column: ${column})`;
      case 'YESNO':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} must be 'Yes' or 'No' (row: ${
          error.row
        } column: ${column})`;
      case 'INCORRECT':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} is incorrect! (row: ${
          error.row
        } column: ${column})`;
      case 'NOTFOUND':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} not found! (row: ${
          error.row
        } column: ${column})`;
      case 'NOTUNIQUE':
        return `Too many ${this.capitalize(error.fieldName)} ${error.fieldValue} found! (row: ${
          error.row
        } column: ${column})`;
      case 'INVALIDDATE':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} must be a date! (row: ${
          error.row
        } column: ${column})`;
      case 'WORKFLOW':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} version is not fully configured! (row: ${
          error.row
        } column: ${column})`;
      case 'FUNDCOMPANYINCOMPATIBLE':
        return 'Combination company/fund does not exist!';
      case 'DEALEXISTS':
        return 'Deal and fund combination already exists';
      case 'FOLLOWONINCOMPATIBLE':
        return 'You cannot set Follow-on investment type';
      case 'FORBIDDEN':
        return `${this.capitalize(error.fieldName)} ${error.fieldValue} Access denied! (row: ${
          error.row
        } column: ${column})`;
      case 'UNIQUEREGION':
        return `${this.capitalize(error.fieldName)} ${
          error.fieldValue
        } region value should be different from the other two regions ! (row: ${error.row} column: ${column})`;
      default:
        console.log(error);

        return '';
    }
  }
  getFundCashflowFieldValue(
    cashflowField: any,
    entityType?: 'COMPANY' | 'FUND' | 'INSTRUMENT' | 'SEARCH' | 'FILE' | 'CASHFLOW_LIST',
  ): any {
    if (this.cashflowFieldValuesMap.size == 0) this.initializeCashflowValuesMap(this.entity);
    let valueList = this.cashflowFieldValuesMap.get(cashflowField.labelKey);
    return this.cashflowFieldsService.getFieldValue(this.entity, cashflowField, valueList, entityType);
  }
}
