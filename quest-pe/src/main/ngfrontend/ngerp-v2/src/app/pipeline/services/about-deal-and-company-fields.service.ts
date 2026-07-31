import { SpvDetailsComponent } from '../../portfolio/components/spv/spv-details/spv-details.component';
import { SPV_DETAILS_CONFIG } from '../../portfolio/portfolio.config';
import { Injectable } from '@angular/core';
import { WindowConfigService, WindowService } from 'window-lib';

@Injectable({
  providedIn: 'root',
})
export class AboutDealAndCompanyFieldsService {
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}

  openSPVDetails(spv) {
    this.windowService.openWindowDeprecated(
      SpvDetailsComponent,
      spv,
      this.windowConfigService.createConfig(SPV_DETAILS_CONFIG, spv.name),
    );
  }
}
