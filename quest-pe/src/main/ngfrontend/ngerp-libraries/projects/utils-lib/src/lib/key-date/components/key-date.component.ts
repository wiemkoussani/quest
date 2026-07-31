import { Component, Input, NgModule, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { CalendarModule } from 'primeng/calendar';
import { FormsModule } from '@angular/forms';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextModule } from 'primeng/inputtext';
import { TooltipModule } from 'primeng/tooltip';
import { TranslateModule } from '@ngx-translate/core';

@Component({
  selector: 'key-date',
  templateUrl: './key-date.component.html',
  styleUrls: ['./key-date.component.css'],
})
export class KeyDateComponent implements OnInit {
  @Input() item: any;
  @Input() submitted: boolean = false;
  @Input() edit: boolean = false;
  showCalendar: boolean = false;
  showInput: boolean = false;

  @Input() readonly: boolean = false;
  @Input() orientation: string;

  constructor() {}

  ngOnInit(): void {}

  changeValue() {
    if (this.edit) {
      this.showCalendar = this.item.type === 'Date';
      this.showInput = this.item.type !== 'Date';
    }
  }
  removeDateValue(event) {
    event.value = null;
  }
}
