import { Component, OnInit } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-date',
  templateUrl: './date.component.html',
  styleUrls: ['./date.component.css'],
})
export class DateComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Date',
    type: 'Date',
    mandatory: false,
    properties: {},
    relatedOverviewFields: [],
  };
  value: Date = null;
  deal: any;
  showOverviewFields: boolean = false;
  forValidation: boolean;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngOnInit() {
    console.log(this.deal);
  }
}
