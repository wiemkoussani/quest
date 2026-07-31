import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'app-confirmation-dialog-msg-container',
  templateUrl: './confirmation-dialog-msg-container.component.html',
  styleUrls: ['./confirmation-dialog-msg-container.component.css'],
})
export class ConfirmationDialogMsgContainerComponent implements OnInit {
  message: string = '';

  constructor() {}

  @Input()
  set data(inputDataFromWindow: any) {
    this.message = inputDataFromWindow.message;
  }

  ngOnInit() {}
}
