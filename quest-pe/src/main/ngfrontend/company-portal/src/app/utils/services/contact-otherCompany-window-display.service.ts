import { EventEmitter, Injectable } from '@angular/core';
import { WindowDisplayDirectiveConfiguration } from 'models-lib';
import { INTRO_CONFIG_COMPANY, WindowConfig, WindowConfigService, WindowService } from 'window-lib';
import { AddCompanySummaryComponent } from 'company-deal-lib';
import { TranslateService } from '@ngx-translate/core';

@Injectable({
  providedIn: 'root',
})
export class ContactOtherCompanyWindowDisplayService {
  dataInput: WindowDisplayDirectiveConfiguration;
  entity: any;
  relatedEntity: any;
  entityChange: EventEmitter<any> = new EventEmitter();
  componentName: any;

  constructor(
    private translateService: TranslateService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
  ) {
    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  onclick() {
    let windowConf: WindowConfig = {
      width: 550,
      title: '',
      tutoInfo: INTRO_CONFIG_COMPANY.addcompany,
    };
    if (this.dataInput.type == 'OTHER_COMPANY') {
      this.windowService
        .openWindow(
          AddCompanySummaryComponent,
          { category: { category: 'OTHER', value: 'Other' }, isQuickAddOtherCompany: true },
          this.windowConfigService.createConfig(windowConf, this.componentName.ADD_OTHER_COMPANY),
        )
        .then((otherCompanyWindow) => {
          otherCompanyWindow.onDataChange.subscribe((company) => {
            let entry: any = {};
            entry = { id: company.id, name: company.name, type: 'OTHER_COMPANY' };
            this.dataInput.complexity == 'Multiple' ? this.handleMultipleEntries(entry) : this.entityChange.emit(entry);
          });
        });
    }
  }
  handleMultipleEntries(entry) {
    this.entity = [...this.entity, entry];
    this.entityChange.emit(this.entity);
  }
}
