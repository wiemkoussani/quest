import {
  Component,
  ElementRef,
  EventEmitter,
  Input,
  NgModule,
  OnChanges,
  OnInit,
  Output,
  Renderer2,
  SimpleChanges,
  ViewChild,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ScrollPanelModule } from 'primeng/scrollpanel';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { CdkDragDrop, DragDropModule, moveItemInArray } from '@angular/cdk/drag-drop';
import { InputTextModule } from 'primeng/inputtext';
import { ConfirmationDialogService, WindowService, WindowConfigService } from 'window-lib';
import { TeamMember, EntityAuditEnum } from 'models-lib';
import { ProcessArtifact } from '../../../process-builder/models/process-artifact';
import { ProcessStep } from '../../../process-builder/models/process-step';
import { ObsoleleArtifact } from '../../../process-builder/models/obsolele-artifact';
import { ObsoleteStep } from '../../../process-builder/models/obsolete-step';
import { isNil } from 'lodash';
import { FeatureToggleService } from '../../services/feature-toggle.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../services/shared-audit.service';
import { RevisionsListComponent } from '../revisions-list/revisions-list.component';
import { REVISIONS_LIST_CONFIG } from '../../config/audits.config';
import { TransitionItem } from '../../../workflow/models/transition-item';
import { ProcessFieldsForm } from 'src/app/process-builder/models/process-fields-form';
import { StepType } from 'src/app/process-builder/models/step-type';
import { ProcessCheckList } from '../../../process-builder/models/process-check-list';
import { TranslateService } from '@ngx-translate/core';
@Component({
  selector: 'q-ordered-items',
  templateUrl: './ordered-items.component.html',
  styleUrls: ['./ordered-items.component.css'],
})
export class OrderedItemsComponent extends AuditComponent implements OnInit, OnChanges {
  @Input() lastReachedRank: number;
  @Input() items: Item[] = [];
  @Input() isEditMode: boolean;
  @Input() readonly: boolean = false;
  @Output() onItemChange = new EventEmitter();
  @ViewChild('dialogForm', { static: true }) dialogForm: any;
  currentItem: Item;
  dialogHeader: string = '';
  itemDialog = new Item();
  isDialogDisplayed: boolean = false;
  isSaveDialogButtonClicked: boolean = false;
  procesLabel: string;
  addItemDialog: boolean = false;
  translateData: any;
  constructor(
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private confirmationDialogService: ConfirmationDialogService,
    private featureToggleService: FeatureToggleService,
    private translateService: TranslateService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    this.translateService.get('WORKFLOW').subscribe((res) => {
      this.translateData = res;
    });
  }
  ngOnInit() {
    console.log(this.items);

    this.dialogForm.control.markAsUntouched();
    this.dialogForm.control.markAsPristine();
    this.items.sort((a, b) => (a.rank > b.rank ? 1 : -1));
    console.log(this.items);

    if (!isNil(this.lastReachedRank)) {
      this.currentItem = this.items.find((item) => item.rank == this.lastReachedRank);
    } else {
      this.currentItem = this.items.find((item) => item.rank == 1);
      this.onItemChange.emit(this.currentItem);
    }
    this.procesLabel = this.translateData.WORKFLOW_PROCESS;
  }
  ngOnChanges(changes: SimpleChanges): void {
    this.dialogForm.control.markAsUntouched();
    this.dialogForm.control.markAsPristine();
    this.items.sort((a, b) => (a.rank > b.rank ? 1 : -1));
    if (!isNil(this.lastReachedRank) && !isNil(this.items)) {
      if (!isNil(this.items.find((item) => item.status == 'CURRENT'))) {
        this.currentItem = this.items.find((item) => item.status == 'CURRENT');
      } else {
        this.currentItem = this.items.find((item) => item.rank == this.lastReachedRank);
      }
    } else {
      this.currentItem = this.items.find((item) => item.rank == 1);
    }
    this.onItemChange.emit(this.currentItem);
  }
  onItemClickHandler(item: Item) {
    this.currentItem = item;
    this.onItemChange.emit(this.currentItem);
  }
  onItemClick(item: Item) {
    if (this.readonly) {
      this.currentItem = item;
      this.onItemChange.emit(this.currentItem);
    }
  }
  drop(event: CdkDragDrop<string[]>) {
    console.log({ event });
    moveItemInArray(this.items, event.previousIndex, event.currentIndex);
    let mutatedSubListLeftIndex = event.previousIndex;
    let mutatedSubListRightIndex = event.currentIndex;
    if (event.previousIndex > event.currentIndex) {
      [mutatedSubListLeftIndex, mutatedSubListRightIndex] = [mutatedSubListRightIndex, mutatedSubListLeftIndex];
    }
    this.updateRanks(mutatedSubListLeftIndex, mutatedSubListRightIndex, 'dragDrop');
  }
  updateRanks(mutatedSubListLeftIndex, mutatedSubListRightIndex, action: 'dragDrop' | 'delete') {
    for (let i = mutatedSubListLeftIndex; i <= mutatedSubListRightIndex; i++) {
      if (action == 'dragDrop') {
        this.items[i].rank = i + 1;
      }
      if (action == 'delete') {
        this.items[i].rank -= 1;
      }
    }
  }
  deleteItem(item: Item) {
    this.confirmationDialogService
      .displayConfirmModal(`Do you really want to delete the ${item.rank}th step ?`)
      .subscribe(() => {
        const deletedStatusIndex = this.items.indexOf(item);
        this.items.splice(deletedStatusIndex, 1);
        this.updateRanks(deletedStatusIndex, this.items.length - 1, 'delete');
        this.currentItem = this.items.find((item) => item.rank == 1);
        this.onItemChange.emit(this.currentItem);
      });
  }
  openAddItemDialog() {
    this.itemDialog = new Item();
    this.isSaveDialogButtonClicked = false;
    this.dialogHeader = `ADD NEW ${this.procesLabel} STEP`;
    this.addItemDialog = true;
    this.isDialogDisplayed = true;
  }
  openEditItemDialog(item) {
    this.dialogHeader = `EDIT ${this.procesLabel} STEP`;
    this.addItemDialog = false;
    this.isDialogDisplayed = true;
    this.itemDialog = new Item();
    Object.assign(this.itemDialog, item);
  }

