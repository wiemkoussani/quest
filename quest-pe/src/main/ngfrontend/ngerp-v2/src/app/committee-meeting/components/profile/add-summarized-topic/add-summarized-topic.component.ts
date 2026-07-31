import { Component, OnInit, Output, EventEmitter, Input, ElementRef, Renderer2 } from '@angular/core';
import { CommitteeService } from 'src/app/committee-meeting/services/committee.service';
import { CommitteeTopic } from 'src/app/committee-meeting/models/committee-topic';
import { CommitteeTopicGrid } from 'src/app/committee-meeting/models/committee-topic-grid';
import { WindowService, WindowConfigService } from 'window-lib';
import { AddTopicComponent } from '../add-topic/add-topic.component';
import { COMMITTEE_ADD_CONFIG } from 'src/app/committee-meeting/committee-meeting.config';
import { isNil } from 'lodash';
import { TranslateService } from '@ngx-translate/core';
import { SharedAuditService } from 'src/app/utils/services/shared-audit.service';
import { AuditComponent } from 'utils-lib';

@Component({
  selector: 'app-add-summarized-topic',
  templateUrl: './add-summarized-topic.component.html',
  styleUrls: ['./add-summarized-topic.component.css'],
})
export class AddSummarizedTopicComponent extends AuditComponent implements OnInit {
  @Output() dataChangeEvent = new EventEmitter();
  @Output() closeEvent = new EventEmitter();
  @Input() data;

  topics: CommitteeTopic[] = [];
  selectedTopics: CommitteeTopic[] = [];
  componentName: any;

  constructor(
    private translateService: TranslateService,
    private committeeService: CommitteeService,
    private windowService: WindowService,
    private windowConfigService: WindowConfigService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
    private sharedAuditService: SharedAuditService,
  ) {
    super(sharedAuditService);

    this.translateService.get('COMPONENT_NAME').subscribe((res) => {
      this.componentName = res;
    });
  }

  ngOnInit() {
    //this.selectedTopics=isNil(this.data)?[]:this.data;
    this.committeeService.getAllCommitteeTopics().subscribe((res) => (this.topics = res));
  }
  addNewTopic() {
    this.windowService
      .openWindowDeprecated(
        AddTopicComponent,
        { committeeId: this.data.committeeId },
        this.windowConfigService.createConfig(COMMITTEE_ADD_CONFIG, this.componentName.ADD_TOPIC),
      )
      .then((addWindow) => {
        addWindow.onDataChange.subscribe((res) => {
          console.log('*******', res);
          this.selectedTopics.push(res);
          //isNil(data)?this.committee.committeeTopics.push(res):this.committee.committeeTopics[index]=res;
        });
      });
  }

  save() {
    console.log('selectedTopics==>', this.selectedTopics);
    this.dataChangeEvent.emit(this.selectedTopics);
    this.closeEvent.emit();
  }
  cancel() {
    this.closeEvent.emit();
  }
}
