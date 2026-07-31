import { Component, EventEmitter, Input, Output } from '@angular/core';

@Component({
  selector: 'app-saved-search-Info',
  styleUrls: ['./saved-search-info.component.css'],
  templateUrl: './saved-search-info.component.html',
})
export class SavedSearchInfoComponent {
  @Input() currentSavedSearchName = '';
  @Output() cancel = new EventEmitter();
  onCancelClick() {
    this.cancel.emit();
  }
}
