import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  OnInit,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ExitOutlook } from '../../models/exit-outlook';
import { ExitService } from '../../services/exit.service';
import { isNil } from 'lodash';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../utils/services/shared-audit.service';
import {
  ComponentIdentifierForVisibilityEnum,
  CustomForm,
  CustomTabView,
  EntityAuditEnum,
  FieldConfigurationShortcut,
  STableConfig,
  TableColumn,
  EntityEnum,
} from 'models-lib';
import { RevisionsListComponent } from '../../../utils/components/revisions-list/revisions-list.component';
import { ModuleLoadService } from '../../../utils/services/module-load.service';
import { ExpectedExitOutlook } from '../../models/expected-exit-outlook';
import { WindowService, WindowConfigService, INTRO_CONFIG_PIPELINE } from 'window-lib';
import { AddExpectedExitOutlookComponent } from '../add-expected-exit-outlook/add-expected-exit-outlook.component';
import { ACTIONS_CONFIG } from 'src/app/actions-steps/actions-config';
import { FormsModule } from '@angular/forms';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'src/app/utils/models/NotificationStatusEnum';
import { NotificationTypeEnum } from 'src/app/utils/models/NotificationTypeEnum';
import { TableColumnEditorBackendService } from '../../../table/services/table-column-editor-backend.service';
import { TableColumnExitService } from '../../services/table-column-exit.service';
import { FormBuilderService } from '../../../custom-form/services/form-builder.service';

@Component({
  selector: 'app-exit-outlook',
  templateUrl: './exit-outlook.component.html',
  styleUrls: ['./exit-outlook.component.css'],
})
export class ExitOutlookComponent extends AuditComponent implements OnInit {
  @ViewChild('revision', { read: ViewContainerRef, static: false }) revisionModuleContainerRef: ViewContainerRef;

  tableColumns = TableColumnExitService.getExitTableColumns();
  sTableConfig: STableConfig = {
    includeVisibilityModification: true,
    includePagination: false,
    includeSort: true,
    isNoRecordsVisible: false,
    isSearchEnabled: false,
  };

  checkedswitch: boolean = true;
  exitOutlook: ExitOutlook = new ExitOutlook();
  dateStartProcess: Date;
  action: string = '';
  actionObj: any;
  list: any[] = [];
  selectedValues: string[] = [];
  checked: boolean;
  editedElt: any;
  testEdit: boolean = false;
  disabled: boolean = true;
  years: any[] = [];
  selectedYear: any;
  quarters: any[] = [];
  selectedQuarter: any;
  exitTypes: any[] = [];
  submitted: boolean = false;
  submittedNextStep: boolean = false;
  hasUpdateAccess: boolean = true;
  isVisible: boolean = true;
  validCustomFields: boolean = true;
  customTabView: CustomTabView;
  customForm: CustomForm;

  constructor(
    public windowService: WindowService,
    public formBuilderService: FormBuilderService,
    public tableColumnEditorBackendService: TableColumnEditorBackendService,
    public windowConfigService: WindowConfigService,
    private exitService: ExitService,
    private componentFactoryResolver: ComponentFactoryResolver,
    private moduleLoadService: ModuleLoadService,
    private globalMessageService: GlobalMessageService,
    public featureToggleService: FeatureToggleService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
    for (let i = 2027; i > 1970; i--) {
      this.years.push({ label: i.toString(), value: i, displayField: i.toString() });
    }
    this.quarters.push(
      { label: 'Q1', value: 'Q1' },
      { label: 'Q2', value: 'Q2' },
      {
        label: 'Q3',
        value: 'Q3',
      },
      { label: 'Q4', value: 'Q4' },
    );
  }

