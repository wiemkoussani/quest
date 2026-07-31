import { Component, Input, OnInit } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-inputtext',
  templateUrl: './input-text.component.html',
  styleUrls: ['./input-text.component.css'],
})
export class InputTextComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Text Input',
    type: 'InputTextComponent',
    mandatory: false,
    properties: {},
    relatedOverviewFields: [],
  };
  value = '';
  deal: any;
  showOverviewFields: boolean = false;
  forValidation: boolean;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}
  ngOnInit() {}
}
