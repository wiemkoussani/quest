import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { GitCommitInfo } from '../../models/gitCommitInfo';
import { ReleaseNotesService } from '../../services/release-notes.service';

@Component({
  selector: 'app-commit-details',
  templateUrl: './commit-details.component.html',
  styleUrls: ['./commit-details.component.css'],
})
export class CommitDetailsComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  title: string;
  commit: GitCommitInfo;

  description: string;

  options: Object = {
    heightMin: 100,
    heightMax: 100,
    toolbarButtons: [
      'bold',
      'italic',
      'underline',
      'strikeThrough',
      'subscript',
      'superscript',
      '|',
      'fontFamily',
      'fontSize',
      'color',
      'inlineStyle',
      'paragraphStyle',
      '|',
      'emoticons',
      'specialCharacters',
      'insertHR',
      'selectAll',
      'clearFormatting',
      '|',
      'spellChecker',
      'html',
      '|',
      'undo',
      'redo',
    ],
    quickInsertTags: [''],
    key: '8SXSJ1LHAFJVCXCLS==',
  };

  constructor(private releaseNotesService: ReleaseNotesService) {}

  ngOnInit(): void {}

  save() {
    this.releaseNotesService.saveCommit(this.commit).subscribe((data) => {
      this.commit = data;
      this.cancel();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
}
