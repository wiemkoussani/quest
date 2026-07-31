import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { CustomSection, CustomTabView, EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';

@Component({
  selector: 'lib-add-custom-tab-view-dialog',
  templateUrl: './add-custom-tab-view-dialog.component.html',
  styleUrls: ['./add-custom-tab-view-dialog.component.css'],
})
export class AddCustomTabViewDialogComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<CustomTabView> = new EventEmitter();
  @Input() data: any;
  customTabView: CustomTabView;
  errorMsg: string = '';

  constructor(
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
  ) {}

  ngOnInit(): void {
    if (this.data.customTabView == null) {
      this.customTabView = <CustomTabView>{
        id: null,
        tabViewName: '',
        visibilityKey: null,
        isEnabled: true,
        tabViewOrder: this.data.customTabViewList.length,
        invisible: false,
        isDynamicTabView: true,
      };
    } else {
      this.customTabView = this.data.customTabView;
    }
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }

  save() {
    if (this.customTabView.tabViewName.trim() === '') {
      this.customTabView.tabViewName = '';
      this.errorMsg = '* Tab View name is empty!';
      return;
    }
    if (this.nameExist()) {
      this.errorMsg = '* Tab View name already exists!';
      return;
    }
    this.customTabView.tabViewName = this.customTabView.tabViewName.trim().replace(/  +/g, ' ');
    this.getAddEditMethod().subscribe((res: CustomTabView) => {
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        this.customTabView.id == null ? NotificationTypeEnum.Save : NotificationTypeEnum.Edit,
        EntityEnum.CUSTOM_TABVIEW,
      );
      this.dataChangeEvent.emit(res);
      this.closeEvent.emit();
    });
  }

  getAddEditMethod() {
    if (this.customTabView.id == null)
      return this.formBuilderService.saveCustomTabView(this.customTabView, this.data.customSection.id);
    return this.formBuilderService.updateCustomTabView(this.customTabView);
  }
  nameExist() {
    for (let customTabView of this.data.customTabViewList) {
      if (customTabView.tabViewName === this.customTabView.tabViewName && customTabView.id !== this.customTabView.id) {
        return true;
      }
    }
    return false;
  }
}
