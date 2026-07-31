import { Component, OnInit, Input } from '@angular/core';

@Component({
  selector: 'app-text-editor',
  templateUrl: './text-editor.component.html',
  styleUrls: ['./text-editor.component.css'],
})
export class TextEditorComponent implements OnInit {
  @Input() height: number;
  @Input() content: Text = new Text('');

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

  dialogContent: Text = new Text('');
  display: boolean = false;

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
    this.display = false;
    this.content = this.dialogContent;
  }

  cancel() {
    this.display = false;
  }
}
