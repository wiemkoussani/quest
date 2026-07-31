import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  OnChanges,
  OnInit,
  Output,
  Renderer2,
  SimpleChanges,
} from '@angular/core';
import { Shareholder2 } from '../../models/shareholder2';
import { ShareholdingEvent } from '../../models/shareholdingEvent';
import { ShareholdingService } from '../../services/shareholding.service';
import { ShareholdingRecord } from '../../models/shareholding-record';
import { ConfirmationDialogService } from 'window-lib';
import { TreeNode } from 'primeng/api';
import { Table, TableService } from 'primeng/table';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ObjectUtils } from 'primeng/utils/';
import { DomHandler } from 'primeng/dom';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-shareholders-tree-table',
  templateUrl: './shareholders-tree-table.component.html',
  styleUrls: ['./shareholders-tree-table.component.css'],
  providers: [Table, ObjectUtils, TableService, DomHandler],
})
export class ShareholdersTreeTableComponent extends AuditComponent implements OnInit, OnChanges {
  @Input() data;
  selectedColumn: any = {
    index: 0,
  };
  columnIndex = -1;
  @Output() addShareholder = new EventEmitter();
  @Input() readonly: boolean;
  @Input() shareholders: Shareholder2[] = [];
  @Input() total: { sharesCount: number; sharesPercentage: number } = { sharesCount: null, sharesPercentage: null };
  @Input() entityId: number;
  @Input() entityType: 'COMPANY' | 'SPV';
  @Output() eventsChange = new EventEmitter();
  @Output() onSelectEvent = new EventEmitter();
  columns: any[] = [];
  treeNodes: TreeNode = {};
  footer: any[] = [];
  filterConfig: any;
  editCell: any = null;
  columnsStat: any = [];
  styleByRecord: Map<ShareholdingRecord, any> = new Map<ShareholdingRecord, any>();
  selectedEvent: ShareholdingEvent = null;
  selected = false;

