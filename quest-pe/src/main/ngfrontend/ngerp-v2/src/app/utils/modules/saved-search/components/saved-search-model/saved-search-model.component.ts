import { Component, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { FormGroup, NgForm, NgModel } from '@angular/forms';

@Component({
  selector: 'app-saved-search-model',
  templateUrl: './saved-search-model.component.html',
  styleUrls: ['./saved-search-model.component.css'],
})
export class SavedSearchModelComponent {
  @ViewChild('firstInput') firstInput: NgModel;
  @Input() savedSearchModel = {
    name: '',
    description: '',
  };
  @Output() cancelSearch = new EventEmitter();
  @Output() saveSearch = new EventEmitter();

  cancelSavedSearch() {
    this.cancelSearch.emit(this.savedSearchModel);
  }

  save() {
    if (this.firstInput.valid) {
      this.saveSearch.emit(this.savedSearchModel);
    }
  }
}
