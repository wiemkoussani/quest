import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  EventEmitter,
  Inject,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import {
  CustomField,
  CustomFieldTypeEnum,
  CustomForm,
  CustomModuleForm,
  CustomSection,
  CustomTabView,
  EntityEnum,
  NotificationStatusEnum,
  NotificationTypeEnum,
  SubModuleScopeEnum,
} from 'models-lib';
import { ConfirmationDialogService, WindowService } from 'window-lib';
import { MenuItem } from 'primeng/api';
import { UntypedFormGroup } from '@angular/forms';
import { FormBuilderServiceInterface } from '../../../interfaces/form-builder-service.interface';
import { CustomTabViewComponent } from '../custom-tab-view/custom-tab-view.component';
import { AddCustomTabViewDialogComponent } from '../add-custom-tab-view-dialog/add-custom-tab-view-dialog.component';
import { AddCustomSectionDialogComponent } from '../add-custom-section-dialog/add-custom-section-dialog.component';
import { globalMessageServiceInterface } from '../../../interfaces/global-message-service.interface';
import { isNil } from 'lodash';
import { TranslatePipe } from '../../../pipes/translate.pipe';
import { FeatureToggleServiceInterface } from '../../../interfaces/feature-toggle-service.interface';

@Component({
  selector: 'app-custom-form-new',
  templateUrl: './form-builder-new.component.html',
  styleUrls: ['./form-builder-new.component.css', './dark-form-builder-new.css'],
  providers: [TranslatePipe],
})
export class FormBuilderNewComponent implements OnInit {
  @Output() closeEvent: EventEmitter<any> = new EventEmitter<any>();
  @ViewChild('container', { read: ViewContainerRef, static: true }) container: ViewContainerRef;

  customTabViewComponent: CustomTabViewComponent;
  formGroup: UntypedFormGroup;
  customForm: CustomForm = new CustomForm();
  formLoaded: boolean = false;
  submitted: boolean = false;
  LIST_FIELDSET_HTML_IDS: string[] = [];
  fieldTypes: CustomFieldTypeEnum[];

  pickedField: CustomField;

  customFormModules: { value: CustomModuleForm; label: string }[] = [];
  customSections: CustomSection[] = [];
  customTabviews: CustomTabView[] = [];
  pickedCustomFormModule: { value: CustomModuleForm; label: string };

  fileAndSearchDisabled: boolean = false;
  items: MenuItem[] = [];
  selectedElement: number = 0;
  pickedCustomTabView: CustomTabView;
  pickedCustomSection: CustomSection;
  selectedSection: number = 0;

  constructor(
    private windowService: WindowService,
    @Inject('FormBuilderService') private formBuilderService: FormBuilderServiceInterface,
    private confirmationDialogService: ConfirmationDialogService,
    private renderer: Renderer2,
    private componentFactoryResolver: ComponentFactoryResolver,
    @Inject('GlobalMessageService') private globalMessageService: globalMessageServiceInterface,
    private translatePipe: TranslatePipe,
    @Inject('FeatureToggleService') protected featureToggleService: FeatureToggleServiceInterface,
  ) {}

  async ngOnInit(): Promise<void> {
    await this.fetchModulesList();
    if (this.customFormModules.length > 0) {
      await this.updateCustomSectionsListAndTabViews();
      this.fieldTypes = Object.values(CustomFieldTypeEnum);
    }
  }

  cancel() {
    this.closeEvent.emit();
  }

  resetChanges(customTabView: CustomTabView) {
    this.confirmationDialogService
      .displayConfirmModal(`Are you sure about <strong>Resetting changes?</strong>`, null)
      .subscribe(() => {
        if (this.customTabViewComponent != null) {
          this.LIST_FIELDSET_HTML_IDS.splice(0, this.LIST_FIELDSET_HTML_IDS.length);
          this.customTabViewComponent.getFormByCustomTabView(customTabView);
        }
      });
  }

  async fetchModulesList() {
    const customFormModuleList = await this.formBuilderService.getCustomFormModuleList().toPromise();

    this.customFormModules = customFormModuleList
      .filter((module) => this.featureToggleService.isVisible(module.visibilityKey))
      .map((module) => {
        return {
          value: module,
          label: this.translatePipe.transform(module.visibilityKey),
        };
      });
    if (this.customFormModules.length > 0) {
      this.pickedCustomFormModule = {
        value: customFormModuleList[0],
        label: this.translatePipe.transform(customFormModuleList[0].visibilityKey),
      };
    }
  }

