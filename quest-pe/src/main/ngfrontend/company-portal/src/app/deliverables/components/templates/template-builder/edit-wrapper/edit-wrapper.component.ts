import {
  Component,
  ComponentRef,
  EventEmitter,
  Input,
  OnDestroy,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { FormElement, FormElementWrapper, FormElementSchema } from '../../../../models/form-schema';
import { PROPERTIES_WINDOWS, SMALL_WIDTH_WINDOW } from 'src/app/utils/config/config';
import { WindowService, WindowConfigService } from 'window-lib';

@Component({
  selector: 'app-edit-wrapper',
  templateUrl: './edit-wrapper.component.html',
  styleUrls: ['./edit-wrapper.component.css'],
  host: { class: 'p-col-4 market-box' },
})
export class EditWrapperComponent implements OnInit, OnDestroy, FormElementWrapper {
  @ViewChild('childViewContainerRef', { read: ViewContainerRef, static: true }) childViewContainerRef: ViewContainerRef;
  @Input() componentRef: ComponentRef<FormElement>;
  @Output() onComponentRefDestruction = new EventEmitter();
  constructor(private windowService: WindowService, private windowConfigService: WindowConfigService) {}
  ngOnInit() {}
  ngOnDestroy(): void {
    this.componentRef.destroy();
  }
  openEditWindow() {
    this.windowService
      .openWindow(
        this.componentRef.instance.editWindowComponentType,
        { schema: this.componentRef.instance.schema },
        this.windowConfigService.createConfig(PROPERTIES_WINDOWS, `Edit ${this.componentRef.instance.schema.type}`),
      )
      .then((window) =>
        window.onDataChange.subscribe((alteredSchema: FormElementSchema) => {
          Object.assign(this.componentRef.instance.schema, alteredSchema);
        }),
      );
  }
  deleteTemplateElement() {
    this.onComponentRefDestruction.emit();
  }
}
