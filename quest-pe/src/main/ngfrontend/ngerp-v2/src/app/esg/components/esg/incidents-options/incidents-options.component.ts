import {
  Component,
  OnInit,
  Input,
  Output,
  EventEmitter,
  ViewContainerRef,
  ViewChild,
  ComponentFactoryResolver,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { Util } from 'window-lib';
import { IncidentParameters } from '../../../models/incident-parameters';
import { Parameter } from '../../../models/parameter';
import { EsgService } from '../../../services/esg.service';
import { Incident } from '../../../models/incident';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-incidents-options',
  templateUrl: './incidents-options.component.html',
  styleUrls: ['./incidents-options.component.css'],
})
export class IncidentsOptionsComponent extends AuditComponent implements OnInit {
  incident: Incident;
  display: boolean = true;

  @Output() dataChangeEvent = new EventEmitter();
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  incidentParameters: IncidentParameters = new IncidentParameters();
  incidentDate: Date;
  time: Date;
  severity: Parameter;
  type: Parameter;
  submitted: boolean;
  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private esgService: EsgService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
    this.esgService.getIncidentParameters().subscribe((res) => {
      this.incidentParameters.incidentsSeverities = res.incidentsSeverities;
      this.incidentParameters.typesOfIncidents = res.typesOfIncidents;
      this.setDefaultValues();
      console.log(this.incidentParameters);
    });
    this.incident = new Incident();
  }

  ngOnInit() {
    if (this.data.incidentToModify) {
      this.incident = Util.copy(this.data.incidentToModify);
      this.incidentDate = new Date(this.data.incidentToModify.date);
      this.incident.time = this.data.incidentToModify.time ? new Date(this.data.incidentToModify.time) : new Date();
      this.incident.workRelated = this.data.incidentToModify.workRelated;
    } else {
      this.time = new Date();
      this.time.setHours(0, 0, 0, 0);
    }
  }
  setTime() {
    this.incident.time = this.data.incident.time ? new Date(this.data.incident.time) : new Date();
  }

  setDefaultValues() {
    if (isNil(this.data)) {
      this.incidentParameters.incidentsSeverities.forEach((incidentsSeveritie: any) => {
        if (incidentsSeveritie.defaultValue) {
          this.incident.severity = incidentsSeveritie;
        }
      });
      this.incidentParameters.typesOfIncidents.forEach((type: any) => {
        if (type.defaultValue) {
          this.incident.type = type;
        }
      });
    }
  }

  validSave() {
    return (
      !isNil(this.incident.date) &&
      !isNil(this.incident.time) &&
      !isNil(this.incident.severity) &&
      !isNil(this.incident.personEnvolved) &&
      this.incident.personEnvolved != '' &&
      !isNil(this.incident.type)
    );
  }
  addIncident(invalidForm: boolean) {
    this.submitted = true;
    // this.incident.date = !isNil(this.incidentDate)?this.incidentDate.valueOf():null;
    // this.incident.time = !isNil(this.time)?this.time.valueOf():null;
    if (!this.validSave()) {
      return;
    }
    if (invalidForm) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Some fields may contain code injection',
        'Code Injection',
      );
      return;
    }
    this.dataChangeEvent.emit(this.incident);
    this.closeEvent.emit(this.incident);
  }
}
