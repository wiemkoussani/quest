import {
  Component,
  OnInit,
  Input,
  EventEmitter,
  Output,
  ElementRef,
  QueryList,
  ViewChildren,
  NgModule,
  AfterViewInit,
  HostListener,
  Renderer2,
} from '@angular/core';
import { FroalaEditorDirective, FroalaEditorModule, FroalaViewModule } from 'angular-froala-wysiwyg';
import { noop } from 'rxjs';
import { DialogModule } from 'primeng/dialog';
import { ButtonModule } from 'primeng/button';
import { isNil } from 'lodash';
import { TranslatePipeModule } from '../../../pipes/translate.pipe';

@Component({
  selector: 'text-editor',
  templateUrl: './text-editor.component.html',
  styleUrls: ['./text-editor.component.css'],
})
export class TextEditorComponent implements OnInit, AfterViewInit {
  @ViewChildren(FroalaEditorDirective) froalaEditors: QueryList<any>;
  @Input() height: number = 40;
  @Input() content: Text = new Text('');
  @Output() ContentChanged: EventEmitter<any> = new EventEmitter();
  @Output() plainText: EventEmitter<string> = new EventEmitter();
  @Output() onBlurEvent: EventEmitter<string> = new EventEmitter();
  @Input() placeholder: string = '';
  @Input() data: any;
  @Input() disableFroala: boolean = false;

  dialogHeight: number;
  options: Object = {};
  options2: Object = {};

  dialogContent: Text = new Text('');
  display: boolean = false;
  froalaTargetClassName: string = 'fr-wrapper';

  expanded: boolean = false;
  maxHeight: number = 300;
  editor: any;
  constructor(private el?: ElementRef, private renderer?: Renderer2) {}

  ngAfterViewInit(): void {}
  ngOnInit() {
    const disabled = this.disableFroala;
    this.options = {
      placeholderText: this.placeholder,
      heightMin: this.height,
      toolbarButtons: [],
      quickInsertButtons: ['table', 'ul', 'ol', 'hr'],
      key: '8SXSJ1LHAFJVCXCLS==',
      attribution: false,
      events: {
        initialized: (e) => {
          this.editor = e._editor;
          if (disabled) {
            this.editor.edit.off();
          } else {
            const el = this.editor.$el.get(0);
            el.style.height = '24px';
          }
        },
        blur: (e) => {
          this.collapseEditor(this.editor);
          this.onBlurEvent.emit();
        },
        focus: (e) => {
          this.expandEditor(this.editor);
        },
        contentChanged: (e) => {
          this.handleFroalaRelatedLicenseMsgs(this.editor);
          this.autoResize(this.editor);
        },
      },
    };
    this.options2 = {
      heightMin: 100,
      heightMax: 300,
      attribution: false,
      toolbarButtons: [
        'bold',
        'italic',
        'underline',
        'strikeThrough',
        'paragraphFormat',
        'align',
        'formatOL',
        'formatUL',
        'outdent',
        'indent',
        'undo',
        'redo',
      ],

      quickInsertTags: [''],
      key: '8SXSJ1LHAFJVCXCLS==',
      placeholderText: this.placeholder,
      events: {
        'froalaEditor.initialized'(e, editor) {
          if (disabled) {
            editor.edit.off();
          }
        },
      },
    };
  }

  showDialog() {
    this.display = true;
    this.dialogContent = this.content;
  }

  hideDialog() {
    this.content = this.dialogContent;
    this.ContentChanged.emit(this.content);
    const editorInstance = this.froalaEditors.toArray()[1].getEditor(); // Use getEditor() to access the instance
    const plainTextContent = editorInstance.html.get();
    const cleanedText = plainTextContent.replace(/\n/g, ' ');
    this.plainText.emit(cleanedText);

    // this.plainText.emit(this.froalaEditors.toArray()[1]._editor[0].innerText.toString().replace('\n', ' '));
    this.display = false;
  }

  cancel() {
    this.display = false;
  }

  OnFroalaModelChange(event) {
    const editorInstance = this.froalaEditors.toArray()[0]?._editor;
    if (!editorInstance) return;

    let content = this.handleFroalaContent(editorInstance.html.get());
    const textContent = content.replace(/<[^>]+>/g, ' ');
    this.display ? noop() : this.plainText.emit(content);
    this.ContentChanged.emit(content);
  }

  OnFroalaInit(event) {
    console.log(event);
  }

  @HostListener('click')
  onClick() {
    if (!isNil(this.el.nativeElement.querySelector('.fr-placeholder')))
      this.renderer.setStyle(this.el.nativeElement.querySelector('.fr-placeholder'), 'z-index', '0');
    this.el.nativeElement.querySelector(' div.fr-wrapper > div p').click();
    //this.el.nativeElement.click();
  }

  @HostListener('mouseenter')
  onmouseenter() {
    if (!isNil(this.el.nativeElement.querySelector('.fr-placeholder')))
      this.renderer.setStyle(this.el.nativeElement.querySelector('.fr-placeholder'), 'z-index', '0');
  }

  @HostListener('mouseleave')
  onMouseLeave() {
    if (!isNil(this.el.nativeElement.querySelector('.fr-placeholder')))
      this.renderer.setStyle(this.el.nativeElement.querySelector('.fr-placeholder'), 'z-index', '2');
  }
  expandEditor(editor) {
    const el = editor.$el.get(0);
    el.style.height = 'auto';
    el.style.height = `${el.scrollHeight}px`;
    el.style.overflow = 'hidden';
  }

  collapseEditor(editor) {
    const el = editor.$el.get(0);
    el.style.height = '24px';
    el.style.overflow = 'hidden';
  }

  autoResize(editor) {
    const el = editor.$el.get(0);
    el.style.height = 'auto';
    el.style.height = `${el.scrollHeight}px`;
  }

  handleFroalaRelatedLicenseMsgs(editor) {
    const content = editor.html.get();
    let preservedContent = content.replace(/  /g, ' &nbsp;');

    const decodedContent = this.decodeHtmlEntities(preservedContent);

    const hasLicenseTag = /<!-- Powered by Froala Editor -->|data-f-id="pbf"/.test(decodedContent);

    if (hasLicenseTag) {
      // Remove the Froala license tag
      const cleanedContent = decodedContent
        .replace(/<!-- Powered by Froala Editor -->/g, '')
        .replace(/<p data-f-id="pbf".*?<\/p>/g, '');

      // Update the editor with the cleaned content
      editor.html.set(cleanedContent);
      console.log(cleanedContent);
    }
    editor.selection.setAtEnd(editor.$el.get(0));
    editor.selection.restore();
  }
  handleFroalaContent(content) {
    let preservedContent = content.replace(/  /g, ' &nbsp;');

    let decodedContent = this.decodeHtmlEntities(preservedContent);

    let hasLicenseTag = /<!-- Powered by Froala Editor -->|data-f-id="pbf"/.test(decodedContent);

    if (hasLicenseTag) {
      let cleanedContent = decodedContent
        .replace(/<!-- Powered by Froala Editor -->/g, '')
        .replace(/<p data-f-id="pbf".*?<\/p>/g, '');

      console.log(cleanedContent);
      return cleanedContent;
    }
    return content;
  }
  decodeHtmlEntities(html: string): string {
    let textArea = document.createElement('textarea');
    textArea.innerHTML = html;
    return textArea.value;
  }
}

@NgModule({
  declarations: [TextEditorComponent],
  imports: [FroalaEditorModule.forRoot(), FroalaViewModule.forRoot(), DialogModule, ButtonModule, TranslatePipeModule],
  exports: [TextEditorComponent],
})
export class TextEditorModule {}
