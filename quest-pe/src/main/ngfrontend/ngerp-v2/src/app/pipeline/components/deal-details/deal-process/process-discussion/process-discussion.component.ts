import {
  Component,
  OnInit,
  Input,
  OnChanges,
  SimpleChanges,
  Renderer2,
  ElementRef,
  AfterViewInit,
} from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';
import { isNil } from 'lodash';

@Component({
  selector: 'app-process-discussion',
  templateUrl: './process-discussion.component.html',
  styleUrls: ['./process-discussion.component.css'],
})
export class ProcessDiscussionComponent extends AuditComponent implements OnInit, OnChanges {
  @Input() stepOrArtifactId: number;
  @Input() type: string;
  @Input() data: any = {};
  addNewComment: boolean = false;
  requestComment: string = '';
  discussion: any = [];
  constructor(
    private processInstanceService: ProcessInstanceService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {
    if (this.type == 'step' && !isNil(this.stepOrArtifactId)) {
      this.processInstanceService.getStepDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    } else if (this.type == 'artifact' && !isNil(this.stepOrArtifactId)) {
      this.processInstanceService.getArtifactDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    }
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (this.type == 'artifact' && !isNil(this.stepOrArtifactId)) {
      this.processInstanceService.getArtifactDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    } else if (this.type == 'step' && !isNil(this.stepOrArtifactId)) {
      this.processInstanceService.getStepDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    }
    this.addNewComment = false;
  }

  newComment() {
    this.addNewComment = !this.addNewComment;
  }

  saveNewComment() {
    this.addNewComment = !this.addNewComment;
    if (this.type == 'artifact' && this.requestComment.length != 0) {
      this.processInstanceService.saveArtifactComment(this.stepOrArtifactId, this.requestComment).subscribe(() => {
        this.processInstanceService.getArtifactDiscussion(this.stepOrArtifactId).subscribe((res) => {
          this.discussion = res;
        });
      });
    } else if (this.type == 'step' && this.requestComment.length != 0) {
      this.processInstanceService.saveStepComment(this.stepOrArtifactId, this.requestComment).subscribe(() => {
        if (!isNil(this.stepOrArtifactId)) {
          this.processInstanceService.getStepDiscussion(this.stepOrArtifactId).subscribe((res) => {
            this.discussion = res;
          });
        }
      });
    }
    this.requestComment = '';
  }

  refresh() {
    if (this.type == 'step') {
      this.processInstanceService.getStepDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    } else if (this.type == 'artifact') {
      this.processInstanceService.getArtifactDiscussion(this.stepOrArtifactId).subscribe((res) => {
        this.discussion = res;
      });
    }
  }
}
