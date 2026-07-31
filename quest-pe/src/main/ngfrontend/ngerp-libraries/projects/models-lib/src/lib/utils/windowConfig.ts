import { EventEmitter } from '@angular/core';

export enum ModalTypeEnum {
  ALERT = 'ALERT',
  CONFIRM = 'CONFIRM',
  INFORMATION = 'INFORMATION',
}

export class WindowConfig {
  type?: ModalTypeEnum;
  title?: string;
  width?: number;
  height?: number;
  resizable?: boolean;
  maximizable?: boolean;
  promiseHandler?: Promise<any>;
  centered?: boolean;
  fullScreen?: boolean;
  sendNewCredentials?: boolean = false;
  tutoInfo?: any;

  onClose?: EventEmitter<any> = new EventEmitter();
  defaultClose?: EventEmitter<any> = new EventEmitter();
  onDataChange?: EventEmitter<any> = new EventEmitter();

  constructor(width: number = 0, height: number = 0) {
    this.width = width;
    this.height = height;
  }
}
