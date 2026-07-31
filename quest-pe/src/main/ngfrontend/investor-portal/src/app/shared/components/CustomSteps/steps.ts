import { NgModule, Component, Input, Output, EventEmitter } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterModule } from '@angular/router';
import { MenuItem } from 'primeng/api';

@Component({
  selector: 'custom-steps',
  templateUrl: './CustomSteps.html',
  styleUrls: ['./steps.css'],
})
export class Steps {
  @Input() activeIndex: number = 0;

  @Input() model: any[];

  @Input() readonly: boolean = true;

  @Input() style: any;

  @Input() styleClass: string;

  @Output() activeIndexChange: EventEmitter<any> = new EventEmitter();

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

@NgModule({
  imports: [CommonModule, RouterModule],
  exports: [Steps, RouterModule],
  declarations: [Steps],
})
export class CustomStepsModule {}