  constructor(
    private shareholdingService: ShareholdingService,
    private confirmationDialogService: ConfirmationDialogService,
    private globalMessageService: GlobalMessageService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  _events: ShareholdingEvent[] = [];

  @Input() set events(value: ShareholdingEvent[]) {
    this._events = value;
    this.columns = this._events.map((event) => {
      this.columnIndex++;
      return {
        id: event.id,
        field: `${event.eventType} ${event.date}`,
        header: { event: event.label != null ? event.label : event.eventType, date: event.date },
        index: this.columnIndex,
      };
    });
    this.columnsStat = this._events.map((event) => {
      return {
        id: event.id,
        field: `${event.eventType} ${event.date}`,
        header: { event: event.label != null ? event.label : event.eventType, date: event.date },
      };
    });
    console.log({ columns: this.columns });
    console.log({ events: this._events });
  }

  ngOnInit() {
    console.log(this.selectedColumn);
  }

  addChildren(indirectShareholdersList: Shareholder2[], aTreeNode: TreeNode) {
    aTreeNode.children = [];
    indirectShareholdersList.forEach((indirectShareholder) => {
      const child: any = { data: { shareholder: null } };
      child.data.shareholder = indirectShareholder;
      aTreeNode.children.push(child);
      if (child.data.shareholder.indirectShareholdersList.length >= 0) {
        this.addChildren(child.data.shareholder.indirectShareholdersList, child);
      }
    });
  }

  ngOnChanges(changes?: SimpleChanges): void {
    function addIndirectEventRecordToDataAttribute(indirectShareholder: any) {
      indirectShareholder.data.shareholder.indirectRecordsByEventDto.forEach((indirectRecord) => {
        indirectShareholder.data[indirectRecord.event.id.toString()] = indirectRecord;
      });
      if (indirectShareholder.children.length > 0) {
        indirectShareholder.children.forEach((indirectShareholder) => {
          addIndirectEventRecordToDataAttribute(indirectShareholder);
        });
      }
    }
    console.log('events=>', this._events);
    const _treeNodes = this.shareholders.map((shareholder) => {
      const aTreeNode: TreeNode = { data: {} };
      this._events.map((event) => {
        aTreeNode.data[event.id.toString()] = event.shareholdingRecords.find(
          (record) => record.shareholder.id == shareholder.id,
        );
        if (aTreeNode.data[event.id.toString()] != undefined) {
          this.styleByRecord.set(aTreeNode.data[event.id.toString()].id, { showPencil: false });
        }
      });
      aTreeNode.data.shareholder = shareholder;
      aTreeNode.children = [];
      if (shareholder.indirectShareholdersList.length > 0) {
        this.addChildren(shareholder.indirectShareholdersList, aTreeNode);
      }
      console.log('****aTreeNode=>', aTreeNode);
      return aTreeNode;
    });
    this.treeNodes = { data: _treeNodes };
    this.treeNodes.data.forEach((shareholder) => {
      if (shareholder.children != undefined) {
        shareholder.children.forEach((indirectShareholder) => {
          addIndirectEventRecordToDataAttribute(indirectShareholder);
        });
      }
    });
    console.log({ treeNodes: this.treeNodes });
    this.footer = [];
    console.log(this._events);
    this._events.map((shareholdingEvent: ShareholdingEvent) => {
      this.footer.push({
        eventId: shareholdingEvent.id,
        totalShares: shareholdingEvent.totalShares,
        totalSharesPercentage: shareholdingEvent.totalSharesPercentage,
        newShareIssued: shareholdingEvent.newShareIssued,
        preInvestmentValuation: shareholdingEvent.preInvestmentValuation,
        preSharePrice: shareholdingEvent.preSharePrice,
        preTotalShares: shareholdingEvent.preTotalShares,
        postInvestmentValuation: shareholdingEvent.postInvestmentValuation,
        postSharePrice: shareholdingEvent.postSharePrice,
        postTotalShares: shareholdingEvent.postTotalShares,
        amount: shareholdingEvent.amount,
        capitalStock: shareholdingEvent.capitalStock,
        style: { showPencil: false },
      });
    });
  }

  onPageChange($event: any) {}

  sendEditSharesRequest(record: ShareholdingRecord, col: any, shareholder: any) {
    const _newValue: number = this.editCell;
    if (record == undefined) {
      record = new ShareholdingRecord();
      record.shareholder = shareholder;
    }
    record.eventId = col.id;
    if (record.numberOfShares != _newValue) {
      record.numberOfShares = _newValue;
      this.shareholdingService.editRecord(this.entityId, record, this.entityType).subscribe((res) => {
        this.shareholders = res.shareholders;
        this.events = res.events;
        this.ngOnChanges();
        this.eventsChange.emit(this._events);
      });
    }
  }
  eventTypeEnumToLabel(event: any) {
    switch (event) {
      case 'TRANSFER':
        return 'Shares transfer';
      case 'SPLIT':
        return 'Shares split';
      case 'STOCK':
        return 'Existing structure';
      case 'CASHOUT':
        return 'Capital decrease';
      case 'CONVERSION':
        return 'Capital increase - Conversion';
      case 'INCREASE':
        return 'Capital increase – New Money';
      case 'INCORPORATION':
        return 'Capital increase – Reserves';
      case 'ENTRY':
        return 'Entry';
      case 'PRIOR_ENTRY':
        return 'Prior Entry';
      default:
        return event;
    }
  }

  deleteEvent(column: any) {
    console.log(column);
    this.confirmationDialogService
      .displayConfirmModal(
        `Are you sure you want to delete <b> ${this.eventTypeEnumToLabel(column.header.event)} ${
          column.header.date
        }</b> ?`,
      )
      .subscribe(() => {
        this.shareholdingService
          .removeShareholdingEvent(this.entityId, column.id, this.entityType, this.data)
          .subscribe((res) => {
            this.shareholders = res.shareholders;
            this.events = res.events;
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Shareholding Event Removed',
              'Success',
            );
            this.ngOnChanges();
            this.eventsChange.emit(this._events);
          });
      });
  }
  consoleLog(rowData) {
    console.log(rowData);
  }
  deleteShareholder(rowData) {
    this.confirmationDialogService
      .displayConfirmModal(
        `Are you sure you want to delete <b> ${rowData.node.data.shareholder.shareholderInfo.name} </b> ?`,
      )
      .subscribe(() => {
        this.shareholdingService
          .removeShareholder(this.entityId, rowData.node.data.shareholder.id, this.entityType, this.data)
          .subscribe((res) => {
            this.shareholders = res.shareholders;
            this.events = res.events;
            this.globalMessageService.customNotificationPopupGenerator(
              NotificationStatusEnum.Success,
              'Shareholder Removed',
              'Success',
            );
            this.ngOnChanges();
            this.eventsChange.emit(this._events);
          });
      });
  }
  showPanel($event, column, overlayPanel: OverlayPanel) {
    overlayPanel.toggle($event);
    this.selectedEvent = this._events.find((event: ShareholdingEvent) => column.id == event.id);
  }
  selectEvent(column: any) {
    console.log(column);
    this.onSelectEvent.emit(column.id);
    this.selectedColumn = column;
  }
  openAddShareholdersWindow() {
    this.addShareholder.emit();
  }
}
