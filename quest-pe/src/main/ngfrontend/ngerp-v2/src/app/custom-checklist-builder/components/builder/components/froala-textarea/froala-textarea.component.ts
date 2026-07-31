import { Component, OnInit } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-froala-textarea',
  templateUrl: './froala-textarea.component.html',
  styleUrls: ['./froala-textarea.component.css'],
})
export class FroalaTextareaComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Froala Textarea',
    type: 'FroalaTextarea',
    mandatory: false,
    properties: {
      defaultValue: '',
    },
    relatedOverviewFields: [],
  };
  value = this.schema.properties.defaultValue;
  deal: any;
  showOverviewFields: boolean = false;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  ngOnInit() {}
}
