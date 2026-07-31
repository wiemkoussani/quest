import { Component, OnInit, Output, EventEmitter, Input, Renderer2, ElementRef } from '@angular/core';
import { Certification } from '../../../models/certification';
import { WindowService, Util } from 'window-lib';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-certifications-options',
  templateUrl: './certifications-options.component.html',
  styleUrls: ['./certifications-options.component.css'],
})
export class CertificationsOptionsComponent extends AuditComponent implements OnInit {
  @Input() titleCertification: String;
  display: boolean = true;
  planned = false;
  certification: Certification;
  @Output() dataChangeEvent = new EventEmitter();
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  submitted: boolean;
  // ertificationOut :any =  {} ;

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private windowService: WindowService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
    this.certification = new Certification();
  }

  ngOnInit() {
    if (this.data && this.data.certificationToModify) {
      this.certification = Util.copy(this.data.certificationToModify);
    }
  }
  validSave() {
    return (
      !isNil(this.certification.name) &&
      (this.certification.planned
        ? !isNil(this.certification.futureYear)
        : !isNil(this.certification.year))
    );
  }
  public addCertificaion(certification, invalidForm) {
    this.submitted = true;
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
    this.dataChangeEvent.emit(certification);
    this.cancel();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
