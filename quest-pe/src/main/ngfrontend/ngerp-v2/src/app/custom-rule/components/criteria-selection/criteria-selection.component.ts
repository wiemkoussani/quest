import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ComplianceEntityField } from 'models-lib';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';
import { LanguageService } from 'utils-lib';

@Component({
  selector: 'app-criteria-selection',
  templateUrl: './criteria-selection.component.html',
  styleUrls: ['./criteria-selection.component.css'],
})
export class CriteriaSelectionComponent implements OnInit {
  constructor(private languageService: LanguageService) {}
  selectedEntityFields: ComplianceEntityField[] = [];
  @Input() data: ComplianceEntityField[];
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();

  ngOnInit(): void {}
  get lang(): string {
    return this.languageService.lang;
  }
  cancel() {
    this.closeEvent.emit();
  }
  selectField(event: CdkDragDrop<any>) {
    console.log(event);
    if (event.container === event.previousContainer) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
      return;
    }
    this.selectedEntityFields.push(event.previousContainer.data[event.previousIndex]);
  }
  save() {
    this.dataChangeEvent.emit(this.selectedEntityFields);
    this.closeEvent.emit();
  }
  deleteField(index) {
    this.selectedEntityFields.splice(index, 1);
  }
}
