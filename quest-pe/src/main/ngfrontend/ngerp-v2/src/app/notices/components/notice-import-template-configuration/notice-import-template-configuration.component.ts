import { Component, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { NoticeTemplateImportConfiguration } from '../../models/notice-template-import-configuration';
import { NoticeImportConfiguration } from '../../models/notice-import-Configuration';
import { NoticeImportBloc } from '../../models/notice-import-bloc';
import { SelectItem, MessageService } from 'primeng/api';
import { NOTICE_TYPES } from '../../notices-config';
import { isNil } from 'lodash';
import { SearchService } from 'src/app/utils/services/search.service';
import { NotificationStatusEnum } from 'models-lib';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';

@Component({
  selector: 'app-notice-import-template-configuration',
  templateUrl: './notice-import-template-configuration.component.html',
  styleUrls: ['./notice-import-template-configuration.component.css'],
})
export class NoticeImportTemplateConfigurationComponent extends Window implements OnInit {
  importConfig: NoticeTemplateImportConfiguration = new NoticeTemplateImportConfiguration();
  noticeConfiguration: NoticeImportConfiguration;
  noticeTypes: SelectItem[] = NOTICE_TYPES;
  fund: any;
  noticesValue: number = 1;
  constructor(private globalMessageService: GlobalMessageService, public searchService: SearchService) {
    super();
  }

  ngOnInit() {
    this.onNbOfNoticesChange(this.noticesValue);
  }

  onDelete(event) {
    if (event.which == 8) {
      event.preventDefault();
    }
  }

  onNbOfNoticesChange(event) {
    this.importConfig.nbOfNotices = event;
    this.importConfig.noticeConfigurations = [];
    for (let i = 0; i < this.importConfig.nbOfNotices; i++) {
      var config: NoticeImportConfiguration = new NoticeImportConfiguration();
      config.name = `Notice N°${i + 1}`;
      config.blocs.push(new NoticeImportBloc());
      this.importConfig.noticeConfigurations.push(config);
    }
  }


  isNotValidSave(): boolean {
    let notValid: boolean = false;
    let isFundNotFound: boolean = this.importConfig.fundId === null || this.importConfig.fundId === undefined;
    let noNotices: boolean =
      this.importConfig.nbOfNotices === null ||
      this.importConfig.nbOfNotices === undefined ||
      this.importConfig.nbOfNotices === 0;
    let isTypeErrorMsg: boolean = false;
    let isNbSubTypesErrorMsg: boolean = false;
    let isBlocErrorMsg: boolean = false;
    this.importConfig.noticeConfigurations.map((config) => {
      let hasEmptyBlocs: boolean = config.blocs.length == 0;
      let hasEmptyTypes: boolean = config.blocs.some((bloc) => isNil(bloc['type']));
      let hasEmptySubTypesNumber: boolean = config.blocs.some((bloc) => isNil(bloc.nbOfSubTypes));
      // isBlocErrorMsg = isBlocErrorMsg || hasEmptyBlocs;
      // isTypeErrorMsg = isTypeErrorMsg || hasEmptyTypes;
      // isNbSubTypesErrorMsg = isNbSubTypesErrorMsg || hasEmptySubTypesNumber;
      // notValid = notValid || hasEmptyTypes || hasEmptySubTypesNumber || hasEmptyBlocs;
    });
    if (isBlocErrorMsg) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please consider adding drawdown/disribution to Notice',
        'Empty Notice',
      );
    } else if (isTypeErrorMsg) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        "Please consider adding type to notice's bloc",
        'Bloc Type',
      );
    } else if (isNbSubTypesErrorMsg) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please consider adding subType number to drawdown/distribution',
        'Number of SubTypes',
      );
    } else if (isFundNotFound) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please add Fund name',
        'Fund',
      );
    } else if (noNotices) {
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Error,
        'Please consider adding notices number',
        'Number of Notices',
      );
    }
    return notValid || isFundNotFound || noNotices;
  }

  save() {
    if (this.isNotValidSave()) {
      return;
    }
    this.importConfig.noticeConfigurations.map((config) => {
      config.blocs.forEach((bloc) => {
        bloc['type'] = bloc['type']?.value;
      });
    });
    this.dataChangeEvent.emit(this.importConfig);
    this.closeEvent.emit();
  }

  cancel() {
    this.closeEvent.emit();
  }

  setFundId(fundEvent) {
    this.importConfig.fundId = fundEvent.value.id;
  }

  isFundSelected() {
    return !isNil(this.importConfig.fundId);
  }
}
