import { Component, EventEmitter, Input, NgModule, Output } from '@angular/core';
import { CommonModule } from '@angular/common';
import { MenuItem } from 'primeng/api';
import { RouterModule } from '@angular/router';
import { CalendarModule } from 'primeng/calendar';
import { FormsModule } from '@angular/forms';
import { OverlayPanelModule } from 'primeng/overlaypanel';
import { InputTextModule } from 'primeng/inputtext';

@Component({
  selector: 'custom-steps',
  templateUrl: './custom-steps.component.html',
  styleUrls: ['./custom-steps.component.css'],
})
export class CustomStepsComponent {
  @Input() activeIndex: number = 0;

  @Input() model: any[];

  @Input() submitted: boolean = false;

  @Input() readonly: boolean = true;

  @Input() style: any;

  @Input() styleClass: string;

  @Output() activeIndexChange: EventEmitter<any> = new EventEmitter();

  @Input() editFromCompany: boolean = false;

  @Input() orientation: string = 'horizontal';

  itemClick(event: Event, item: MenuItem, i: number) {
    if (this.readonly || item.disabled) {
      event.preventDefault();
      return;
    }

    this.activeIndexChange.emit(i);

    if (!item.url) {
      event.preventDefault();
    }

    if (item.command) {
      item.command({
        originalEvent: event,
        item,
        index: i,
      });
    }
  }
}
