import { Component, Input, OnInit } from '@angular/core';

export enum Operations {
  UPLOADING = 'Uploading',
  EXPORTING = 'Exporting',
  PROCESSING = 'Processing',
}

@Component({
  selector: 'app-waiting-state',
  templateUrl: './waiting-state.component.html',
  styleUrls: ['./waiting-state.component.css'],
})
export class WaitingStateComponent implements OnInit {
  protected readonly Operations = Operations;
  timeOutId_: ReturnType<typeof setTimeout>;
  waiting_: boolean = false;
  isContainerAppear_: boolean = false;
  /**
   * this will contain the item name that is processed
   */
  @Input() Item = 'Item';
  /**
   * operation that will appear
   *
   * the default operation is processing
   */
  @Input() operation = Operations.PROCESSING;

  /**
   * the component will disappear after disappearAfterWithMilliSecond
   * default value is 5000 ms
   */
  @Input() disappearAfterWithMilliSecond = 5000;

  /**
   * Required
   *
   * if waiting true the component appear else it disappears after 5000 ms
   * @param waiting
   */
  @Input() set waiting(waiting: boolean) {
    this.waiting_ = waiting;
    if (waiting == true) {
      this.isContainerAppear_ = true;
      this.persistContainerAfterScheduling();
    } else {
      this.scheduleRemoveContainer();
    }
  }
  ngOnInit(): void {}

  constructor() {}

  scheduleRemoveContainer() {
    this.timeOutId_ = setTimeout(() => {
      this.isContainerAppear_ = false;
    }, this.disappearAfterWithMilliSecond);
  }

  persistContainerAfterScheduling() {
    clearTimeout(this.timeOutId_);
  }
}
