import { Component, Input, NgModule, OnInit } from '@angular/core';
import { CdkDragDrop, DragDropModule, moveItemInArray, transferArrayItem } from '@angular/cdk/drag-drop';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ButtonModule } from 'primeng/button';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'q-dragDropSelection',
  templateUrl: './drag-drop-selection.component.html',
  styleUrls: ['./drag-drop-selection.component.css'],
})
export class DragDropSelectionComponent implements OnInit {
  @Input() key: string;
  @Input() selection: any[] = [];
  _suggestions: any[] = [];
  __allSuggestions: any[] = [];
  searchValue: string = '';
  @Input() set suggestions(value: any[]) {
    value = value.filter((v) => {
      return !this.selection.some((s) => v[this.key] == s[this.key]);
    });
    // value = value.map(v => v.visible = true);
    this._suggestions = value;
    this.__allSuggestions = [...this._suggestions];
  }
  constructor() {}

  ngOnInit() {}

  onSearchHandler() {
    this._suggestions = this.__allSuggestions.filter((s) =>
      s[this.key].toUpperCase().includes(this.searchValue.toUpperCase()),
    );
  }

  drop(event: CdkDragDrop<string[]>) {
    if (event.previousContainer === event.container) {
      moveItemInArray(event.container.data, event.previousIndex, event.currentIndex);
    } else {
      transferArrayItem(event.previousContainer.data, event.container.data, event.previousIndex, event.currentIndex);
    }
  }
}
@NgModule({
  declarations: [DragDropSelectionComponent],
  imports: [FormsModule, CommonModule, ButtonModule, DragDropModule, InputTextModule],
  exports: [DragDropSelectionComponent],
  // entryComponents: [DragDropSelectionComponent],
})
export class DragDropSelectionModule {}