  async updateCustomSectionsListAndTabViews() {
    this.container.clear();
    this.customTabviews = [];
    this.customSections = await this.formBuilderService
      .getCustomSectionsListByModuleId(this.pickedCustomFormModule.value.id)
      .toPromise();
    await this.executeCommand(this.customSections[0]);
  }

  async executeCommand(section: CustomSection) {
    this.customTabviews = [];
    this.container.clear();
    this.pickedCustomTabView = null;
    this.LIST_FIELDSET_HTML_IDS.splice(0, this.LIST_FIELDSET_HTML_IDS.length);
    if (section != null) {
      this.pickedCustomSection = section;
      this.customTabviews = await this.formBuilderService.getCustomTabviewsListBySectionId(section.id).toPromise();
      if (this.customTabviews != null && this.customTabviews.length > 0) this.changeTabView(this.customTabviews[0]);
    }
  }

  changeTabView(customTabView: CustomTabView) {
    this.container.clear();
    this.LIST_FIELDSET_HTML_IDS.splice(0, this.LIST_FIELDSET_HTML_IDS.length);
    this.pickedCustomTabView = customTabView;
    this.renderer.setStyle(this.container.element.nativeElement, 'width', '100%');
    const contactTabViewFactory = this.componentFactoryResolver.resolveComponentFactory(CustomTabViewComponent);
    const contactTabViewComponent: ComponentRef<CustomTabViewComponent> = contactTabViewFactory.create(
      this.container.parentInjector,
    );
    contactTabViewComponent.instance.customTabView = customTabView;
    contactTabViewComponent.instance.pickedCustomFormModule = this.pickedCustomFormModule;
    contactTabViewComponent.instance.LIST_FIELDSET_HTML_IDS = this.LIST_FIELDSET_HTML_IDS;
    contactTabViewComponent.instance.deleteCustomTabViewEvent.subscribe(() =>
      this.deleteDynamicTabView(this.pickedCustomTabView),
    );
    contactTabViewComponent.instance.editCustomTabViewEvent.subscribe(() =>
      this.editDynamicTabView(this.pickedCustomTabView),
    );
    this.customTabViewComponent = contactTabViewComponent.instance;
    this.container.insert(contactTabViewComponent.hostView);
  }

  saveCustomForm() {
    if (this.customTabViewComponent != null) this.customTabViewComponent.saveCustomForm();
  }

  addCustomTabView() {
    let data = {
      customTabViewList: this.customTabviews,
      customSection: this.pickedCustomSection,
    };
    this.windowService
      .openWindow(AddCustomTabViewDialogComponent, data, {
        width: 500,
        title: 'Add Tab View',
        centered: true,
      })
      .then((addedCustomTabViewWindow) => {
        addedCustomTabViewWindow.onDataChange.subscribe((newCustomTabView: CustomTabView) => {
          if (newCustomTabView != null) {
            this.customTabviews.push(newCustomTabView);
            if (this.customTabviews.length == 1) this.changeTabView(this.customTabviews[0]);
          }
        });
      });
  }

  editDynamicTabView(customTabView: CustomTabView) {
    let data = {
      customTabViewList: this.customTabviews,
      customSection: this.pickedCustomSection,
      customTabView,
    };
    this.windowService
      .openWindow(AddCustomTabViewDialogComponent, data, {
        width: 500,
        title: 'Edit Tab View',
        centered: true,
      })
      .then((addedCustomTabViewWindow) => {
        addedCustomTabViewWindow.onDataChange.subscribe((updatedCustomTabView: CustomTabView) => {
          if (updatedCustomTabView != null) {
            const index = this.customTabviews.findIndex((tabView) => tabView.id === updatedCustomTabView.id);
            if (index !== -1) {
              this.customTabviews[index] = updatedCustomTabView;
              this.selectedElement = index;
              if (this.pickedCustomTabView.id === updatedCustomTabView.id)
                this.pickedCustomTabView = updatedCustomTabView;
            }
          }
        });
      });
  }

  addCustomSection() {
    let data = {
      customSectionsList: this.customSections,
      customFormModule: this.pickedCustomFormModule.value,
      customSections: this.customSections,
    };
    this.windowService
      .openWindow(AddCustomSectionDialogComponent, data, {
        width: 500,
        title: 'Add Section',
        centered: true,
      })
      .then((addedCustomSectionWindow) => {
        addedCustomSectionWindow.onDataChange.subscribe(async (newCustomSection) => {
          if (newCustomSection != null) {
            if (newCustomSection.updatedSectionsOrder) {
              await this.updateCustomSectionsListAndTabViews();
            } else {
              this.customSections.push(newCustomSection);
            }
          }
        });
      });
  }

