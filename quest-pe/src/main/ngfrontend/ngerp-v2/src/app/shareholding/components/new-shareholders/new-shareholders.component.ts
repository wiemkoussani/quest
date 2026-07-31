import { Component, ElementRef, Input, OnInit, Renderer2, ViewChild, ViewContainerRef } from '@angular/core';
import { Shareholder2 } from '../../models/shareholder2';
import { SHAREHOLDER_CONFIG, SHAREHOLDING_PIECHART_WITH_TREE } from '../../shareholder.config';
import {
  WindowService,
  WindowConfigService,
  ConfirmationDialogService,
  INTRO_CONFIG_PIPELINE,
  INTRO_CONFIG_FUNDRAISING,
  INTRO_CONFIG_INVESTOR,
  INTRO_CONFIG_ADMINISTRATION,
} from 'window-lib';
import { AddShareholders2Component } from './add-shareholders-v2/add-shareholders2.component';
import { AddOperationsComponent } from './add-operations/add-operations.component';
import { AddCaptablesInfoNameComponent } from '../add-captables-info-name/add-captables-info-name.component';
import { ShareholdingService } from '../../services/shareholding.service';
import { ShareholdingEvent } from '../../models/shareholdingEvent';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { EntityAuditEnum, NotificationStatusEnum } from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import * as Highcharts from 'highcharts';
import { TranslateService } from '@ngx-translate/core';
import { MessageService, SelectItem } from 'primeng/api';
import { FeatureToggleService } from '../../../utils/services/feature-toggle.service';
import { REVISIONS_LIST_CONFIG } from '../../../utils/config/audits.config';
import { Observable } from 'rxjs';
import { AuditsService } from '../../../utils/services/audits.service';
import { ImportFileData } from '../../../utils/models/import-file-data';
import { ImportFileWindowComponent } from '../../../utils/components/import-file-window/import-file-window.component';
import { IMPORT_WINDOW } from '../../../utils/components/import-file-window/import-window-config';
import { isNil } from 'lodash';
import { COMPANY_DEAL_DIALOG_CONFIG } from '../../../pipeline/pipeline.config';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-new-shareholders',
  templateUrl: './new-shareholders.component.html',
  styleUrls: ['./new-shareholders.component.css'],
})
export class NewShareholdersComponent extends AuditComponent implements OnInit {
  @ViewChild('revision', { read: ViewContainerRef, static: true }) revisionModuleContainerRef: ViewContainerRef;
  structuresNames: any;
  structuresList: any[];
  SelectFirstStructure: boolean = true;
  selectLastStructure: boolean = false;
  selectedStructure: string;
  shareholders: Shareholder2[] = [];
  events: ShareholdingEvent[] = [];
  isSpv: boolean = true;
  history: { dates: Date[]; selectedDate: Date } = { dates: [], selectedDate: null };
  total: { sharesCount: number; sharesPercentage: number } = { sharesCount: null, sharesPercentage: null };
  uploadOn: boolean = false;
  pieOptions: any = SHAREHOLDING_PIECHART_WITH_TREE([], '');
  Highcharts = Highcharts;
  updateFromInput: boolean = false;
  componentName: any;
  capTable: any;
  readOnly: boolean;
  revisionId;

