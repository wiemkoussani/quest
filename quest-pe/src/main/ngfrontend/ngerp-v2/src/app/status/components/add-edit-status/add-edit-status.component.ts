import { Component, ElementRef, EventEmitter, Input, OnInit, Output, Renderer2 } from '@angular/core';
import { Enhancement } from '../../../esg/models/enhancement';
import { Status } from 'models-lib';
import { isNil } from 'lodash';
import { audit } from 'rxjs/operators';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-add-edit-status',
  templateUrl: './add-edit-status.component.html',
  styleUrls: ['./add-edit-status.component.css'],
})
export class AddEditStatusComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter<Status>();
  @Output() closeEvent = new EventEmitter();

  @Input() data;
  status: Status = new Status();
  statuses: Status[] = [];
  edit: Boolean = false;
  title: string;
  label: string = '';
  statusColor: any;
  readonly defaultColor: string = '#e5ecf1';
  initStatuses: Status[] = [];
  statusExist: boolean = false;

  concreteStatusList: any[] = [
    { label: 'Pipeline', value: 'PIPELINE' },
    { label: 'In Portfolio', value: 'IN_PORTFOLIO' },
    { label: 'Exited', value: 'EXITED' },
    { label: 'Dead', value: 'DEAD' },
  ];
  constructor(sharedService: SharedAuditService, private renderer: Renderer2, private elementRef: ElementRef) {
    super(sharedService);
  }

  ngOnInit(): void {
    if (!isNil(this.data) && !isNil(this.data.status)) {
      this.status = this.data.status;
      this.edit = true;
      this.label = this.status.label;
      this.statusColor = this.status.color;
    }
    this.statuses = this.data.statuses;
    this.statusColor = isNil(this.data) ? this.defaultColor : this.status.color;
  }

  setDefaultStatusColor() {
    this.statusColor = this.defaultColor;
  }

  valuechange(event) {
    this.statusExist = this.duplicateStatus();
  }

  duplicateStatus() {
    return (
      this.statuses.find((e) => e.label.toLowerCase() == this.label.toLowerCase()) != undefined &&
      this.label.toLowerCase() != this.status.label.toLowerCase()
    );
  }
  saveStatus(invalid: boolean) {
    if (!invalid) {
      if (!this.duplicateStatus()) {
        if (!this.edit) {
          this.status.label = this.label;
          this.status.color = this.statusColor != this.defaultColor ? this.statusColor : null;
          this.status.rank = this.statuses.length + 1;
        } else {
          this.status.label = this.label;
          this.status.color = this.statusColor != this.defaultColor ? this.statusColor : null;
        }
        this.dataChangeEvent.emit(this.status);
        this.closeEvent.emit();
      } else {
        this.statusExist = true;
      }
    }
  }

  cancel() {
    this.closeEvent.emit();
  }
}
