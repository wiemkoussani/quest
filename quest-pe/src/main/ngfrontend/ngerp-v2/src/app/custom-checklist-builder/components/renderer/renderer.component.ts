import {
  Component,
  ComponentFactoryResolver,
  ComponentRef,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  Type,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { ContainerService } from '../../services/container.service';
import { ItemService } from '../../services/item.service';
import { ChecklistData } from '../../models/ChecklistData';
import { CustomChecklistService } from '../../services/custom-checklist.service';
import { noop } from 'rxjs';
import { DynamicDealLifeCycleService } from '../../../pipeline/services/dynamic-deal-life-cycle.service';
import { ChecklistDataContext } from '../../../tasks/models/checklist-data-context.enum';
import { MessageService, SelectItem } from 'primeng/api';
import { ChecklistParameters } from '../../../checklists/models/checklist-parameters';
import { isNil } from 'lodash';
import { ParametersService } from 'src/app/parameters/services/parameters.service';
import { TasksService } from '../../../tasks/services/tasks.service';
import { GlobalMessageService } from 'src/app/utils/services/global-message.service';
import { NotificationStatusEnum } from 'models-lib';
import { UploadFileInputComponent } from '../builder/components/upload-file-input/upload-file-input.component';

@Component({
  selector: 'app-renderer',
  templateUrl: './renderer.component.html',
  styleUrls: ['./renderer.component.css'],
})
export class RendererComponent implements OnInit {
  @ViewChild('childrenViewContainerRef', {
    read: ViewContainerRef,
    static: true,
  })
  childrenViewContainerRef;
  @Input() form: any = { components: [], definition: '' };
  @Input() submission: any = {};
  @Input() workflowInstanceId: number;
  @Input() mode: 'submit' | 'viewSubmission' | 'view';
  @Input() data: any;
  @Input() checklistDataId: number;
  documents: any[] = [];
  newSubmission: string = '';
  inputInstances: ComponentRef<any>[] = [];
  @Output() dataChangeEvent: EventEmitter<any> = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  validChecklistData = true;

  isChecklistHeaderVisible: boolean = false;
  dealCheckListParameters: ChecklistParameters;
  filteredActivities: SelectItem[];

  constructor(
    private resolver: ComponentFactoryResolver,
    private containerService: ContainerService,
    private itemService: ItemService,
    private customChecklistService: CustomChecklistService,
    private dynamicDealLifeCycleService: DynamicDealLifeCycleService,
    private globalMessageService: GlobalMessageService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private parametersService: ParametersService,
    private tasksService: TasksService,
  ) {
    this.dealCheckListParameters = new ChecklistParameters();
  }

  ngOnInit() {
    this.parametersService.getAllOverViewFields(null).subscribe((res) => {
      this.parametersService.overviewFields = res.overviewFieldsDtos;

      if (this.mode === 'view') {
        if (isNil(this.data) || isNil(this.data.validationTaskId)) {
          this.submission = {};
        }
        this.isChecklistHeaderVisible = false;
      } else {
        this.isChecklistHeaderVisible = true;
        if (!isNil(this.data) && !isNil(this.data.dealId)) {
          this.customChecklistService.getChecklistParameters(this.data.dealId).subscribe((res) => {
            this.dealCheckListParameters = res;
            this.dealCheckListParameters.dropboxLink != null
              ? this.dealCheckListParameters.dropboxLink.length != 0
                ? (this.dealCheckListParameters.dropboxLink =
                    this.dealCheckListParameters.dropboxLink.startsWith('http://') ||
                    this.dealCheckListParameters.dropboxLink.startsWith('https://')
                      ? this.dealCheckListParameters.dropboxLink
                      : `http://${this.dealCheckListParameters.dropboxLink}`)
                : null
              : noop;
            if (this.dealCheckListParameters.country == null) {
              this.dealCheckListParameters.country = { name: '' };
            }
          });
        }
      }

      const definition = JSON.stringify(this.form.components);
      this.form.definition = `{"components":${definition}}`;
      this.build(this.form);
    });
  }

  append(containerType: Type<any>, index: number, initMode: boolean = false) {
    const containerFactory = this.resolver.resolveComponentFactory(containerType);
    const containerInstance = this.childrenViewContainerRef.createComponent(containerFactory);
    //this.childrenInstance.push(containerInstance);
    containerInstance.instance.isAddCompoentButtonVisibile = false;
    this.form.components[index].components.forEach((child) => {
      if (child.type != 'AccordionComponent') {
        /** rendering Sections inputs **/
        const childType = this.itemService.fetchClass(child);
        // @ts-ignore
        const childFactory = this.resolver.resolveComponentFactory(childType);
        const childInstance = containerInstance.instance.childrenViewContainerRef.createComponent(childFactory);
        childInstance.instance.schema = child;
        childInstance.instance.forValidation = isNil(this.data) ? false : !isNil(this.data.validationTaskId);
        childInstance.instance.mode = this.mode;
        if (childType == UploadFileInputComponent) {
          childInstance.instance.documentSource = this.data?.documentSource;
          childInstance.instance.relatedToEntity = this.data?.relatedToEntity;
        }
        if (this.mode !== 'view') {
          childInstance.instance.deal = this.data.deal;
          childInstance.instance.showOverviewFields = true;
        }
        if (childInstance.instance.schema.properties.defaultValue !== undefined) {
          childInstance.instance.value = childInstance.instance.schema.properties.defaultValue;
        }
        /**map inputs values based on inputs keys and submission keys **/
        if (this.submission != null && this.submission[child.key] !== undefined) {
          if (childInstance.instance.schema.type === 'Date') {
            if (this.submission[child.key] !== null)
              childInstance.instance.value = new Date(this.submission[child.key]);
          } else {
            childInstance.instance.value = this.submission[child.key];
          }
        }
        this.inputInstances.push(childInstance);
        //containerInstance.instance.childrenInstance.push(childInstance);
      }
      if (child.type == 'AccordionComponent') {
        this.buildChild(child, containerInstance);
      }
    });
    return containerInstance;
  }

  buildChild(childForm, containerRef) {
    const childType = this.containerService.fetchClass(childForm);
    // @ts-ignores
    const childFactory = this.resolver.resolveComponentFactory(childType);
    const editWrapperFactory = this.resolver.resolveComponentFactory(childType);
    const editWrapperInstance = containerRef.instance.childrenViewContainerRef.createComponent(editWrapperFactory);
    const childInstance1 = childFactory.create(editWrapperInstance.injector);
    childInstance1.instance.schema = childForm;
    childInstance1.instance.isAddCompoentButtonVisibile = false;
    editWrapperInstance.instance.isAddCompoentButtonVisibile = false;
    editWrapperInstance.instance.componentRef = childInstance1;
    //
    editWrapperInstance.instance.schema = childForm;
    //
    childForm.components.forEach((child) => {
      if (child.type == 'AccordionComponent') {
        this.buildChild(child, editWrapperInstance);
      }
    });
    childForm.components.forEach((child) => {
      if (child.type != 'AccordionComponent') {
        const childType = this.itemService.fetchClass(child);
        // @ts-ignore
        const childFactory = this.resolver.resolveComponentFactory(childType);
        const childInstance = editWrapperInstance.instance.childrenViewContainerRef.createComponent(childFactory);
        childInstance.instance.schema = child;
        childInstance.instance.mode = this.mode;
        if (this.mode !== 'view') {
          childInstance.instance.deal = this.data.deal;
          childInstance.instance.showOverviewFields = true;
        }
        if (childInstance.instance.schema.properties.defaultValue !== undefined) {
          childInstance.instance.value = childInstance.instance.schema.properties.defaultValue;
        }
        /**map inputs values based on inputs keys and submission keys **/
        if (this.submission[child.key] !== undefined) {
          if (childInstance.instance.schema.type === 'Date') {
            if (this.submission[child.key] !== null)
              childInstance.instance.value = new Date(this.submission[child.key]);
          } else {
            childInstance.instance.value = this.submission[child.key];
          }
        }
        this.inputInstances.push(childInstance);
      }
    });
  }

  build(form) {
    form.components.forEach((c, index) => {
      const componentType = this.containerService.fetchClass(c);
      const containerInstance = this.append(componentType, index, true);
      containerInstance.instance.schema = c;
    });
  }

  generateStringSubmission() {
    /** for submission context this  method  generate submission value for each components mapping each key with its value  **/
    let newSubmission = '{';
    this.inputInstances.forEach((c, index) => {
      const key = JSON.stringify(c.instance.schema.key);
      const value = JSON.stringify(c.instance.value);
      const key_value = `${key} : ${value}`;
      newSubmission = newSubmission + key_value;
      if (index < this.inputInstances.length - 1) newSubmission = `${newSubmission},`;
    });
    newSubmission = `${newSubmission}}`;
    this.newSubmission = newSubmission;
    //console.log(JSON.parse(newSubmission));
    console.log(this.newSubmission);
  }

  saveChecklistData() {
    const checklistData: ChecklistData = new ChecklistData();
    if (
      this.data.checkListData &&
      this.data.checkListData.id != null &&
      (this.data.requestedStatusId != null || this.data.validation == 0)
    ) {
      checklistData.id = this.data.checkListData.id;
    }
    checklistData.submission = this.newSubmission;
    checklistData.checklistInstanceDto = this.form;
    checklistData.workflowInstanceId = this.workflowInstanceId;
    checklistData.documents = this.documents;
    checklistData.dealId = this.data?.deal?.id;
    if (this.data.mode == ChecklistDataContext.Edition_Mode) {
      this.updateChecklistData(checklistData);
    } else {
      this.customChecklistService.checklistDataValidation(checklistData).subscribe((res) => {
        if (!res) {
          this.globalMessageService.customNotificationPopupGenerator(
            NotificationStatusEnum.Error,
            'You need to fill all mandatory Fields',
            'Missed data',
          );
        } else {
          this.updateChecklistData(checklistData);
        }
      });
    }
  }

  updateChecklistData(checklistData: ChecklistData) {
    if (this.data.mode == ChecklistDataContext.Edition_Mode) {
      checklistData.id = this.checklistDataId;
      checklistData.dealId = this.data?.deal?.id;
      this.customChecklistService.saveChecklistData(checklistData).subscribe((res) => {});
      this.dataChangeEvent.emit();
    } else if (this.data.mode == ChecklistDataContext.Request_Mode) {
      this.dataChangeEvent.emit(checklistData);
    }
    this.closeEvent.emit();
    this.globalMessageService.customNotificationPopupGenerator(
      NotificationStatusEnum.Success,
      'Checklist has been updated',
      'Success',
    );
  }

  saveChecklistTask() {
    this.generateStringSubmission();
    const checklistData: ChecklistData = new ChecklistData();
    if (this.data.checkListData && this.data.checkListData.id != null) {
      checklistData.id = this.data.checkListData.id;
    }
    checklistData.submission = this.newSubmission;
    checklistData.checklistInstanceDto = this.form;
    checklistData.documents = this.documents;
    checklistData.dealId = this.data?.deal?.id;
    console.log(this.data);
    this.customChecklistService.checklistDataValidation(checklistData).subscribe((res) => {
      console.log(res);
      this.tasksService
        .saveChecklist(
          {
            isSkipped: false,
            checklistData,
          },
          this.data.taskId,
        )
        .subscribe((res) => {
          console.log(res);
        });
      this.dataChangeEvent.emit({ saved: true });
      this.globalMessageService.customNotificationPopupGenerator(
        NotificationStatusEnum.Success,
        'Checklist has been saved',
        'Success',
      );
    });
  }

  save() {
    this.data.mode = ChecklistDataContext.Edition_Mode;
    this.generateStringSubmission();

    this.saveChecklistData();
  }

  submit() {
    this.data.mode = ChecklistDataContext.Request_Mode;
    this.generateStringSubmission();

    this.saveChecklistData();
  }

  cancel() {
    this.closeEvent.emit();
  }
}
