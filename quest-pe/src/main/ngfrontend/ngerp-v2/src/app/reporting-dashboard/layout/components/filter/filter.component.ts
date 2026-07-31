import { Component, Input, OnInit, ViewChild } from '@angular/core';
import { ReportingTypes } from '../../../../utils/config/Reporting-Utils';
import { DealFilterComponent } from '../deal-filter/deal-filter.component';

@Component({
  selector: 'filter',
  templateUrl: './filter.component.html',
  styleUrls: ['./filter.component.css'],
})
export class FilterComponent implements OnInit {
  @ViewChild(DealFilterComponent) dealFilter: DealFilterComponent;
  @Input() reportingType: any;
  display: boolean = true;
  reportingTypes = ReportingTypes;

  constructor() {}

  ngOnInit() {}
}
