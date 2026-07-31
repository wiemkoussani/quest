import { Component, OnInit, Input, ViewChild, ViewContainerRef } from '@angular/core';
import { ComparatorComponent } from 'src/app/comparator/comparator/components/comparator/comparator.component';
import { LazyLoadService } from '../../../shared/services/lazy-load.service';

@Component({
  selector: 'app-impact-data-comparator',
  templateUrl: './impact-data-comparator.component.html',
  styleUrls: ['./impact-data-comparator.component.css'],
})
export class ImpactDataComparatorComponent implements OnInit {
  @ViewChild('comparator', { read: ViewContainerRef, static: true })
  comparatorContainer: ViewContainerRef;
  @Input() data: any;

  constructor(private lazyLoadService: LazyLoadService) {}

  ngOnInit() {
    this.lazyLoadService.loadModule(ComparatorComponent).then(() => {
      const factory = this.lazyLoadService.cfr.resolveComponentFactory(ComparatorComponent);
      const component = factory.create(this.comparatorContainer.parentInjector);
      component.instance.type = 'impactData';
      component.instance.config = this.data;
      this.comparatorContainer.insert(component.hostView);
    });
  }

  windowParameters(): any {
    let options: any = {};
    options.width = 1000;
    options.height = 700;
    return options;
  }
}
