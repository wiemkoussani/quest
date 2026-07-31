import { Component, OnInit } from '@angular/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { WindowConfigService, WindowService } from 'window-lib';

@Component({
  selector: 'app-checklist-item',
  templateUrl: './checklist-item.component.html',
  styleUrls: ['./checklist-item.component.css'],
})
export class ChecklistItemComponent implements OnInit {
  schema = {
    input: true,
    label: 'New Checklist Item',
    type: 'ChecklistItem',
    mandatory: false,
    properties: {
      defaultValue: { response: 'null', comment: '' },
    },
    relatedOverviewFields: [],
  };
  value = { response: '', comment: '' };
  responseIconList = {
    null: 'fa fa-question response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  displayComment = false;
  responseClassMap = {
    null: 'question',
    YES: 'check',
    NO: 'times',
    ONGOING: 'refresh',
    N_A: 'ban',
  };
  deal: any;
  showOverviewFields: boolean = false;
  mode: string;
  forValidation: boolean;
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {
    this.value = {
      response: this.schema.properties.defaultValue.response,
      comment: this.schema.properties.defaultValue.comment,
    };
  }

  ngOnInit() {
    console.log(this.forValidation);
    // this.value.response = this.schema.properties.defaultValue.response;
  }
  showResponse(event, overlaypanel: OverlayPanel, itemLabel: string) {
    console.log(event, overlaypanel);
    overlaypanel.toggle(event);
  }
  showComment() {
    this.displayComment ? (this.displayComment = false) : (this.displayComment = true);
  }
  responseResult(response: string, overlaypanel?: OverlayPanel) {
    console.log(response, overlaypanel);
    overlaypanel.hide();
    this.value.response = response;
    this.schema.properties.defaultValue.response = response;
  }

}
