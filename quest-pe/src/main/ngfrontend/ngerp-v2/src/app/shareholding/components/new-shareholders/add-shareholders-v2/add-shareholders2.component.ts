import { Component, OnInit, ViewChild } from '@angular/core';
import { SearchDirective } from 'utils-lib';
import { WindowDisplayConfiguration } from 'models-lib';
import { SearchService } from '../../../../utils/services/search.service';
import { Shareholder2 } from '../../../models/shareholder2';
import { Window } from 'window-lib';

@Component({
  selector: 'app-add-shareholders-v2',
  templateUrl: './add-shareholders2.component.html',
  styleUrls: ['./add-shareholders2.component.css'],
})
export class AddShareholders2Component extends Window implements OnInit {
  @ViewChild('searchDirective', { static: true }) schDirective: SearchDirective;
  shareholder: Shareholder2;
  history: Shareholder2[] = [];
  windowDisplayConfig: WindowDisplayConfiguration;
  withDetails: any = false;
  constructor(private searchService: SearchService) {
    super();
    this.shareholder = new Shareholder2();
    this.windowDisplayConfig = new WindowDisplayConfiguration();
  }
  ngOnInit() {
    console.log(this.shareholder);
    this.searchName({ query: ' ' });
  }
  searchName(event) {
    // this.schDirective.searchResults[0] = new OtherShareholder();
    if (event.query.length != 0) {
      this.schDirective.asyncSearch(event, this.searchService.searchGlobalEntity, null);
    } else {
      this.schDirective.searchResults = [...this.schDirective.searchResults];
    }
  }
  clearItem(field: string) {
    switch (field) {
      case 'ShareholderType': {
        this.shareholder.type = null;
        break;
      }
      case 'Shareholder': {
        this.shareholder.shareholder = null;
        break;
      }
      default: {
        break;
      }
    }
  }
  saveShareholder() {
    if (this.shareholder.shareholder != null) {
      this.dataChangeEvent.emit(this.shareholder);
      this.closeEvent.emit();
    }
  }
  cancel() {
    this.closeEvent.emit();
  }
  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }
}
