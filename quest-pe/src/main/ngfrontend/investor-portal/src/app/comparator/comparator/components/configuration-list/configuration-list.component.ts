import { Component, OnInit, Input, ViewChild, ViewContainerRef } from '@angular/core';
import { ComparatorConfigurationDto } from 'src/app/comparator/comparator/models/comparator-configuration-dto';
import { ComparatorService } from '../../services/comparator.service';
import { WindowService } from '../../../../shared/components/window/service/window.service';
import { FinancialComparatorComponent } from '../../../../financial-comparator/components/financial-comparator/financial-comparator.component';
import { ImpactDataComparatorComponent } from '../../../../impact-data-comparator/components/impact-data-comparator/impact-data-comparator.component';

@Component({
  selector: 'app-configuration-list',
  templateUrl: './configuration-list.component.html',
  styleUrls: ['./configuration-list.component.css'],
  providers: [ComparatorService],
})
export class ConfigurationListComponent implements OnInit {
  @Input() data: any;
  @ViewChild('component', { read: ViewContainerRef, static: true })
  component: ViewContainerRef;

  configs: ComparatorConfigurationDto[] = [];

  constructor(private comparatorService: ComparatorService, private windowService: WindowService) {}

  ngOnInit() {
    if (this.data == 'Financial') {
      this.comparatorService.getFinancialComparatorConfigurations().subscribe((res) => {
        this.configs = res;
      });
    } else {
      this.comparatorService.getImpactDataComparatorConfigurations().subscribe((res) => {
        this.configs = res;
      });
    }
  }

  loadComparatorConfig(config) {
    if (this.data == 'Financial') {
      this.windowService.openWindow(FinancialComparatorComponent, config.id, ' Financials Comparator');
    } else {
      this.windowService.openWindow(ImpactDataComparatorComponent, config.id, ' Impact Data Comparator');
    }
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 708;
    return options;
  }
}