  async ngOnInit() {
    this.getCustomExitOutlookForm();
    this.tableColumnEditorBackendService.getTableColumnsDynamically(
      ComponentIdentifierForVisibilityEnum.Exit_STABLE,
      this.tableColumns,
    );
    await this.getExitOutlook(this.data.deal.id, this.data.revisionId)
      .toPromise()
      .then((res) => {
        if (res != null) {
          this.exitOutlook = res;
          this.convertExpectedExists();
          if (this.exitOutlook.active == true) {
            this.disabled = false;
          } else {
            this.disabled = true;
          }
          if (res.dateStartProcess != null) {
            this.dateStartProcess = res.dateStartProcess;
          }
          this.list = res.nextStep;
          for (let item of res.nextStep) {
            if (item.done == true) {
              this.selectedValues.push(item.action);
            }
          }
          this.checked = this.selectedValues.length == this.list.length;
          if (!isNil(res.year)) {
            this.selectedYear = { label: res.year.toString(), value: res.year, displayField: res.year.toString() };
          }
          if (!isNil(res.expectedExitQuarter)) {
            this.selectedQuarter = {
              label: res.expectedExitQuarter.toString(),
              value: res.expectedExitQuarter.toString(),
            };
          }
        } else res = new ExitOutlook();
      });

    this.exitService.getDealExitTypes().subscribe((res) => {
      this.exitTypes = [...res];
    });
  }
  getExitOutlook(dealId: number, revisionId: number) {
    if (isNil(revisionId)) {
      return this.exitService.getExitOutlook(dealId);
    }
    return this.exitService.getExitOutlookAtSpecificRevision(dealId, revisionId);
  }

  getCustomExitOutlookForm() {
    this.formBuilderService.getFormByCustomTabViewId(this.customTabView.id, this.getDealId()).subscribe(
      (customForm: CustomForm) => {
        this.customForm = customForm;
      },
      (err) => {
        this.customForm = {
          id: null,
          entityScope: null,
          fieldSets: [],
        };
      },
    );
  }

  convertExpectedExists() {
    this.exitOutlook.expectedExitOutlookList.map((elt) => {
      elt.expectedExits.map((param) => (param.name = param.value));
    });
  }

  addExpectedExitOutlook() {
    this.editExpectedExitOutlook();
  }

  editExpectedExitOutlook(expectedExitOutlook?: ExpectedExitOutlook, index?: number) {
    let data = { expectedExitOutlook, exitTypes: this.exitTypes };
    let editMode = !isNil(expectedExitOutlook);
    let windowConf = { ...ACTIONS_CONFIG };
    windowConf.tutoInfo = INTRO_CONFIG_PIPELINE.expectedExitOutlook;
    this.windowService
      .openWindow(AddExpectedExitOutlookComponent, data, this.windowConfigService.createConfig(windowConf, 'Add'))
      .then((addExpectedExitWindow) => {
        addExpectedExitWindow.onDataChange.subscribe((res) => {
          if (editMode) {
            this.exitOutlook.expectedExitOutlookList[index] = res;
          } else {
            this.exitOutlook.expectedExitOutlookList.push(res);
          }
          this.convertExpectedExists();
        });
      });
  }

  setExitOutlookDetails() {
    this.isVisible = false;
    this.dateStartProcess = this.exitOutlook.startProcessDate;
    this.list = this.exitOutlook.nextStep;
    for (let item of this.list) {
      if (item.done == true) {
        this.selectedValues.push(item.action);
      }
    }
    if (!isNil(this.exitOutlook.year)) {
      this.selectedYear = {
        label: this.exitOutlook.year.toString(),
        value: this.exitOutlook.year,
        displayField: this.exitOutlook.year.toString(),
      };
    }
    if (!isNil(this.exitOutlook.expectedExitQuarter)) {
      this.selectedQuarter = {
        label: this.exitOutlook.expectedExitQuarter.toString(),
        value: this.exitOutlook.expectedExitQuarter.toString(),
      };
    }
  }

  handleChange() {
    if (this.exitOutlook.active) {
      this.disabled = false;
    } else {
      this.exitOutlook.potential = '';
      this.dateStartProcess = null;
      this.selectedQuarter = null;
      this.selectedYear = null;
      this.exitOutlook.startProcessDate = null;
      this.exitOutlook.year = null;
      this.exitOutlook.expectedExitOne = null;
      this.exitOutlook.expectedExitQuarter = '';
      this.exitOutlook.expectedExitTwo = null;
      this.exitOutlook.done = null;
      this.exitOutlook.nextStep = [];
      this.list = [];
      this.disabled = true;
    }
  }

  validSave(): boolean {
    return this.featureToggleService.isApplicable('EXIT_OUTLOOK_MODE.INSTRUMENT_TABLE')
      ? true
      : !isNil(this.selectedYear) && !this.exitOutlook.active == false;
  }

