import {
  ComponentFactoryResolver,
  ComponentRef,
  Directive,
  ElementRef,
  EventEmitter,
  HostListener,
  Inject,
  Injector,
  Input,
  Optional,
  Output,
  ViewContainerRef,
} from '@angular/core';
import getCaretCoordinates from 'textarea-caret';
import { CustomMenuComponentComponent } from '../components/form-builder/field-settings-templates/custom-menu-component/custom-menu-component.component';

export interface ChoiceSelectedEvent {
  choice: any;
  insertedAt: {
    start: number;
    end: number;
  };
}

@Directive({
  selector: '[mwlTextInputAutocomplete]',
})
export class TextInputAutocompleteDirective {
  @Input() triggerCharacter = '@';
  @Input() menuComponent = CustomMenuComponentComponent;
  @Output() menuShown = new EventEmitter();
  @Output() menuHidden = new EventEmitter();
  @Output() choiceSelected = new EventEmitter<ChoiceSelectedEvent>();
  @Input() findChoices: (searchText: string) => any[] | Promise<any[]>;
  @Input() getChoiceLabel: (choice: any) => string = (choice) => choice;
  @Input() isChoicesTranslated = false;

  private menu:
    | {
        component: ComponentRef<CustomMenuComponentComponent>;
        triggerCharacterPosition: number;
      }
    | undefined;

  constructor(
    private componentFactoryResolver: ComponentFactoryResolver,
    private viewContainerRef: ViewContainerRef,
    private injector: Injector,
    private elm: ElementRef,
    @Optional() @Inject('TranslateService') private translationService: any,
  ) {}

  @HostListener('keypress', ['$event.key'])
  onKeypress(key: string) {
    if (key === this.triggerCharacter) {
      this.showMenu();
    }
  }

  @HostListener('input', ['$event.target.value'])
  onChange(value: string) {
    if (this.menu) {
      if (value[this.menu.triggerCharacterPosition] !== this.triggerCharacter) {
        this.hideMenu();
      } else {
        const cursor = this.elm.nativeElement.selectionStart;
        if (cursor < this.menu.triggerCharacterPosition) {
          this.hideMenu();
        } else {
          const searchText = value.slice(this.menu.triggerCharacterPosition + 1, cursor);
          this.menu.component.instance.searchText = searchText;
          this.menu.component.instance.choices = [];
          this.menu.component.instance.choiceLoading = true;
          this.menu.component.instance.isChoicesTranslated = this.isChoicesTranslated;
          this.menu.component.changeDetectorRef.detectChanges();
          Promise.resolve(this.findChoices(searchText))
            .then((choices) => {
              if (this.menu) {
                this.menu.component.instance.choices = choices;
                this.menu.component.instance.choiceLoading = false;
                this.menu.component.changeDetectorRef.detectChanges();
              }
            })
            .catch((err) => {
              if (this.menu) {
                this.menu.component.instance.choiceLoading = false;
                this.menu.component.instance.choiceLoadError = err;
                this.menu.component.changeDetectorRef.detectChanges();
              }
            });
        }
      }
    }
  }

  private showMenu() {
    if (!this.menu) {
      const menuFactory = this.componentFactoryResolver.resolveComponentFactory<CustomMenuComponentComponent>(
        this.menuComponent,
      );
      this.menu = {
        component: this.viewContainerRef.createComponent(menuFactory, 0, this.injector),
        triggerCharacterPosition: this.elm.nativeElement.selectionStart,
      };
      const lineHeight = +getComputedStyle(this.elm.nativeElement).lineHeight!.replace(/px$/, '');
      const { top, left } = getCaretCoordinates(this.elm.nativeElement, this.elm.nativeElement.selectionStart);
      this.menu.component.instance.position = {
        top: top + lineHeight,
        left,
      };
      this.menu.component.changeDetectorRef.detectChanges();
      this.menu.component.instance.selectChoice.subscribe((choice) => {
        const label = this.getChoiceLabel(choice);
        const textarea: HTMLTextAreaElement = this.elm.nativeElement;
        const value: string = textarea.value;
        const startIndex = this.menu!.triggerCharacterPosition;
        const start = value.slice(0, startIndex);
        const end = value.slice(textarea.selectionStart);
        textarea.value = start + label + end;
        textarea.dispatchEvent(new Event('input'));
        this.hideMenu();
        const setCursorAt = (start + label).length;
        textarea.setSelectionRange(setCursorAt, setCursorAt);
        textarea.focus();
        this.choiceSelected.emit({
          choice,
          insertedAt: {
            start: startIndex,
            end: startIndex + label.length,
          },
        });
      });
      this.menuShown.emit();
    }
  }

  private hideMenu() {
    if (this.menu) {
      this.menu.component.destroy();
      this.menuHidden.emit();
      this.menu = undefined;
    }
  }
}
