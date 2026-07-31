import {
  AfterContentInit,
  ComponentFactoryResolver,
  Directive,
  EventEmitter,
  Input,
  NgModule,
  OnInit,
  Output,
  ViewContainerRef,
} from '@angular/core';
import { TextEditorComponent } from '../components/text-editor/text-editor.component';
import { InputExpressionValidationService } from '../../input-validation-directive/services/input-expression-validation.service';
import { isNil } from 'lodash';

@Directive({
  selector: '[froala-directive]',
  exportAs: 'froalaDirective',
})
export class FroalaDirective implements OnInit, AfterContentInit {
  textEditorComponent: TextEditorComponent = new TextEditorComponent();
  maxCallStack: number = 0;

  @Output() textChange = new EventEmitter();
  @Output() invalidPlainText = new EventEmitter();
  @Output() blurEvent = new EventEmitter();
  @Input() placeholder: string = '';
  @Input() data: any;
  @Input() disableFroala: boolean = false;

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

  ngOnInit(): void {
    this.textEditorComponent.data = !isNil(this.data) ? this.data : '';
    this.textEditorComponent.placeholder = this.placeholder;
    this.textEditorComponent.disableFroala = this.disableFroala;
  }

  ngAfterContentInit(): void {
    this.textEditorComponent.ContentChanged.subscribe((newContent) => {
      this._text = newContent;
      this.textChange.emit(this._text);
    });
    this.textEditorComponent.plainText.subscribe((rawText) => {
      this.invalidPlainText.emit(this.inputValidationService.validateInputByExportRegex(rawText.toLowerCase()));
    });
    this.textEditorComponent.onBlurEvent.subscribe(() => {
      this.blurEvent.emit();
    });
  }
}

@NgModule({
  declarations: [FroalaDirective],
  exports: [FroalaDirective],
})
export class FroalaDirectiveModule {}
