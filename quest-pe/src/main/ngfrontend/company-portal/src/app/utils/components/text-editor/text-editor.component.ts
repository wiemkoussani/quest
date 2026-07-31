import {
  Component,
  OnInit,
  Input,
  EventEmitter,
  Output,
  ViewChild,
  ElementRef,
  QueryList,
  ViewChildren,
} from '@angular/core';
import { FroalaEditorDirective } from 'angular-froala-wysiwyg';
import { noop } from 'rxjs';

@Component({
  selector: 'app-text-editor',
  templateUrl: './text-editor.component.html',
  styleUrls: ['./text-editor.component.css'],
})
export class TextEditorComponent implements OnInit {
  @ViewChildren(FroalaEditorDirective) froalaEditors: QueryList<any>;
  @Input() height: number;
  @Output() ContentChanged: EventEmitter<any> = new EventEmitter();
  @Output() plainText: EventEmitter<string> = new EventEmitter();

  dialogHeight: number;
  options: Object = {};
  options2: Object = {
    heightMin: 100,
    heightMax: 300,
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
      'paragraphFormat',
      'align',
      'formatOL',
      'formatUL',
      'outdent',
      'indent',
      '-',
      'embedly',
      'insertLink',
      'insertTable',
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
  content: Text = new Text('');
  dialogContent: Text = new Text('');
  display: boolean = false;
  froalaTargetClassName: string = 'fr-wrapper';

  constructor() {}

  ngOnInit() {
    this.options = {
      placeholderText: '',
      heightMin: this.height,
      toolbarButtons: [],
      quickInsertButtons: ['table', 'ul', 'ol', 'hr'],
      key: '8SXSJ1LHAFJVCXCLS==',
    };
  }

  showDialog() {
    this.display = true;
    this.dialogContent = this.content;
  }

  hideDialog() {
    this.content = this.dialogContent;
    this.ContentChanged.emit(this.content);
    this.plainText.emit(this.froalaEditors.toArray()[1]._editor[0].innerText.toString().replace('\n', ' '));
    this.display = false;
  }

  cancel() {
    this.display = false;
  }

  OnFroalaModelChange() {
    !this.display
      ? this.plainText.emit(this.froalaEditors.toArray()[0]._editor[0].innerText.toString().replace('\n', ' '))
      : noop();
    this.ContentChanged.emit(this.content);
  }
}