  deleteDynamicTabView(customTabView: CustomTabView) {
    let confirmationMsg = 'Are you sure about deleting this Tab?' + '<br>' + 'All data related to it will be deleted!';
    this.confirmationDialogService.displayConfirmModal(confirmationMsg, null).subscribe(() => {
      this.formBuilderService.deleteCustomTabView(customTabView.id).subscribe((res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.CUSTOM_TABVIEW,
        );
        this.deleteCustomTabViewFromList(customTabView);
      });
    });
  }

  deleteCustomTabViewFromList(customTabView: CustomTabView) {
    for (let i = 0; i < this.customTabviews.length; i++) {
      if (this.customTabviews[i] === customTabView) {
        this.customTabviews.splice(i, 1);
        this.container.clear();
        if (this.customTabviews.length > 0) this.changeTabView(this.customTabviews[0]);
        else this.pickedCustomTabView = null;
        return;
      }
    }
  }

  async deleteCustomSectionFromList(customSection: CustomSection) {
    for (let i = 0; i < this.customSections.length; i++) {
      if (this.customSections[i] === customSection) {
        this.customSections.splice(i, 1);
        if (this.pickedCustomSection == customSection) {
          this.container.clear();
          if (this.customSections.length > 0) {
            this.pickedCustomSection = this.customSections[0];
            this.selectedSection = 0;
            this.selectedElement = 0;
            await this.executeCommand(this.pickedCustomSection);
          } else {
            this.pickedCustomSection = null;
            this.pickedCustomTabView = null;
          }
        }
        return;
      }
    }
  }

  containsVisibleTabView(customTabviews: CustomTabView[]) {
    for (let customTabview of customTabviews) if (!customTabview.invisible) return true;
    return false;
  }

  deleteCustomSection(section: any, event: Event) {
    event.stopPropagation();
    let confirmationMsg =
      'Are you sure about deleting this Section?' + '<br>' + 'All data related to it will be deleted!';
    this.confirmationDialogService.displayConfirmModal(confirmationMsg, null).subscribe(() => {
      this.formBuilderService.deleteCustomSection(section.id).subscribe(async (res) => {
        this.globalMessageService.NotificationPopupGenerator(
          NotificationStatusEnum.Success,
          NotificationTypeEnum.Delete,
          EntityEnum.CUSTOM_SECTION,
        );
        await this.deleteCustomSectionFromList(section);
      });
    });
  }

  editCustomSection(section: CustomSection, event: MouseEvent) {
    event.stopPropagation();
    let data = {
      customSectionsList: this.customSections,
      customFormModule: this.pickedCustomFormModule.value,
      customSection: section,
      customSections: this.customSections,
    };
    this.windowService
      .openWindow(AddCustomSectionDialogComponent, data, {
        width: 500,
        title: 'Edit Section',
        centered: true,
      })
      .then((addedCustomSectionWindow) => {
        addedCustomSectionWindow.onDataChange.subscribe(async (updatedCustomSection) => {
          if (updatedCustomSection != null) {
            if (updatedCustomSection.updatedSectionsOrder) {
              await this.updateCustomSectionsListAndTabViews();
            } else {
              const index = this.customSections.findIndex((section) => section.id === updatedCustomSection.id);
              if (index !== -1) {
                this.customSections[index] = updatedCustomSection;
                if (this.pickedCustomSection.id === updatedCustomSection.id) {
                  this.pickedCustomSection = updatedCustomSection;
                  this.selectedSection = index;
                }
              }
            }
          }
        });
      });
  }

  isDisabledFieldType(fieldType: CustomFieldTypeEnum) {
    return (
      (fieldType == CustomFieldTypeEnum.retrieved_field && this.pickedCustomFormModule.value.moduleName != 'DEAL') ||
      (fieldType == CustomFieldTypeEnum.retrieved_field &&
        this.pickedCustomFormModule.value.moduleName === 'DEAL' &&
        this.pickedCustomTabView?.isDynamicTabView == false)
    );
  }

  isVisibleAddSection() {
    let excludedSections = ['ESG', 'LOAN', 'SHAREHOLDER', 'INVESTOR', 'COMMITTEE_MEMBER', 'STAKEHOLDER'];
    return (
      !isNil(this.pickedCustomFormModule?.value) &&
      !excludedSections.includes(this.pickedCustomFormModule.value.moduleName)
    );
  }
}
