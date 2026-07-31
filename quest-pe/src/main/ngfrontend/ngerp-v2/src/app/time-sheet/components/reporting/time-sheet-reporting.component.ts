import {
  Component,
  ComponentFactoryResolver,
  OnInit,
  ViewChild,
  ViewContainerRef,
  QueryList,
  ViewChildren,
} from '@angular/core';
import { MenuItem } from 'primeng/api';
import { InvestorDetailsTabs } from '../../../investors/models/InvestorEnum';
import { TimeSheetService } from '../../services/time-sheet.service';
import { ReportingCategoriesEnum } from '../../models/reporting-enum';
import { ChartsComponent } from './charts/charts.component';
import { isNil } from 'lodash';
import { noop } from 'rxjs';

@Component({
  selector: 'reporting',
  templateUrl: './time-sheet-reporting.component.html',
  styleUrls: ['./time-sheet-reporting.component.css'],
})
export class TimeSheetReportingComponent implements OnInit {
  @ViewChild('total', { read: ViewContainerRef, static: true }) totalContainer: ViewContainerRef;
  @ViewChild('other', { read: ViewContainerRef, static: true }) otherContainer: ViewContainerRef;
  @ViewChild('existing', { read: ViewContainerRef, static: true }) existingContainer: ViewContainerRef;
  @ViewChild('ongoing', { read: ViewContainerRef, static: true }) ongoingContainer: ViewContainerRef;
  @ViewChildren('activity', { read: ViewContainerRef }) activityContainer: QueryList<ViewContainerRef>;

  ReportingCategoriesEnum = ReportingCategoriesEnum;

  categories: any[] = [];

  items: any[] = [
    {
      label: 'Activity',
      category: null,
    },
  ];
  blockedSpinner: boolean;

  constructor(private timeSheetService: TimeSheetService, private resolver: ComponentFactoryResolver) {}

  ngOnInit() {
    this.getWorkCategories();
  }

  ngAfterViewInit(): void {
    this.blockedSpinner = true;
    this.activityContainer.changes.subscribe((containers) => {
      containers.toArray().forEach((container, index) => {
        this.injectChartComponent(this.items[index].category, `${this.items[index].label} Breakdown`, container);
        this.blockedSpinner = false;
      });
    });
  }

  getWorkCategories() {
    this.timeSheetService.getWorkCategories().subscribe((res) => {
      this.categories = [...res];
      this.categories.map((category) => {
        if (category.subCategories.length > 0) {
          let item = {
            label: category.label,
            category,
          };

          this.items.push(item);
        }
      });
    });
  }

  injectChartComponent(category: any, title: string, container: ViewContainerRef) {
    container.clear();
    const componentRef = container.createComponent(this.resolver.resolveComponentFactory(ChartsComponent));
    componentRef.instance.category = category;
    componentRef.instance.workCategories = this.categories;
    componentRef.instance.title = title;
  }


  injectChartComponentOld(type: number, title: string, container: ViewContainerRef) {
    container.clear();
    const componentRef = container.createComponent(this.resolver.resolveComponentFactory(ChartsComponent));
    componentRef.instance.reportingCategory = type;
    componentRef.instance.title = title;
  }
}
