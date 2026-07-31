import { Component, EventEmitter, Inject, Input, OnInit, Output } from '@angular/core';
import { CustomSection, EntityEnum, NotificationStatusEnum, NotificationTypeEnum } from 'models-lib';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';
import { AddCustomIconDialogComponent } from '../add-custom-icon-dialog/add-custom-icon-dialog.component';
import { WindowService } from 'window-lib';
import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';

@Component({
  selector: 'lib-add-custom-section-dialog',
  templateUrl: './add-custom-section-dialog.component.html',
  styleUrls: ['./add-custom-section-dialog.component.css'],
})
export class AddCustomSectionDialogComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Input() data: any;
  errorMsg: string = '';
  customSection: CustomSection;
  orderErrorMsg: string;

  constructor(
    private windowService: WindowService,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    @Inject('FeatureToggleService') protected featureToggleService: FeatureToggleServiceInterface,
  ) {}

  ngOnInit(): void {
    if (this.data.customSection == null) {
      this.customSection = <CustomSection>{
        id: null,
        sectionName: '',
        visibilityKey: null,
        isEnabled: true,
        isDynamicSection: true,
        hasMultipleTabView: true,
        sectionOrder: this.data.customSectionsList.length,
      };
      this.data.customSections.push(this.customSection);
    } else {
      this.customSection = this.data.customSections.find(
        (section: CustomSection) => section.id == this.data.customSection.id,
      );
    }

    this.customSection.sectionsOrder = [];
  }

  cancel() {
    this.dataChangeEvent.emit(null);
    this.closeEvent.emit();
  }
  save() {
    if (this.customSection.sectionName.trim() === '') {
      this.customSection.sectionName = '';
      this.errorMsg = '* Section name is empty!';
      return;
    }
    if (this.nameExist()) {
      this.errorMsg = '* Section name already exists!';
      return;
    }

    this.data.customSections = this.data.customSections.map((section, index) => {
      section.sectionOrder = index;
      if (section.id != null) this.customSection.sectionsOrder.push({ id: section.id, order: index });

      return section;
    });
    this.customSection.sectionName = this.customSection.sectionName.trim().replace(/  +/g, ' ');
    this.formBuilderService
      .saveCustomSection(this.customSection, this.data.customFormModule.id)
      .subscribe((res: CustomSection) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          this.customSection.id == null ? NotificationTypeEnum.Save : NotificationTypeEnum.Edit,
          EntityEnum.CUSTOM_SECTION,
        );
        this.dataChangeEvent.emit({ ...res, updatedSectionsOrder: this.customSection.sectionsOrder.length > 0 });
        this.closeEvent.emit();
      });
  }

  nameExist() {
    for (let customSection of this.data.customSectionsList) {
      if (customSection.sectionName === this.customSection.sectionName && customSection.id !== this.customSection.id) {
        return true;
      }
    }
    return false;
  }

  selectIcon(icon: string) {
    let data = {
      selectedIcon: icon,
    };
    this.windowService
      .openWindow(AddCustomIconDialogComponent, data, {
        width: 500,
        title: 'Select Icon',
        centered: true,
      })
      .then((addedWindow) => {
        addedWindow.onDataChange.subscribe((selectedIcon: string) => {
          this.customSection.icon = selectedIcon;
        });
      });
  }

  drop(event: CdkDragDrop<any[]>) {
    const previousIndex = this.getRealIndex(event.previousIndex);
    const currentIndex = this.getRealIndex(event.currentIndex);

    if (previousIndex !== -1 && currentIndex !== -1) {
      moveItemInArray(this.data.customSections, previousIndex, currentIndex);
    }
  }

  getRealIndex(visibleIndex: number): number {
    let visibleCounter = 0;
    for (let i = 0; i < this.data.customSections.length; i++) {
      const section = this.data.customSections[i];
      const isVisible =
        section.sectionName &&
        section.sectionName.length > 0 &&
        ((this.featureToggleService.isVisible(section.sectionName) &&
          !section.isDynamicSection &&
          !this.isExcludedKey(section.sectionName)) ||
          section.isDynamicSection);

      if (isVisible) {
        if (visibleCounter === visibleIndex) {
          return i;
        }
        visibleCounter++;
      }
    }
    return -1;
  }

  isExcludedKey(sectionName: string) {
    let excludedKeys = ['INVESTORS.PROFILE_ITEMS.MAIN', 'INVESTORS.PROFILE_ITEMS.KYC'];
    return excludedKeys.includes(sectionName);
  }
}
