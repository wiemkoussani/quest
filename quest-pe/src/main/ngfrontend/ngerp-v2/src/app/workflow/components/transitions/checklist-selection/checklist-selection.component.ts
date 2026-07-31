import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2, ViewChild } from '@angular/core';
import { CustomChecklistService } from '../../../../custom-checklist-builder/services/custom-checklist.service';
import { ChecklistComponent } from '../../../../custom-checklist-builder/components/renderer/checklist/checklist.component';
import { LARGE, AuditComponent } from 'utils-lib';
import { WindowService, WindowConfigService } from 'window-lib';
import { TransitionItem } from '../../../models/transition-item';
import { CustomChecklist } from '../../../../custom-checklist-builder/models/CustomChecklist';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';
import { Table } from 'primeng/table';

@Component({
  selector: 'app-checklist-selection',
  templateUrl: './checklist-selection.component.html',
  styleUrls: ['./checklist-selection.component.css'],
})
export class ChecklistSelectionComponent extends AuditComponent implements OnInit {
  @ViewChild('dt', { static: true }) table: Table;
  @Input() checklists: CustomChecklist[] = [];
  @Input() data: TransitionItem = new TransitionItem();
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  cols = [];
  itemPerPage: number = 10;
  totalRecords: number;
  selectedChecklist: CustomChecklist = null;
  searchQuery: string = '';
  constructor(
    private customChecklistService: CustomChecklistService,
    private windowService: WindowService,
    private translateService: TranslateService,
    private windowConfigService: WindowConfigService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    let translateData;
    translateService.get('TABLE').subscribe((res) => {
      translateData = res;
    });
    this.cols = [
      { field: 'ChecklistName', header: translateData.CHECKLIST_NAME, width: '15%' },
      { field: 'Description', header: 'Description', width: '30%' },
    ];
  }

  ngOnInit() {
    this.customChecklistService.getCustomChecklists(1, this.itemPerPage, this.searchQuery).subscribe((res) => {
      this.totalRecords = res['count'];
      this.checklists = res['results'];
      this.checklists = [null, ...this.checklists];
      if (this.data.checklistInstance != null) {
        this.selectedChecklist = this.checklists.find(
          (checklist) => checklist != null && checklist.id == this.data.checklistInstance.checklistMetaData.id,
        );
      }
    });
  }
  getPage(event) {
    if (event.first == 0) {
    } else {
      this.customChecklistService
        .getCustomChecklists(event.first / this.itemPerPage + 1, this.itemPerPage, this.searchQuery)
        .subscribe((res) => {
          this.setPage(res['results'], event.first / this.itemPerPage + 1);
        });
    }
  }
  setPage(data, page) {
    let index: number = (page - 1) * this.itemPerPage;
    if (this.checklists[index] == undefined) {
      data.map((checklist) => {
        this.checklists[index] = checklist;
        index++;
      });
    }
  }

  previewChecklist(checklist) {
    this.customChecklistService.getChecklistInstanceByChecklistMetaDataId(checklist.id).subscribe((res) => {
      this.windowService.openWindowDeprecated(
        ChecklistComponent,
        { checklistInstance: res },
        this.windowConfigService.createConfig(LARGE, `Preview Checklist: ${res.checklistMetaData.name}`),
      );
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
  save() {
    this.dataChangeEvent.emit(this.selectedChecklist);
    this.closeEvent.emit();
  }

  onSearchQueryChange(searchQuery: string) {
    this.searchQuery = searchQuery;
    this.customChecklistService.getCustomChecklists(1, this.itemPerPage, this.searchQuery).subscribe((res) => {
      this.totalRecords = res['count'];
      this.checklists = res['results'];
      this.checklists = [null, ...this.checklists];
    });
  }
}
