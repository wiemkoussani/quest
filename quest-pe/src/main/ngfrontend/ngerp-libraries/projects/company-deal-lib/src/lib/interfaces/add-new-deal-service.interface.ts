import { WindowConfigService, WindowService } from 'window-lib';

export interface AddNewDealServiceInterface {
  openWindow(windowService: WindowService, windowConfigService: WindowConfigService, title: string, data: any);
}
