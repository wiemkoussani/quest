import { Component, OnInit } from '@angular/core';
import { SelectItem } from 'primeng/api';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-dropdown',
  templateUrl: './dropdown.component.html',
  styleUrls: ['./dropdown.component.css'],
})
export class DropdownComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Dropdown',
    type: 'Dropdown',
    mandatory: false,
    properties: {
      suggestions: [],
    },
    relatedOverviewFields: [],
  };
  filteredSuggestions: SelectItem[];
  value: string = null;
  deal: any;
  showOverviewFields: boolean = false;
  forValidation: boolean;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngOnInit() {
    console.log(this.forValidation);
  }

  search($event: any) {
    let aux: any[] = [];
    this.schema.properties.suggestions
      .filter((type) => type.toLowerCase().includes($event.query))
      .map((typ) => {
        aux.push(typ);
      });
    this.filteredSuggestions = [...aux];
  }
}
