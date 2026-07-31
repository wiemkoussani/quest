import {
  Directive,
  ViewContainerRef,
  ComponentFactoryResolver,
  HostListener,
  Input,
  Output,
  EventEmitter,
} from '@angular/core';
import { DataInputComponent } from './components/data-input/data-input.component';
import { InputDataTypeEnum } from './notices-config';

@Directive({
  selector: '[NoticePDFInputData]',
})
export class InputDataDirective {
  @Output() valueChanged: EventEmitter<any> = new EventEmitter<any>();
  @Input() model: any;
  @Input() isDisplayMode: boolean;
  @Input() dataType: InputDataTypeEnum = InputDataTypeEnum.TEXT;
  @Input() placeholder: string = '';
  @Input() isPercentage: boolean;
  component: DataInputComponent;

  constructor(private container: ViewContainerRef, private resolver: ComponentFactoryResolver) {}

  ngOnInit(): void {
    this.createInputDataComponent();
  }

  createInputDataComponent = () => {
    const compRef = this.container.createComponent(this.resolver.resolveComponentFactory(DataInputComponent));
    this.component = compRef.instance;
    this.dataType == InputDataTypeEnum.TEXT
      ? (this.component.inputText = this.model)
      : (this.component.inputNumber = this.model);
    this.component.displayMode = this.isDisplayMode;
    this.component.dataType = this.dataType;
    this.component.isPercentage = this.isPercentage;
    this.component.dataChangeEvent.subscribe((res) => {
      this.valueChanged.emit(res);
    });
    this.component.placeholder = this.placeholder;
  };
}
