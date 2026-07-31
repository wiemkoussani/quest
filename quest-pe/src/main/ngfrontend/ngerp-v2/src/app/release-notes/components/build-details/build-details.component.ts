import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { BuildInfo } from '../../models/buildInfo';
import { ReleaseNotesService } from '../../services/release-notes.service';

@Component({
  selector: 'app-build-details',
  templateUrl: './build-details.component.html',
  styleUrls: ['./build-details.component.css'],
})
export class BuildDetailsComponent implements OnInit {
  @Input() data: any;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();

  title: string;
  build: BuildInfo;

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

  ngOnInit(): void {
    this.build = this.data.build;
  }

  save() {
    console.log(this.build);
    this.releaseNotesService.saveBuild(this.build).subscribe((data) => {
      this.build = data;
      this.cancel();
    });
  }
  cancel() {
    this.closeEvent.emit();
  }
}
