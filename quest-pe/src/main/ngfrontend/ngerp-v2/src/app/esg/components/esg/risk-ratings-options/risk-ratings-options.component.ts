import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
} from '@angular/core';
import { Util } from 'window-lib';
import { EsgService } from '../../../services/esg.service';
import { RiskRating } from '../../../models/risk-rating';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-risk-ratings-options',
  templateUrl: './risk-ratings-options.component.html',
  styleUrls: ['./risk-ratings-options.component.css'],
})
export class RiskRatingsOptionsComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  riskRating: RiskRating;
  display: boolean = true;
  conf: any;
  filterLevelAtEntrys: any[];
  filterCurrentExitLevels: any[];
  submitted: boolean;

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private esgService: EsgService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
    this.riskRating = new RiskRating();
  }

  ngOnInit() {
    this.esgService.getRiskRatingParameter().subscribe((res) => {
      this.conf = res;
      // this.levelAtEntrys  = [...res] ;
      // this.currentExitLevels  = [...res] ;
    });

    if (this.data.riskRatingToModify) {
      this.riskRating = Util.copy(this.data.riskRatingToModify);
    }
  }

  validSave() {
    return (
      !isNil(this.riskRating.name) &&
      !isNil(this.riskRating.currExitLevel) &&
      !isNil(this.riskRating.entryLevel)
    );
  }

  addRiskRating(riskRating, invalidForm) {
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
    this.closeEvent.emit(this.riskRating);
  }
}