  @Input() data;
  constructor(
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private shareholdingService: ShareholdingService,
    private globalMessageService: GlobalMessageService,
    private auditsService: AuditsService,
    public featureToggleService: FeatureToggleService,
    private confirmationDialogService: ConfirmationDialogService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  async ngOnInit() {
    console.log(this.data);
    this.structuresList = [];
    if (this.data.entityType == 'COMPANY') {
      this.isSpv = false;
      await this.getCaptableInfoNames();
    } else {
      await this.getShareholding();
    }
  }

  openAddShareholdersWindow() {
    let windowConf = { ...SHAREHOLDER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addShareholder;
    const data = {};
    this.windowService
      .openWindowDeprecated(
        AddShareholders2Component,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_SHAREHOLDER),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((newShareholder: Shareholder2) => {
          console.log(newShareholder);
          const shareholderReqBody: {
            eventType: 'ENTRY' | 'PRIOR_ENTRY';
            shareholder: {
              shareholderInfo: any;
              sharesCount: number;
              date: Date;
              comment: string;
            };
            amount: number;
          } = {
            eventType:
              newShareholder.date == null ? null : newShareholder.sharesCount != null ? 'ENTRY' : 'PRIOR_ENTRY',
            shareholder: {
              shareholderInfo: newShareholder.shareholder,
              sharesCount: newShareholder.sharesCount,
              date: newShareholder.date,
              comment: newShareholder.comment,
            },
            amount: newShareholder.amount,
          };
          this.shareholdingService
            .addShareholder(this.data.entity.id, shareholderReqBody, this.data.entityType, this.selectedStructure)
            .subscribe(
              (res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Shareholder had been added successfully',
                  'Success',
                );
                this.ngOnInit();
              },
              (err) => {
                if (err.status == 400) {
                  this.globalMessageService.customNotificationPopupGenerator(
                    NotificationStatusEnum.Error,
                    'Shareholder already exist',
                    'Error',
                  );
                }
              },
            );
        });
      });
  }

  openAddOperationsWindow() {
    let windowConf = { ...SHAREHOLDER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.AddOperation;
    const data = {
      shareholders: this.shareholders,
      lastSharePrice:
        this.events[this.events.length - 1] != undefined ? this.events[this.events.length - 1].postSharePrice : null,
      eventsNumber: this.events.length,
    };
    this.windowService
      .openWindowDeprecated(
        AddOperationsComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OPERATIONS),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((operation) => {
          const addOperationReqBody: {
            eventType:
              | 'ENTRY'
              | 'PRIOR_ENTRY'
              | 'TRANSFER'
              | 'STOCK'
              | 'SPLIT'
              | 'CASHOUT'
              | 'CONVERSION'
              | 'INCREASE'
              | 'INCORPORATION';
            stockShareholders: Shareholder2[];
            eventDate: Date;
            transferForm: Shareholder2;
            transferTo: Shareholder2;
            transferSharesCount: number;
            splitCoeff: number;
            label: string;
            description: string;
            amount: number;
            capitalStock: number;
            conversionPrice: number;
            conversionShareholders: Shareholder2[];
            increaseShareholder: Shareholder2;
          } = {
            eventType: operation.eventType.value,
            stockShareholders: operation.shareholders.filter((shareholder) => shareholder.sharesCount != null),
            eventDate: operation.eventDate,
            transferForm: operation.transferForm,
            transferTo: operation.transferTo,
            transferSharesCount: operation.transferSharesCount,
            splitCoeff: operation.splitCoeff,
            label: operation.label,
            description: operation.description,
            amount: operation.amount,
            capitalStock: operation.capitalStock,
            conversionPrice: operation.conversionPrice,
            conversionShareholders: operation.conversionShareholders,
            increaseShareholder: operation.increaseShareholders,
          };
          console.log({ addOperationReqBody });
          this.shareholdingService
            .addOperation(this.data.entity.id, addOperationReqBody, this.data.entityType, this.selectedStructure)
            .subscribe(
              (res) => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Success,
                  'Shares had been saved successfully',
                  'Success',
                );
                this.ngOnInit();
              },
              () => {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'Please check event parameters',
                  'Fail',
                );
              },
            );
        });
      });
    //this.shareholdingService.revisionEvent.next(this.events);
  }

  exportCapTable() {
    this.shareholdingService.exportCapTable(
      this.data.entity.id,
      this.data.entityType,
      this.data.fundName,
      this.data.entity.alias,
      this.selectedStructure,
    );
  }

  getShareholding() {
    this.shareholdingService
      .getShareholding(this.data.entity.id, this.selectedStructure, this.data.entityType)
      .subscribe((res) => {
        this.shareholders = res.shareholders;
        this.events = res.events;
        this.loadPieChart();
      });
  }

  async getCaptable() {
    if (!isNil(this.selectedStructure))
      this.shareholdingService.getCaptable(this.data.entity.id, this.selectedStructure).subscribe((res) => {
        this.capTable = res;
      });
  }
  async getCaptableInfoNames() {
    this.findCapTableInfoNames().subscribe((res) => {
      this.structuresNames = res;
      this.structuresNames.forEach((element) => {
        this.structuresList.push({ label: element.name, value: element.name, id: element.id });
        this.events = res.events;
      });
      this.structuresList = [...this.structuresList];
      console.log(this.structuresList);
      if (this.SelectFirstStructure == true && this.structuresList.length != 0) {
        this.selectedStructure = this.structuresList[0].value;
        this.SelectFirstStructure = false;
      } else if (this.selectLastStructure == true) {
        this.selectedStructure = this.structuresList[this.structuresList.length - 1].value;
        this.selectLastStructure = false;
      }
      this.changeCapitalesStructure();
    });
  }
  findCapTableInfoNames(): Observable<any> {
    if (this.data.revisionId)
      return this.shareholdingService.getCaptableInfoNamesAtSpecificRevision(this.data.entity.id, this.data.revisionId);
    return this.shareholdingService.getCaptableInfoNames(this.data.entity.id);
  }

  setStyle(event) {
    this.structuresList.map((item) => {
      if (this.structuresList.indexOf(item) == event.index) {
        item.styleClass = 'structure';
      } else {
        item.styleClass = '';
      }
    });
  }
  addNewStructureName() {
    let windowConf = { ...SHAREHOLDER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addStructure;
    const data = {};
    this.windowService
      .openWindowDeprecated(
        AddCaptablesInfoNameComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.ADD_CAPTABLE_INFO),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((newName: any) => {
          console.log(newName);
          const capTableReqBody: {
            id: number;
            name: string;
          } = {
            id: newName.id,
            name: newName.name,
          };
          this.shareholdingService.saveCaptableInfoNames(this.data.entity.id, capTableReqBody).subscribe(
            (res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'CapTable Info Name had been added successfully',
                'Success',
              );
              this.selectLastStructure = true;
              this.ngOnInit();
            },
            (err) => {
              if (err.status == 400) {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'CapTable Info Name already exist',
                  'Error',
                );
              }
            },
          );
        });
      });
  }
  deleteCaptable(item: any) {
    this.confirmationDialogService
      .displayConfirmModal(`Are you sure you want to delete <b> ${item.value} </b> ?`)
      .subscribe(() => {
        this.shareholdingService.removeCaptableInfo(this.data.entity.id, item.value).subscribe((res) => {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Success,
            'Captable  Removed',
            'Success',
          );
          if (this.structuresList.length != 0) this.SelectFirstStructure = true;
          this.ngOnInit();
        });
      });
  }

  changeCapitalesStructure() {
    this.shareholders = [];
    this.getShareholdingByStructure(
      this.data.entity.id,
      this.data.revisionId,
      this.data.entityType,
      this.selectedStructure,
    ).subscribe((res) => {
      this.shareholders = res.shareholders;
      this.events = res.events;
      console.log({ shareholders: this.shareholders });
      console.log({ events: this.events });
      this.loadPieChart();
    });
    this.getCaptable();
  }
  getShareholdingByStructure(entityId, revisionId, entityType, selectedStructure): Observable<any> {
    if (revisionId == null) {
      return this.shareholdingService.getShareholdingByStructure(entityId, entityType, selectedStructure);
    }
    return this.shareholdingService.getShareholdingByStructureAtSpecificRevision(
      entityId,
      revisionId,
      entityType,
      selectedStructure,
    );
  }

  reloadPieChart(eventId) {
    this.pieOptions.series = [];
    this.updateFromInput = true;
    this.shareholdingService
      .getShareholdingByEventId(this.data.entity.id, eventId, this.selectedStructure, this.data.entityType)
      .subscribe((res) => {
        this.updateShareholderPie(res);
      });
  }

  updateShareholderPie(data: any) {
    this.pieOptions.series = this.shareholdingService.convertShareholdingToHighchartsSeries(data, this.Highcharts);
    this.updateFromInput = true;
  }

  viewHistory() {
    let windowConf = { ...REVISIONS_LIST_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_FUNDRAISING.viewhistory;
    let title = 'Revisions';
    var data = { entity: this.capTable, entityName: EntityAuditEnum.CAPTABLE };
    this.windowService
      .openWindowDeprecated(RevisionsListComponent, data, this.windowConfigService.createConfig(windowConf, title))
      .then(() => {});
  }

  editStructureName(item) {
    let windowConf = { ...SHAREHOLDER_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.addStructure;
    const data = { item };
    this.windowService
      .openWindowDeprecated(
        AddCaptablesInfoNameComponent,
        data,
        this.windowConfigService.createConfig(windowConf, this.componentName.EDIT_CAPTABLE_NAME),
      )
      .then((editWindow) => {
        editWindow.onDataChange.subscribe((newName: any) => {
          const capTableReqBody: {
            id: number;
            name: string;
          } = {
            id: newName.id,
            name: newName.name,
          };
          this.shareholdingService.updateCaptableInfoNames(this.data.entity.id, capTableReqBody).subscribe(
            (res) => {
              this.globalMessageService.customNotificationPopupGenerator(
                NotificationStatusEnum.Success,
                'CapTable Info Name had been added successfully',
                'Success',
              );
              this.selectLastStructure = true;
              this.ngOnInit();
            },
            (err) => {
              if (err.status == 400) {
                this.globalMessageService.customNotificationPopupGenerator(
                  NotificationStatusEnum.Error,
                  'CapTable Info Name already exist',
                  'Error',
                );
              }
            },
          );
        });
      });
  }

  openFileImportWindow() {
    let data = new ImportFileData('SHAREHOLDING', true, 'shareholders');
    let windowConf = { ...IMPORT_WINDOW };
    windowConf.tutoInfo = INTRO_CONFIG_ADMINISTRATION.importData;
    data.shareHoldingData = this.selectedStructure;
    data.relatedId = this.data.entity.id;
    this.windowService
      .openWindow(
        ImportFileWindowComponent,
        data,
        this.windowConfigService.createConfig(windowConf, `Import ${data.importName} File`),
      )
      .then((window) => {
        window.onDataChange.subscribe((close) => {
          this.changeCapitalesStructure();
        });
      });
  }

  private loadPieChart() {
    this.pieOptions.series = [];
    this.updateFromInput = true;
    if (this.revisionId == null) {
      this.shareholdingService
        .getShareholding(this.data.entity.id, this.selectedStructure, this.data.entityType)
        .subscribe((res) => {
          this.updateShareholderPie(res);
        });
    } else {
      this.shareholdingService
        .getShareholdingLastEventOnly(
          this.data.entity.id,
          this.revisionId,
          this.selectedStructure,
          this.data.entityType,
        )
        .subscribe((res) => {
          this.updateShareholderPie(res);
        });
    }
  }
}
