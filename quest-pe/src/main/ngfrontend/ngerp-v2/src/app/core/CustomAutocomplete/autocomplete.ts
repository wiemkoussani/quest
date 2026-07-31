import {
  NgModule,
  Component,
  ViewChild,
  ElementRef,
  AfterViewChecked,
  AfterContentInit,
  DoCheck,
  Input,
  Output,
  EventEmitter,
  ContentChildren,
  QueryList,
  TemplateRef,
  Renderer2,
  forwardRef,
  ChangeDetectorRef,
  IterableDiffers,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { trigger, state, style, transition, animate, AnimationEvent } from '@angular/animations';
import { NG_VALUE_ACCESSOR, ControlValueAccessor, FormControl, FormGroup } from '@angular/forms';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { PrimeTemplate, SharedModule } from 'primeng/api';
import { DomHandler } from 'primeng/dom';
import { ObjectUtils } from 'primeng/utils';
import { DialogModule } from 'primeng/dialog';
import { FeatureToggleService } from 'src/app/utils/services/feature-toggle.service';

export const AUTOCOMPLETE_VALUE_ACCESSOR: any = {
  provide: NG_VALUE_ACCESSOR,
  useExisting: forwardRef(() => CustomAutoComplete),
  multi: true,
};

@Component({
  selector: 'custom-autoComplete',
  templateUrl: './autocomplete.html',
  animations: [
    trigger('overlayAnimation', [
      state(
        'void',
        style({
          transform: 'translateY(5%)',
          opacity: 0,
        }),
      ),
      state(
        'visible',
        style({
          transform: 'translateY(0)',
          opacity: 1,
        }),
      ),
      transition('void => visible', animate('225ms ease-out')),
      transition('visible => void', animate('195ms ease-in')),
    ]),
  ],
  host: {
    '[class.ui-inputwrapper-filled]': 'filled',
    '[class.ui-inputwrapper-focus]': 'focus && !disabled',
  },
  styleUrls: ['./autocomplete.css'],
  providers: [DomHandler, ObjectUtils, AUTOCOMPLETE_VALUE_ACCESSOR],
})
export class CustomAutoComplete implements AfterViewChecked, AfterContentInit, DoCheck, ControlValueAccessor {
  display: boolean = false;

  @Input() minLength: number = 1;

  @Input() delay: number = 200;

  @Input() style: any;

  @Input() styleClass: string;

  @Input() inputStyle: any;

  @Input() inputId: string;

  @Input() inputStyleClass: string;

  @Input() placeholder: string;

  @Input() readonly: boolean;

  @Input() disabled: boolean;

  @Input() maxlength: number;

  @Input() required: boolean;

  @Input() size: number;

  @Input() appendTo: any;

  @Input() autoHighlight: boolean;

  @Input() forceSelection: boolean;

  @Input() type: string = 'text';

  @Input() autoZIndex: boolean = true;

  @Input() baseZIndex: number = 0;

  @Output() completeMethod: EventEmitter<any> = new EventEmitter();

  @Output() completeMethod2: EventEmitter<any> = new EventEmitter();

  @Output() selectMethod: EventEmitter<any> = new EventEmitter();

  @Output() viewAllMethod: EventEmitter<any> = new EventEmitter();

  @Output() onSelect: EventEmitter<any> = new EventEmitter();

  @Output() onUnselect: EventEmitter<any> = new EventEmitter();

  @Output() onFocus: EventEmitter<any> = new EventEmitter();

  @Output() onBlur: EventEmitter<any> = new EventEmitter();

  @Output() onDropdownClick: EventEmitter<any> = new EventEmitter();

  @Output() onClear: EventEmitter<any> = new EventEmitter();

  @Output() onKeyUp: EventEmitter<any> = new EventEmitter();

  @Input() field: string;

  @Input() scrollHeight: string = '200px';

  @Input() dropdown: boolean;

  @Input() dropdownMode: string = 'blank';

  @Input() multiple: boolean;

  @Input() tabindex: number;

  @Input() dataKey: string;

  @Input() emptyMessage: string;

  @Input() immutable: boolean = true;

  @ViewChild('in', { static: false }) inputEL: ElementRef;

  @ViewChild('multiIn', { static: false }) multiInputEL: ElementRef;

  @ViewChild('multiContainer', { static: false }) multiContainerEL: ElementRef;

  @ViewChild('ddBtn', { static: false }) dropdownButton: ElementRef;

  @ContentChildren(PrimeTemplate) templates: QueryList<any>;

  overlay: HTMLDivElement;

  itemTemplate: TemplateRef<any>;

  selectedItemTemplate: TemplateRef<any>;

  value: any;

  _suggestions: any[];

  _contactSuggestions: any[];
  _investorSuggestions: any[];
  _fundSuggestions: any[];
  _fundRaisingSuggestions: any[];
  _dealSuggestions: any[];
  _otherCompanySuggestions: any[];
  _spvSuggestions: any[];
  _companySuggestions: any[];

  _suggestions3: any[];

  onModelChange: Function = () => {};

  onModelTouched: Function = () => {};

  timeout: any;

  overlayVisible: boolean = false;

  documentClickListener: any;

  suggestionsUpdated: boolean;

  highlightOption: any;

  contactHighlightOption: any;

  investorHighlightOption: any;

  fundHighlightOption: any;

  fundRaisingHighlightOption: any;

  dealHighlightOption: any;

  companyHighlightOption: any;

  otherCompanyHighlightOption: any;

  spvHighlightOption: any;

  highlightOptionChanged: boolean;

  focus: boolean = false;

  filled: boolean;

  inputClick: boolean;

  inputKeyDown: boolean;

  noResults: boolean;

  differ: any;

  inputFieldValue: string = null;

  loading: boolean;

  constructor(
    public el: ElementRef,
    public renderer: Renderer2,
    public cd: ChangeDetectorRef,
    public differs: IterableDiffers,
    public featureToggleService: FeatureToggleService,
  ) {
    this.differ = differs.find([]).create(null);
  }

  @Input()
  get suggestions(): any[] {
    return this._suggestions;
  }

  set suggestions(val: any[]) {
    this._suggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get contactSuggestions(): any[] {
    return this._contactSuggestions;
  }

  set contactSuggestions(val: any[]) {
    this._contactSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get investorSuggestions(): any[] {
    return this._investorSuggestions;
  }

  set investorSuggestions(val: any[]) {
    this._investorSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get fundSuggestions(): any[] {
    return this._fundSuggestions;
  }

  set fundSuggestions(val: any[]) {
    this._fundSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get fundRaisingSuggestions(): any[] {
    return this._fundRaisingSuggestions;
  }

  set fundRaisingSuggestions(val: any[]) {
    this._fundRaisingSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get dealSuggestions(): any[] {
    return this._dealSuggestions;
  }

  set dealSuggestions(val: any[]) {
    this._dealSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }
  @Input() get otherCompanySuggestions(): any[] {
    return this._otherCompanySuggestions;
  }

  set otherCompanySuggestions(val: any[]) {
    this._otherCompanySuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get spvSuggestions(): any[] {
    return this._spvSuggestions;
  }

  set spvSuggestions(val: any[]) {
    this._spvSuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get companySuggestions(): any[] {
    return this._companySuggestions;
  }

  set companySuggestions(val: any[]) {
    this._companySuggestions = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  @Input() get suggestions3(): any[] {
    return this._suggestions3;
  }

  set suggestions3(val: any[]) {
    this._suggestions3 = val;

    if (this.immutable) {
      this.handleSuggestionsChange();
    }
  }

  showDialog() {
    this.display = true;
  }

  ngDoCheck() {
    if (!this.immutable) {
      let changes = this.differ.diff(this.suggestions);
      console.log(changes);
      if (changes) {
        this.handleSuggestionsChange();
      }
    }
  }

  ngAfterViewChecked() {
    //Use timeouts as since Angular 4.2, AfterViewChecked is broken and not called after panel is updated
    if (this.suggestionsUpdated && this.overlay && this.overlay.offsetParent) {
      setTimeout(() => this.alignOverlay(), 1);
      this.suggestionsUpdated = false;
    }

    if (this.highlightOptionChanged) {
      setTimeout(() => {
        let listItem = DomHandler.findSingle(this.overlay, 'li.ui-state-highlight');
        if (listItem) {
          DomHandler.scrollInView(this.overlay, listItem);
        }
      }, 1);
      this.highlightOptionChanged = false;
    }
  }

  handleSuggestionsChange() {
    if (this._suggestions != null && this.loading) {
      this.highlightOption = null;
      if (this._suggestions.length) {
        this.noResults = false;
        this.show();
        this.suggestionsUpdated = true;

        if (this.autoHighlight) {
          this.highlightOption = this._suggestions[0];
        }
      } else {
        this.noResults = true;

        if (this.emptyMessage) {
          this.show();
          this.suggestionsUpdated = true;
        } else {
          this.hide();
        }
      }

      this.loading = false;
    }
  }

  ngAfterContentInit() {
    this.templates.forEach((item) => {
      switch (item.getType()) {
        case 'item':
          this.itemTemplate = item.template;
          break;

        case 'selectedItem':
          this.selectedItemTemplate = item.template;
          break;

        default:
          this.itemTemplate = item.template;
          break;
      }
    });
  }

  writeValue(value: any): void {
    this.value = value;
    this.filled = this.value && this.value != '';
    this.updateInputField();
  }

  registerOnChange(fn: Function): void {
    this.onModelChange = fn;
  }

  registerOnTouched(fn: Function): void {
    this.onModelTouched = fn;
  }

  setDisabledState(val: boolean): void {
    this.disabled = val;
  }

  onInput(event: Event) {
    if (!this.inputKeyDown) {
      return;
    }

    if (this.timeout) {
      clearTimeout(this.timeout);
    }

    let value = (<HTMLInputElement>event.target).value;
    if (!this.multiple && !this.forceSelection) {
      this.onModelChange(value);
    }

    if (value.length < 2) {
      this.hide();
      this.onClear.emit(event);
    }

    if (value.length >= this.minLength) {
      this.timeout = setTimeout(() => {
        this.search(event, value);
      }, this.delay);
    } else {
      this.suggestions = null;
      this.hide();
    }
    this.updateFilledState();
    this.inputKeyDown = false;
  }

  onInputClick(event: MouseEvent) {
    if (this.documentClickListener) {
      this.inputClick = true;
    }
  }

  search(event: any, query: string) {
    //stop when query is less than 2characters or undefined or null
    if (query === undefined || query === null || query.length < 2) {
      return;
    }

    this.loading = true;

    this.completeMethod.emit({
      originalEvent: event,
      query,
    });
  }

  handleSelectItem(option) {
    this.selectMethod.emit(option);
    this.overlayVisible = false;
  }

  viewAll() {
    this.viewAllMethod.emit(this.inputEL.nativeElement.value);
    this.overlayVisible = false;
  }

  selectItem(option: any, focus: boolean = true) {
    if (this.multiple) {
      this.multiInputEL.nativeElement.value = '';
      this.value = this.value || [];
      if (!this.isSelected(option)) {
        this.value = [...this.value, option];
        this.onModelChange(this.value);
      }
    } else {
      this.inputEL.nativeElement.value = this.field ? ObjectUtils.resolveFieldData(option, this.field) || '' : option;
      this.value = option;
      this.onModelChange(this.value);
    }

    this.onSelect.emit(option);
    this.updateFilledState();

    if (focus) {
      this.focusInput();
    }
  }

  show() {
    if (this.multiInputEL || this.inputEL) {
      let hasFocus = this.multiple
        ? document.activeElement == this.multiInputEL.nativeElement
        : document.activeElement == this.inputEL.nativeElement;

      if (!this.overlayVisible && hasFocus) {
        this.timeout = setTimeout(() => {
          this.overlayVisible = true;
        }, 1000);
      }
    }
  }

  onOverlayAnimationStart(event: AnimationEvent) {
    switch (event.toState) {
      case 'visible':
        this.overlay = event.element;
        this.appendOverlay();
        if (this.autoZIndex) {
          this.overlay.style.zIndex = String(this.baseZIndex + ++DomHandler.zindex);
        }
        this.alignOverlay();
        this.bindDocumentClickListener();
        break;

      case 'void':
        this.onOverlayHide();
        break;
    }
  }

  onOverlayAnimationDone(event: AnimationEvent) {
    if (event.toState === 'void') {
      this._suggestions = null;
    }
  }

  appendOverlay() {
    if (this.appendTo) {
      if (this.appendTo === 'body') document.body.appendChild(this.overlay);
      else DomHandler.appendChild(this.overlay, this.appendTo);

      this.overlay.style.minWidth = `${DomHandler.getWidth(this.el.nativeElement.children[0])}px`;
    }
  }

  restoreOverlayAppend() {
    if (this.overlay && this.appendTo) {
      this.el.nativeElement.appendChild(this.overlay);
    }
  }

  alignOverlay() {
    if (this.appendTo)
      DomHandler.absolutePosition(
        this.overlay,
        this.multiple ? this.multiContainerEL.nativeElement : this.inputEL.nativeElement,
      );
    else
      DomHandler.relativePosition(
        this.overlay,
        this.multiple ? this.multiContainerEL.nativeElement : this.inputEL.nativeElement,
      );
  }

  hide() {
    this.overlayVisible = false;
  }

  handleDropdownClick(event) {
    this.focusInput();
    let queryValue = this.multiple ? this.multiInputEL.nativeElement.value : this.inputEL.nativeElement.value;

    if (this.dropdownMode === 'blank') this.search(event, '');
    else if (this.dropdownMode === 'current') this.search(event, queryValue);

    this.onDropdownClick.emit({
      originalEvent: event,
      query: queryValue,
    });
  }

  handleButtonClick(event) {
    this.completeMethod2.emit({
      originalEvent: event,
    });
  }

  focusInput() {
    if (this.multiple) this.multiInputEL.nativeElement.focus();
    else this.inputEL.nativeElement.focus();
  }

  removeItem(item: any) {
    let itemIndex = DomHandler.index(item);
    let removedValue = this.value[itemIndex];
    this.value = this.value.filter((val, i) => i != itemIndex);
    this.onModelChange(this.value);
    this.updateFilledState();
    this.onUnselect.emit(removedValue);
  }

  onKeydown(event) {
    if (this.overlayVisible) {
      let highlightItemIndex = this.findOptionIndex(this.highlightOption);

      switch (event.which) {
        //down
        case 40:
          if (highlightItemIndex != -1) {
            var nextItemIndex = highlightItemIndex + 1;
            if (nextItemIndex != this.suggestions.length) {
              this.highlightOption = this.suggestions[nextItemIndex];
              this.highlightOptionChanged = true;
            }
          } else {
            this.highlightOption = this.suggestions[0];
          }

          event.preventDefault();
          break;

        //up
        case 38:
          if (highlightItemIndex > 0) {
            let prevItemIndex = highlightItemIndex - 1;
            this.highlightOption = this.suggestions[prevItemIndex];
            this.highlightOptionChanged = true;
          }

          event.preventDefault();
          break;

        //enter
        case 13:
          if (this.highlightOption) {
            this.selectItem(this.highlightOption);
            this.hide();
          }
          event.preventDefault();
          break;

        //escape
        case 27:
          this.hide();
          event.preventDefault();
          break;

        //tab
        case 9:
          if (this.highlightOption) {
            this.selectItem(this.highlightOption);
          }
          this.hide();
          break;
      }
    } else {
      if (event.which === 40 && this.suggestions) {
        this.search(event, event.target.value);
      }
    }

    if (this.multiple) {
      switch (event.which) {
        //backspace
        case 8:
          if (this.value && this.value.length && !this.multiInputEL.nativeElement.value) {
            this.value = [...this.value];
            const removedValue = this.value.pop();
            this.onModelChange(this.value);
            this.updateFilledState();
            this.onUnselect.emit(removedValue);
          }
          break;
      }
    }

    this.inputKeyDown = true;
  }

  onKeyup(event) {
    //stop when query is less than 2characters or undefined or null
    if (event.target.value === undefined || event.target.value === null || event.target.value.length < 2) {
      return;
    }
    this.onKeyUp.emit(event);
  }

  onInputFocus(event) {
    this.focus = true;
    this.onFocus.emit(event);
  }

  onInputBlur(event) {
    this.focus = false;
    this.onModelTouched();
    this.onBlur.emit(event);
  }

  onInputChange(event) {
    if (this.forceSelection && this.suggestions) {
      let valid = false;
      let inputValue = event.target.value.trim();

      if (this.suggestions) {
        for (let suggestion of this.suggestions) {
          let itemValue = this.field ? ObjectUtils.resolveFieldData(suggestion, this.field) : suggestion;
          if (itemValue && inputValue === itemValue.trim()) {
            valid = true;
            this.selectItem(suggestion, false);
            break;
          }
        }
      }

      if (!valid) {
        if (this.multiple) {
          this.multiInputEL.nativeElement.value = '';
        } else {
          this.value = null;
          this.inputEL.nativeElement.value = '';
        }

        this.onClear.emit(event);
        this.onModelChange(this.value);
      }
    }
  }

  onInputPaste(event: ClipboardEvent) {
    this.onKeydown(event);
  }

  isSelected(val: any): boolean {
    let selected: boolean = false;
    if (this.value && this.value.length) {
      for (let i = 0; i < this.value.length; i++) {
        if (ObjectUtils.equals(this.value[i], val, this.dataKey)) {
          selected = true;
          break;
        }
      }
    }
    return selected;
  }

  findOptionIndex(option): number {
    let index: number = -1;
    if (this.suggestions) {
      for (let i = 0; i < this.suggestions.length; i++) {
        if (ObjectUtils.equals(option, this.suggestions[i])) {
          index = i;
          break;
        }
      }
    }

    return index;
  }

  updateFilledState() {
    if (this.multiple)
      this.filled =
        (this.value && this.value.length) ||
        (this.multiInputEL && this.multiInputEL.nativeElement && this.multiInputEL.nativeElement.value != '');
    else
      this.filled =
        (this.inputFieldValue && this.inputFieldValue != '') ||
        (this.inputEL && this.inputEL.nativeElement && this.inputEL.nativeElement.value != '');
  }

  updateInputField() {
    let formattedValue = this.value
      ? this.field
        ? ObjectUtils.resolveFieldData(this.value, this.field) || ''
        : this.value
      : '';
    this.inputFieldValue = formattedValue;

    if (this.inputEL && this.inputEL.nativeElement) {
      this.inputEL.nativeElement.value = formattedValue;
    }

    this.updateFilledState();
  }

  bindDocumentClickListener() {
    if (!this.documentClickListener) {
      this.documentClickListener = this.renderer.listen('document', 'click', (event) => {
        if (event.which === 3) {
          return;
        }

        if (!this.inputClick && !this.isDropdownClick(event)) {
          this.hide();
        }

        this.inputClick = false;
        this.cd.markForCheck();
      });
    }
  }

  isDropdownClick(event) {
    if (this.dropdown) {
      let target = event.target;
      return target === this.dropdownButton.nativeElement || target.parentNode === this.dropdownButton.nativeElement;
    }

    return false;
  }

  unbindDocumentClickListener() {
    if (this.documentClickListener) {
      this.documentClickListener();
      this.documentClickListener = null;
    }
  }

  onOverlayHide() {
    this.unbindDocumentClickListener();
    this.overlay = null;
  }

  ngOnDestroy() {
    this.restoreOverlayAppend();
    this.onOverlayHide();
  }
}

@NgModule({
  imports: [CommonModule, InputTextModule, ButtonModule, SharedModule, DialogModule],
  exports: [SharedModule, CustomAutoComplete],
  declarations: [CustomAutoComplete],
})
export class CustomAutoCompleteModule {}
