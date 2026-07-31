import {
  Component,
  OnInit,
  Input,
  Output,
  EventEmitter,
  OnChanges,
  SimpleChanges,
  Renderer2,
  ElementRef,
} from '@angular/core';
import { ProcessInstanceService } from 'src/app/pipeline/services/process-instance.service';
import { AuditComponent } from 'utils-lib';
import { SharedAuditService } from '../../../../../utils/services/shared-audit.service';

@Component({
  selector: 'app-process-discussion-box',
  templateUrl: './process-discussion-box.component.html',
  styleUrls: ['./process-discussion-box.component.css'],
})
export class ProcessDiscussionBoxComponent extends AuditComponent implements OnInit, OnChanges {
  @Input() post: any;
  @Input() commentId?: number;
  @Input() type: 'comment' | 'reply';
  @Output() refresh = new EventEmitter();
  display: boolean = false;
  requestComment: string = '';
  constructor(
    private processInstanceService: ProcessInstanceService,
    sharedService: SharedAuditService,
    private renderer: Renderer2,
    private elementRef: ElementRef,
  ) {
    super(sharedService);
  }

  ngOnInit() {}

  ngOnChanges(changes: SimpleChanges): void {
    this.display = false;
  }

  openReply() {
    this.display = !this.display;
  }
  saveReply(id) {
    this.display = !this.display;
    if (this.requestComment.length != 0) {
      const commentId = this.type == 'comment' ? this.post.id : this.commentId;
      this.processInstanceService.saveCommentReply(id, commentId, this.requestComment, this.type).subscribe(() => {
        this.refresh.emit();
      });
    }
    this.requestComment = '';
  }
}
