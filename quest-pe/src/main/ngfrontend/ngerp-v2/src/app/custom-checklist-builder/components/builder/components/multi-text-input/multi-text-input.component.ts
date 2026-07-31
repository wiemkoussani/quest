import { Component, OnInit } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-multi-text-input',
  templateUrl: './multi-text-input.component.html',
  styleUrls: ['./multi-text-input.component.css'],
})
export class MultiTextInputComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Multi Text Input',
    type: 'MultiInputTextComponent',
    mandatory: false,
    properties: {},
    relatedOverviewFields: [],
  };
  value = [];
  deal: any;
  showOverviewFields: boolean = false;
  forValidation: boolean;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngOnInit() {
    if (this.value === undefined) this.value = [];
  }
}
