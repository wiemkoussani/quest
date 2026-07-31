import { Injectable } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';
import { DealDetailsComponent } from '../../pipeline/components/deal-details/deal-details.component';
import { LARGE } from 'utils-lib';

@Injectable({
  providedIn: 'root',
})
export class AddNewDealService {
  openWindow(windowService: WindowService, windowConfigService: WindowConfigService, title: string, data: any) {
    windowService
      .openWindowDeprecated(DealDetailsComponent, data, windowConfigService.createConfig(LARGE, title))
      .then((dealWindow) => {
        dealWindow.onClose.subscribe((res) => {
          windowService.removeFromActiveWindow(dealWindow);
        });
      });
  }
}
