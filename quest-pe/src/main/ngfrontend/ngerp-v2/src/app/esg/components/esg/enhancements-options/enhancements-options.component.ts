import {
  Component,
  OnInit,
  ViewChild,
  ViewContainerRef,
  ComponentFactoryResolver,
  Input,
  Output,
  EventEmitter,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { Enhancement } from '../../../models/enhancement';
import { Util } from 'window-lib';
import { EsgService } from '../../../services/esg.service';
import { isNil } from 'lodash';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-enhancements-options',
  templateUrl: './enhancements-options.component.html',
  styleUrls: ['./enhancements-options.component.css'],
})
export class EnhancementsOptionsComponent extends AuditComponent implements OnInit {
  //@ViewChild('textEditor', { read: ViewContainerRef }) textEditorContainerRef: ViewContainerRef;
  display: boolean = true;
  enhance: Enhancement;

  @Output() dataChangeEvent = new EventEmitter<Enhancement>();
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();

  comment: Text;
  conf: any;
  filterEnhanceType: any[];
  submitted: boolean;

  constructor(
    private renderer: Renderer2,
    private elementRef: ElementRef,
    sharedAuditService: SharedAuditService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private esgService: EsgService,
    private globalMessageService: GlobalMessageService,
  ) {
    super(sharedAuditService);
    this.enhance = new Enhancement();
  }

  ngOnInit() {
    this.esgService.getEnhancementParameter().subscribe((res) => {
      this.conf = res;
      this.setDefaultEnhancementType();
    });

    if (this.data.enhancementToModify) {
      this.enhance = Util.copy(this.data.enhancementToModify);
    }
  }

  setDefaultEnhancementType() {
    if (isNil(this.data)) {
      this.conf.enhancementTypes.forEach((enhancementType: any) => {
        if (enhancementType.defaultValue) {
          this.enhance.type = enhancementType;
        }
      });
    }
  }

  validSave() {
    return !isNil(this.enhance.type) && !isNil(this.enhance.year);
  }
  public addEnhancement(invalidForm: boolean) {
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
    this.dataChangeEvent.emit(this.enhance);
    this.cancel();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
