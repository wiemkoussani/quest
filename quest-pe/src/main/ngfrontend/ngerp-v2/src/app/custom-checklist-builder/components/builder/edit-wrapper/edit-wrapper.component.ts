import {
  Component,
  ComponentRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { OverlayPanel } from 'primeng/overlaypanel';
import { ParametersService } from 'src/app/parameters/services/parameters.service';

@Component({
  selector: 'app-edit-wrapper',
  templateUrl: './edit-wrapper.component.html',
  styleUrls: ['./edit-wrapper.component.css'],
})
export class EditWrapperComponent implements OnInit {
  @ViewChild('childViewContainerRef', { read: ViewContainerRef, static: true }) childViewContainerRef;
  @Input() componentRef: ComponentRef<any>;
  @Output() close = new EventEmitter();
  @Output() onMoveUp = new EventEmitter();
  @Output() onMoveDown = new EventEmitter();
  isEditBarDisplayed = false;
  isEditContext = false;
  responseIconList = {
    null: 'fa fa-question response-item',
    YES: 'fa fa-check response-item',
    NO: 'fa fa-times response-item',
    ONGOING: 'fa fa-refresh response-item',
    N_A: 'fa fa-ban response-item',
  };
  overviewFields: any[] = [];
  overviewFieldsSuggestions: any[] = [];

  constructor(private parametersService: ParametersService) {}
  ngOnInit() {
    this.overviewFields = this.parametersService.overviewFields;

    this.childViewContainerRef.insert(this.componentRef.hostView);
  }

  deleteComponent() {
    this.componentRef.destroy();
    this.close.emit();
  }
  showEditContext() {
    this.isEditContext = true;
  }
  moveUp() {
    this.onMoveUp.emit();
  }
  moveDown() {
    this.onMoveDown.emit();
  }
  showResponse(event, overlaypanel: OverlayPanel, itemLabel: string) {
    overlaypanel.toggle(event);
  }
  responseResult(response: string, overlaypanel?: OverlayPanel) {
    overlaypanel.hide();
    this.componentRef.instance.schema.properties.defaultValue.response = response;
    this.componentRef.instance.value.response = response;
  }

  searchOverviewFields(event) {
    if (event.query != '')
      this.overviewFieldsSuggestions = this.overviewFields.filter(
        (a) => a.label.toLowerCase().indexOf(event.query.toLowerCase()) >= 0,
      );
    else this.overviewFieldsSuggestions = [...this.overviewFields];
  }

  onChangeMandatory() {
    console.log(this.componentRef.instance.schema);
    this.componentRef.instance.schema.mandatory = !this.componentRef.instance.schema.mandatory;
  }
}
