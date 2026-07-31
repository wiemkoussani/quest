import { EventEmitter, Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class FullScreenUtilsService {
  isFullScreen: EventEmitter<boolean> = new EventEmitter();
  constructor() {}

  expand() {
    this.isFullScreen.emit(true);
  }

  compress() {
    this.isFullScreen.emit(false);
  }
}
