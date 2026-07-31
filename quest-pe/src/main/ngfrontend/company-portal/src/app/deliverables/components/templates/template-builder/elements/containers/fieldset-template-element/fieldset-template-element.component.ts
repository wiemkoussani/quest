import { Component, OnInit, Type, ViewChild, ViewContainerRef, HostBinding } from '@angular/core';
import {
  FieldsetSchema,
  FormElement,
  FormElementEditWindow,
  FormElementSchema,
  FormSchema,
} from '../../../../../../models/form-schema';
import { FieldsetEditWindowComponent } from './fieldset-edit-window/fieldset-edit-window.component';
import { FieldsetElementService } from '../../../../../../services/template/containersElement/fieldset-element.service';
import { FormBuilderService } from '../../../../../../services/form-builder.service';

@Component({
  selector: 'app-fieldset-template-element',
  templateUrl: './fieldset-template-element.component.html',
  styleUrls: ['./fieldset-template-element.component.css'],
  providers: [FieldsetElementService],
})
export class FieldsetTemplateElementComponent implements OnInit, FormElement {
  @HostBinding('class.p-col-6') isHalf: boolean;
  @HostBinding('class.full-width') isFull: boolean;
  @ViewChild('viewContainerRef', { read: ViewContainerRef, static: true }) viewContainerRef: ViewContainerRef;
  editWindowComponentType: Type<FormElementEditWindow> = FieldsetEditWindowComponent;
  schema: FormElementSchema = new FieldsetSchema();
  stringToComponentTypeMap: Map<string, Type<FormElement>>;
  renderMode: boolean = false; // for demo purpose
  templateSchema: FormSchema;
  constructor(public elementService: FieldsetElementService, private formBuilderService: FormBuilderService) {
    this.stringToComponentTypeMap = this.elementService.getMap();
  }
  ngOnInit() {
    this.formBuilderService.setTemplateSchema(this.templateSchema);
  }
}