  save(invalidForm: boolean) {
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
    if (!this.validCustomFields) return;
    let newExitOutlook: ExitOutlook = new ExitOutlook();
    if (
      this.exitOutlook.active == true ||
      this.featureToggleService.isApplicable('EXIT_OUTLOOK_MODE.INSTRUMENT_TABLE')
    ) {
      newExitOutlook.active = this.exitOutlook.active;
      if (this.featureToggleService.isApplicable('EXIT_OUTLOOK_MODE.EXIT_DATE_YEAR')) {
        newExitOutlook.year = this.selectedYear.value;
        newExitOutlook.expectedExitsOne = this.exitOutlook.expectedExitsOne;
        newExitOutlook.expectedExitQuarter = !isNil(this.selectedQuarter) ? this.selectedQuarter.value : null;
        newExitOutlook.expectedExitsTwo = this.exitOutlook.expectedExitsTwo;
        newExitOutlook.expectedExitThree = this.exitOutlook.expectedExitThree;
      }

      newExitOutlook.startProcessDate = this.exitOutlook.startProcessDate;
      newExitOutlook.potential = this.exitOutlook.potential;
      newExitOutlook.done = this.exitOutlook.done;
      newExitOutlook.id = this.exitOutlook.id;
      newExitOutlook.nextStep = [];
      newExitOutlook.expectedExitOutlookList = this.exitOutlook.expectedExitOutlookList;

      for (let step of this.selectedValues) {
        for (let item of this.list) {
          if (step == item.action) {
            item.done = true;
            newExitOutlook.nextStep.push(item);
          }
        }
      }
      for (let item of this.list) {
        if (!this.selectedValues.includes(item.action)) {
          newExitOutlook.nextStep.push(item);
        }
      }
      newExitOutlook.submittedCustomFields = this.exitOutlook.submittedCustomFields;
    } else {
      newExitOutlook.active = this.exitOutlook.active;
      newExitOutlook.nextStep = [];
    }
    this.exitService.postExitOutlook(this.data.deal.id, newExitOutlook).subscribe((res) => {
      this.exitOutlook = res;
      this.convertExpectedExists();
      this.globalMessageService.NotificationPopupGenerator(
        NotificationStatusEnum.Success,
        NotificationTypeEnum.Save,
        EntityEnum.EXITOUTLOOK,
      );
    });
  }

  deleteExpectedExitOutlook(index) {
    this.exitOutlook.expectedExitOutlookList.splice(index, 1);
  }

  onSubmit() {
    this.submittedNextStep = false;
    for (let item of this.list) {
      if (item.action == this.action) {
        this.submittedNextStep = true;
        return;
      }
    }
    if (this.action.length == 0) {
      return;
    }
    if (!this.testEdit) {
      this.actionObj = {
        action: this.action,
        done: false,
      };
      this.list.push(this.actionObj);
      this.action = '';
    } else {
      this.editedElt.action = this.action;
      this.action = '';
      this.testEdit = false;
    }
    if (this.selectedValues.length == this.list.length) {
      this.checked = true;
    } else {
      this.checked = false;
    }
  }

  delete(elt) {
    var index = this.list.indexOf(elt);
    this.list.splice(index, 1);
  }

  multipleDelete() {
    for (var i in this.selectedValues) {
      var obj = this.list.find((obj) => obj.action == this.selectedValues[i]);
      this.delete(obj);
    }
    this.selectedValues = [];
    this.checked = false;
  }

  selectAll(event) {
    this.selectedValues = this.list.map((item) => item.action);
    for (var i in this.list) {
      if (event.checked) {
        this.list[i].done = true;
      } else {
        this.list[i].done = false;
        this.selectedValues = [];
      }
    }
  }

  toggleVisibility(isChecked: boolean, elt) {
    elt.done = isChecked;
    if (this.selectedValues.length == this.list.length) {
      this.checked = true;
    } else {
      this.checked = false;
    }
  }

  edit(elt) {
    this.action = elt.action;
    this.editedElt = elt;
    this.testEdit = true;
  }

  hasUpdateAccessOperation(): boolean {
    return !isNil(this.hasUpdateAccess) && this.hasUpdateAccess;
  }

  getDealId(): number | null {
    if (this.data != null && this.data.deal != null) {
      return this.data.deal.id;
    }
    return null;
  }

  updateExitVisibility(tableColumn: TableColumn) {
    this.tableColumnEditorBackendService
      .updateTemplate(tableColumn, ComponentIdentifierForVisibilityEnum.Exit_STABLE)
      .subscribe();
  }
}
