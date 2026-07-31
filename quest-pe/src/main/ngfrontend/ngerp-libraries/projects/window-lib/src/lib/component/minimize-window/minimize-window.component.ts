import { Component, OnInit } from '@angular/core';
import { DynamicWindowComponent } from '../dynamic-window/dynamic-window.component';
import { WindowService } from '../../service/window.service';

@Component({
  selector: 'lib-minimize-window',
  templateUrl: './minimize-window.component.html',
  styleUrls: ['./minimize-window.component.css', './dark-minimize-window.component.css'],
})
export class MinimizeWindowComponent implements OnInit {
  constructor(private windowService: WindowService) {}

  ngOnInit(): void {}

  displayMinimizedWindowsList(): boolean {
    return this.windowService.activeWindows[this.windowService.actualDesktop].length > 0;
    // return this.windowService.minimizedWindows[this.windowService.actualDesktop].length > 0;
  }

  getMinimizedWindows(): DynamicWindowComponent[] {
    return [...this.windowService.minimizedWindows[this.windowService.actualDesktop]];
  }
  displayMinimizedWindow(window: DynamicWindowComponent) {
    this.windowService.displayMinimizedWindow(window);
  }
  minimizeAllWindows() {
    this.windowService.minimizeAllWindows();
  }
}
