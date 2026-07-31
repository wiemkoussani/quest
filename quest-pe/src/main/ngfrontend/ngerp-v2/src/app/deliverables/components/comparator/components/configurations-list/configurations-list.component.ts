import { Component, OnInit } from '@angular/core';
import { ComparatorConfiguration } from 'src/app/deliverables/models/comparator-configuration';
import { Window, WindowService, WindowConfigService } from 'window-lib';
import { ComparatorService } from 'src/app/deliverables/services/comparator.service';
import { config, noop } from 'rxjs';
import { ModuleLoadService } from 'src/app/utils/services/module-load.service';
import { DeliverableComparatorComponent } from '../../deliverable-comparator.component';
import { LARGE } from 'utils-lib';
import { isNil } from 'lodash';

@Component({
  selector: 'app-configurations-list',
  templateUrl: './configurations-list.component.html',
  styleUrls: ['./configurations-list.component.css'],
})
export class ConfigurationsListComponent extends Window implements OnInit {
  configs: ComparatorConfiguration[] = [];

  constructor(
    private comparatorService: ComparatorService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private moduleLoadService: ModuleLoadService,
  ) {
    super();
  }

  ngOnInit() {
    this.getConfigurations();
  }

  getConfigurations() {
    this.comparatorService.getConfigurationByCategory(this.data.category).subscribe((res) => {
      console.log(res);
      this.configs = [...res];
    });
  }

  loadComparatorConfig(config?: ComparatorConfiguration) {
    let data: any = { type: this.data.category };
    !isNil(config) ? (data.config = config) : noop();
    this.moduleLoadService.originModule = 'DeliverablesModule';
    this.windowService
      .openWindowDeprecated(
        DeliverableComparatorComponent,
        data,
        this.windowConfigService.createConfig(LARGE, `${this.data.category} Comparator`),
      )
      .then((window) => {
        window.onDataChange.subscribe((res) => {
          this.getConfigurations();
        });
      });
  }
}
