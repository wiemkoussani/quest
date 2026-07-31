import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { SearchService } from 'src/app/utils/services/search.service';
import { isNil } from 'lodash';
import { AlertDelegation } from '../../models/alert-delegation';
import { AlertsService } from '../../services/alerts.service';

@Component({
  selector: 'app-alert-delegation',
  templateUrl: './alert-delegation.component.html',
  styleUrls: ['./alert-delegation.component.css'],
})
export class AlertDelegationComponent implements OnInit {
  @Input() data: any;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();

  alertDelegation: AlertDelegation = new AlertDelegation();
  submitted: boolean = false;

  constructor(public searchService: SearchService, public alertService: AlertsService) {}

  ngOnInit() {
    this.alertDelegation.id = this.data.id;
  }

  convertToName(entity) {
    entity.name = `${entity.firstName} ${entity.lastName}`;
    return entity;
  }

  save() {
    this.submitted = true;
    if (isNil(this.alertDelegation.delegate)) {
      return;
    }
    this.alertService.delegateAlert(this.alertDelegation).subscribe((res) => {
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  cancel() {
    this.closeEvent.emit();
  }
}
