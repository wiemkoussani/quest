import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { ApiConfigurationStepsService } from 'src/app/api-configuration-steps/services/api-configuration-steps.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { ExternalCalendanrsService } from '../../services/external-calendanrs.service';
import { ConfirmationDialogService } from 'window-lib';
import { EventAPIProvider, NotificationStatusEnum } from 'models-lib';

@Component({
  selector: 'app-edit-external-account',
  templateUrl: './edit-external-account.component.html',
  styleUrl: './edit-external-account.component.css',
})
export class EditExternalAccountComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  calendarAPIProvider: EventAPIProvider = EventAPIProvider.MICROSOFT;
  calendarConfiguration: any = null;
  onlineMeetingTools: any[] = [
    {
      label: 'Google meet',
      value: EventAPIProvider.GOOGLE,
      img: 'assets/img/third_party_logos/google_logo.png',
    },
    {
      label: 'Teams',
      value: EventAPIProvider.MICROSOFT,
      img: 'assets/img/third_party_logos/teams_logo.png',
    },
  ];
  imgPath: string;
  selectedAccount: any;
  constructor(
    private apiConfigService: ApiConfigurationStepsService,
    private externalCaldendarsService: ExternalCalendanrsService,
    private globalMessageService: GlobalMessageService,
    private confirmationDialogService: ConfirmationDialogService,
  ) {}

  ngOnInit(): void {
    this.calendarAPIProvider = this.data.provider;
    this.initializeImgPath();
    this.selectedAccount = this.data.externalAccount;
  }

  initializeImgPath() {
    const matchingProvider = this.onlineMeetingTools.find((tool) => tool.value === this.calendarAPIProvider);
    this.imgPath = matchingProvider ? matchingProvider.img : null;
  }

  save() {
    this.externalCaldendarsService.updateExternalAccount(this.selectedAccount).subscribe((res) => {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Saved succesfully!',
        'Success',
      );
      this.dataChangeEvent.emit();
      this.closeEvent.emit();
    });
  }
}
