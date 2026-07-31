import {
  Component,
  ComponentFactoryResolver,
  ElementRef,
  EventEmitter,
  Input,
  OnInit,
  Output,
  Renderer2,
  ViewChild,
  ViewContainerRef,
} from '@angular/core';
import { CustomChecklistService } from '../../../services/custom-checklist.service';
import { RendererComponent } from '../renderer.component';
import { ChecklistDataContext } from '../../../../tasks/models/checklist-data-context.enum';
import { isUndefined } from 'lodash';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';

@Component({
  selector: 'app-checklist',
  templateUrl: './checklist.component.html',
  styleUrls: ['./checklist.component.css'],
})
export class ChecklistComponent extends AuditComponent implements OnInit {
  @ViewChild('renderer', { read: ViewContainerRef, static: true }) rendererr;
  @Input() data: any = {};
  @Input() checklistInstance: any = {};
  @Input() workflowInstanceId: number;
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  lastSubmission: any = {};
  rendererComponent: RendererComponent;

  constructor(
    private customChecklistService: CustomChecklistService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private cfr: ComponentFactoryResolver,
    sharedService: SharedAuditService,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    this.workflowInstanceId = this.data.workflowInstanceId;
    if (this.data.mode == ChecklistDataContext.Edition_Mode)
      this.checklistInstance = this.data.checkListData.checklistInstanceDto;
    else this.checklistInstance = this.data.checklistInstance;

    if (this.checklistInstance.definition !== undefined)
      this.checklistInstance.components = JSON.parse(this.checklistInstance.definition).components;
    console.log('%c___Form @Checklist___', 'background: #222; color: #bada55');
    console.log(this.checklistInstance);
    console.log('%c___-------------___', 'background: #222; color: #bada55');
    console.log(this.data);
    if (this.data.mode == ChecklistDataContext.Edition_Mode) {
      const rendererFactory = this.cfr.resolveComponentFactory(RendererComponent);
      const rendererComponent = this.rendererr.createComponent(rendererFactory);

      rendererComponent.instance.workflowInstanceId = this.data.checkListData.workflowInstanceId;
      rendererComponent.instance.form = this.data.checkListData.checklistInstanceDto;
      rendererComponent.instance.mode = 'submit';
      rendererComponent.instance.data = this.data;
      rendererComponent.instance.closeEvent.subscribe((res) => this.closeEvent.emit());
      rendererComponent.instance.submission = JSON.parse(this.data.checkListData.submission);
      rendererComponent.instance.documents = this.data.checkListData.documents;
      rendererComponent.instance.checklistDataId = this.data.checkListData.id;
      this.rendererComponent = rendererComponent.instance;
    } else {
      const rendererFactory = this.cfr.resolveComponentFactory(RendererComponent);
      const rendererComponent = this.rendererr.createComponent(rendererFactory);
      rendererComponent.instance.workflowInstanceId = this.workflowInstanceId;
      rendererComponent.instance.form = this.checklistInstance;
      if (this.data.checkListData && this.data.checkListData.id != null) {
        rendererComponent.instance.submission = JSON.parse(this.data.checkListData.submission);
      }
      if (
        this.data.mode === ChecklistDataContext.Request_Mode ||
        this.data.mode === ChecklistDataContext.Edition_Mode
      ) {
        rendererComponent.instance.mode = 'submit';
      } else if (this.data.mode === ChecklistDataContext.ViewSubmission_Mode) {
        rendererComponent.instance.mode = 'viewSubmission';
        rendererComponent.instance.documents = this.data.checkListData.documents;
      } else {
        rendererComponent.instance.mode = 'view';
      }

      rendererComponent.instance.data = this.data;
      rendererComponent.instance.dataChangeEvent.subscribe((checklistData) => {
        console.log(checklistData);
        this.dataChangeEvent.emit(checklistData);
      });
      rendererComponent.instance.closeEvent.subscribe((res) => this.closeEvent.emit());
      if (!isUndefined(this.data.checkListData)) {
        const submission = this.data.checkListData.submission;
        const checklistDataId = this.data.checkListData.id;
        this.lastSubmission = JSON.parse(submission);
        console.log(this.lastSubmission);
        rendererComponent.instance.submission = this.lastSubmission;
        rendererComponent.instance.checklistDataId = checklistDataId;
      }

      this.rendererComponent = rendererComponent.instance;
    }
  }
}
