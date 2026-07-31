import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  NgModule,
  Output,
  ViewContainerRef,
  ElementRef,
} from '@angular/core';
import { TextEditorComponent } from '../components/text-editor/text-editor.component';
import { InputExpressionValidationService } from '../services/input-expression-validation.service';

@Directive({
  selector: '[froala-directive]',
  exportAs: 'froalaDirective',
})
export class FroalaDirective implements AfterContentInit {
  textEditorComponent: TextEditorComponent = new TextEditorComponent();
  maxCallStack: number = 0;

  @Output() textChange = new EventEmitter();
  @Output() invalidPlainText = new EventEmitter();

  constructor(
    private container: ViewContainerRef,
    private cfr: ComponentFactoryResolver,
    private inputValidationService: InputExpressionValidationService,
  ) {
    const textEditorFactory = this.cfr.resolveComponentFactory(TextEditorComponent);
    const textEditorComponentRef = this.container.createComponent(textEditorFactory);
    this.textEditorComponent = textEditorComponentRef.instance;
  }

  _text: Text;

  @Input() set text(val) {
    this._text = val;
    this.textEditorComponent.content = val;
    this.maxCallStack++;
  }

  ngAfterContentInit(): void {
    this.textEditorComponent.ContentChanged.subscribe((newContent) => {
      this._text = newContent;
      this.textChange.emit(this._text);
    });
    this.textEditorComponent.plainText.subscribe((rawText) => {
      this.invalidPlainText.emit(this.inputValidationService.validateInputByExportRegex(rawText.toLowerCase()));
    });
  }
}

@NgModule({
  declarations: [FroalaDirective],
  exports: [FroalaDirective],
})
export class FroalaDirectiveModule {}
