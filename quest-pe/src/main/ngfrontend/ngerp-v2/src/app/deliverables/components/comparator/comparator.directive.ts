import {
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewContainerRef,
} from '@angular/core';
import { AddMetricTemplateInstanceComponent } from '../add-metric-template-instance/add-metric-template-instance.component';
import { MetricTemplateInstance } from '../../models/MetricTemplateInstance';

@Directive({
  selector: '[ComparatorDirective]',
})
export class ComparatorDirective implements OnInit {
  @Output() chosenMetric: EventEmitter<any> = new EventEmitter<any>();
  @Input() columnType: string;
  @Input() metricCategory: string;
  @Input() selectedOptions: any;

  constructor(private container: ViewContainerRef, private resolver: ComponentFactoryResolver) {}

  ngOnInit(): void {
    if (this.columnType == 'indicator') {
      console.log(this.selectedOptions);
      this.createMetricSelector();
    }
  }

  createMetricSelector = () => {
    const compRef = this.container.createComponent(
      this.resolver.resolveComponentFactory(AddMetricTemplateInstanceComponent),
    );
    compRef.instance.data = { metric: new MetricTemplateInstance(), selectedOptions: { ...this.selectedOptions } };
    compRef.instance.usedToSearch = true;
    compRef.instance.metricCategory = this.metricCategory;
    compRef.instance.chosenMetric.subscribe((metric) => this.chosenMetric.emit(metric));
  };
}
