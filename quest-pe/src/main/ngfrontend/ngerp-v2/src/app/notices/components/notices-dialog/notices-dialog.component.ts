import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { Notice } from '../../models/notice';
import { NoticesService } from '../../services/notices.service';
import { NoticeParameters } from '../../models/notice-parameters';
import { isNil } from 'lodash';
import { noop } from 'rxjs';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ViewState } from '../../models/view-state';
import { NoticeValidation } from '../../models/notice-validation';
import { WindowConfigService, WindowService } from 'window-lib';
import { NoticeDetailsComponent } from '../notice-details/notice-details.component';
import { ContactService } from 'src/app/crm-contact/services/contact.service';
import { Drawdown } from '../../models/drawdown';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-notices-dialog',
  templateUrl: './notices-dialog.component.html',
  styleUrls: ['./notices-dialog.component.css'],
})
export class NoticesDialogComponent extends AuditComponent implements OnInit {
  @ViewChild('NoticeDetailsTable', { read: ViewContainerRef, static: true })
  noticeDetailsContainerRef: ViewContainerRef;
  @ViewChild('email', { read: ViewContainerRef, static: true }) emailContainerRef: ViewContainerRef;
  notice: Notice = new Notice();
  parameters: NoticeParameters = new NoticeParameters();
  state: ViewState = new ViewState();
  submitted: boolean;
  noticeDetailsComponent: NoticeDetailsComponent;
  visibleFieldset = true;

  constructor(
    private noticesService: NoticesService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private globalMessageService: GlobalMessageService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private contactService: ContactService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);
  }

  ngOnInit() {
    !isNil(this.data.fund) ? (this.notice.fund = { ...this.data.fund }) : noop();
    isNil(this.data.fund) && this.data.readOnly ? (this.data.fund = { ...this.data.notice.fund }) : noop();
    !isNil(this.data.notice) ? (this.notice = { ...this.data.notice }) : noop();
    !isNil(this.data.notice) ? this.noticesService.noticeDueDate.next(this.notice.dueDate) : noop();
    this.getParameters();
    this.injectNoticeDetailsTable();
  }
  injectNoticeDetailsTable() {
    const noticeDetailsFactory = this.componentFactoryResolver.resolveComponentFactory(NoticeDetailsComponent);
    const noticeDetailsComponentRef = this.noticeDetailsContainerRef.createComponent(noticeDetailsFactory);
    this.noticeDetailsComponent = noticeDetailsComponentRef.instance;
    this.data.fund != null ? (this.noticeDetailsComponent.fund = this.data.fund) : noop();
    if (this.data.notice != null) {
      this.noticeDetailsComponent.data = { readOnly: this.data.readOnly };
      this.noticeDetailsComponent.noticeId = this.data.notice.id;
      this.noticeDetailsComponent.drawdowns = this.data.notice.drawdownList;
      this.noticeDetailsComponent.noticeIssueDate = this.data.notice.issueDate;
      this.noticeDetailsComponent.noticeDueDate = this.notice.dueDate;
    }
  }
  getParameters() {
    this.noticesService.getParameters().subscribe((res) => {
      this.parameters = { ...res };
    });
  }

  isValidSave() {
    return (
      !isNil(this.notice.subject) &&
      !isNil(this.notice.fund) &&
      !isNil(this.notice.issueDate) &&
      !isNil(this.notice.dueDate) &&
      this.state.validCombination
    );
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.state.submitted = true;
    if (!this.isValidSave()) {
      return;
    }
    this.notice.drawdownList = this.convertDrawdown();

    this.notice.contributors = [];
    this.noticeDetailsComponent.investors.map((inv) => this.notice.contributors.push(inv.investor));
    this.noticesService.saveNotice(this.notice).subscribe(() => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Notice saved successfully',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }

  validationCheck() {
    if (!isNil(this.notice.dueDate) && !isNil(this.notice.fund)) {
      var validationDto: NoticeValidation = new NoticeValidation();
      !isNil(this.notice.id) ? (validationDto.noticeId = this.notice.id) : noop();
      validationDto.dueDate = this.notice.dueDate;
      validationDto.fundId = this.notice.fund.id;
      this.noticesService.checkValidation(validationDto).subscribe((res) => {
        this.state.validCombination = !res['exist'];
      });
    }
  }

  convertDrawdown() {
    var drawdowns: Drawdown[] = [];
    drawdowns = [...this.noticeDetailsComponent.columns];
    drawdowns.map((drawdown) => {
      drawdown.stats = [];
      drawdown.statsByInvestor.forEach((m, n) => {
        m.drawdown = null;
        drawdown.stats.push(m);
      });
      drawdown.drawdownSubTypeList.map((drawdownSubType) => {
        drawdownSubType.records = [];
        drawdownSubType.recordByInvestor.forEach((v, k) => {
          drawdownSubType.records.push(v);
        });
      });
    });
    return drawdowns;
  }

  setDueDate(event) {
    this.noticesService.noticeDueDate.next(event);
  }
}
