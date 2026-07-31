import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class WindowService {
  private activeWindowId: string | null = null;
  setActiveWindow(windowId: string) {
    this.activeWindowId = windowId;
  }

  getActiveWindow() {
    return this.activeWindowId;
  }
}
