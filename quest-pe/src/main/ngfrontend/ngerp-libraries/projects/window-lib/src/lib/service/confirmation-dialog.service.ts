import { Injectable, EventEmitter } from '@angular/core';
import { WindowService } from './window.service';
import { ConfirmationDialogMsgContainerComponent } from '../component/confirmation-dialog-msg-container/confirmation-dialog-msg-container.component';
import { WindowConfig, ModalTypeEnum } from '../component/windowConfig';
import { Util } from '../component/util';
import { Subject } from 'rxjs';
import { DynamicModalComponent } from '../component/dynamic-modal/dynamic-modal.component';

@Injectable({
  providedIn: 'root',
})
export class ConfirmationDialogService {
  constructor(private windowService: WindowService) {}

  displayConfirmModal(msg, config?: WindowConfig): EventEmitter<any> {
    let defaultModalConfig: WindowConfig = {
      type: ModalTypeEnum.CONFIRM,
      title: 'Confirmation',
      width: 400,
      height: 200,
    };
    let confirmModalConfig = Util.extendAndOmitUndefined(defaultModalConfig, config);
    return this.windowService.openModal(ConfirmationDialogMsgContainerComponent, { message: msg }, confirmModalConfig);
  }

  displayDynamicConfirmModal(msg, config?: WindowConfig): DynamicModalComponent {
    let defaultModalConfig: WindowConfig = {
      type: ModalTypeEnum.CONFIRM,
      title: 'Confirmation',
      width: 400,
      height: 200,
    };
    let confirmModalConfig = Util.extendAndOmitUndefined(defaultModalConfig, config);
    return this.windowService.openDynamicModal(
      ConfirmationDialogMsgContainerComponent,
      { message: msg },
      confirmModalConfig,
    );
  }

  displayAlertModal(msg, config?: WindowConfig) {
    let defaultModalConfig: WindowConfig = {
      type: ModalTypeEnum.ALERT,
      title: 'Alert',
      width: 400,
      height: 200,
    };
    let alertModalConfig = Util.extendAndOmitUndefined(defaultModalConfig, config);
    this.windowService.openModal(ConfirmationDialogMsgContainerComponent, { message: msg }, alertModalConfig);
  }

  displayDetailsModal(msg, config?: WindowConfig): EventEmitter<any> {
    let defaultModalConfig: WindowConfig = {
      type: ModalTypeEnum.INFORMATION,
      title: 'Alert',
      width: 400,
      height: 200,
    };
    let confirmModalConfig = Util.extendAndOmitUndefined(defaultModalConfig, config);
    return this.windowService.openModal(ConfirmationDialogMsgContainerComponent, { message: msg }, confirmModalConfig);
  }
}