  viewHistory(item) {
    const title = 'Revisions';
    const data = { entity: item, entityName: EntityAuditEnum.PROCESS_STEP_DEFINITION };
    this.windowService
      .openWindowDeprecated(
        RevisionsListComponent,
        data,
        this.windowConfigService.createConfig(REVISIONS_LIST_CONFIG, title),
      )
      .then(() => {});
  }

  addItem() {
    this.isSaveDialogButtonClicked = true;
    const isValidAdd = this.dialogForm.form.valid && !this.hasDuplicateSteps();
    if (isValidAdd) {
      this.itemDialog.rank = this.items.length + 1;
      this.items.push(this.itemDialog);
      this.isDialogDisplayed = false;
      this.isSaveDialogButtonClicked = false;
    }
  }
  editItem() {
    this.isSaveDialogButtonClicked = true;
    const isValidAdd = this.dialogForm.form.valid && !this.hasDuplicateSteps();
    if (isValidAdd) {
      Object.assign(
        this.items.find((item) => item.rank == this.itemDialog.rank),
        this.itemDialog,
      );
      this.isDialogDisplayed = false;
      this.isSaveDialogButtonClicked = false;
    }
  }
  hasDuplicateSteps() {
    if (this.addItemDialog)
      return this.items.find((item) => item.label.toUpperCase() == this.itemDialog.label.toUpperCase());
    if (!this.addItemDialog)
      return this.items.find(
        (item) => item.label.toUpperCase() == this.itemDialog.label.toUpperCase() && item.rank != this.itemDialog.rank,
      );
  }
}
export class Item {
  id: number;
  rank: number;
  label: string;
  description?: string;
  hasArtifacts?: boolean = false;
  type: string;
  validators?: TeamMember[];
  requiredValidations?: number;
  artifacts?: ProcessArtifact[];
  obsoleteArtifacts?: ObsoleleArtifact[];
  obsoleteSteps?: ObsoleteStep[];
  nextStepsRanks: number[];
  status?: any;
  processMandatoryFieldsDefinition: ProcessFieldsForm;
  processChecklistDefinitionDto: ProcessCheckList;
  constructor() {
    this.id = null;
    this.rank = null;
    this.label = '';
    this.description = '';
    this.hasArtifacts = false;
    this.type = StepType.VALIDATION;
    this.validators = [];
    this.requiredValidations = 0;
    this.artifacts = [];
    this.obsoleteArtifacts = [];
    this.obsoleteSteps = [];
    this.nextStepsRanks = [];
    this.processMandatoryFieldsDefinition = new ProcessFieldsForm();
    this.processChecklistDefinitionDto = new ProcessCheckList();
  }
}
@NgModule({
  declarations: [OrderedItemsComponent],
  imports: [CommonModule, ScrollPanelModule, DialogModule, FormsModule, ButtonModule, DragDropModule, InputTextModule],
  exports: [OrderedItemsComponent],
})
export class ProcessItemsModule {}
