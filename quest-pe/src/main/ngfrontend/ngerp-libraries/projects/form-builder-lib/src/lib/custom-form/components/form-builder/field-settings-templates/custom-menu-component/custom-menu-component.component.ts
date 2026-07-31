import { Component, ElementRef, HostListener, Inject, Input, Optional, ViewChild } from '@angular/core';
import { Subject } from 'rxjs';

@Component({
  selector: 'lib-custom-menu-component',
  templateUrl: './custom-menu-component.component.html',
  styleUrls: ['./custom-menu-component.component.css'],
})
export class CustomMenuComponentComponent {
  @ViewChild('dropdownMenu') dropdownMenuElement: ElementRef<HTMLUListElement>;
  position: { top: number; left: number };
  selectChoice = new Subject();
  activeChoice: any;
  searchText: string;
  choiceLoadError: any;
  choiceLoading = false;
  isChoicesTranslated = false;
  private _choices: any[];
  trackById = (index: number, choice: any) => (typeof choice.id !== 'undefined' ? choice.id : choice);

  constructor(@Optional() @Inject('TranslateService') private translationService: any) {}

  async getTranslation(key: string): Promise<string> {
    return this.translationService.get(key).toPromise();
  }

  set choices(choices: any[]) {
    if (this.isChoicesTranslated) {
      Promise.all(choices.map((c) => this.getTranslation(c))).then((translatedChoices) => {
        this._choices = translatedChoices;
        this.updateActiveChoice(translatedChoices);
      });
    } else {
      this._choices = choices;
      this.updateActiveChoice(choices);
    }
  }

  updateActiveChoice(choices: any[]) {
    if (choices.indexOf(this.activeChoice) === -1 && choices.length > 0) {
      this.activeChoice = choices[0];
    }
  }

  get choices() {
    return this._choices;
  }

  @HostListener('document:keydown.ArrowDown', ['$event'])
  onArrowDown(event: KeyboardEvent) {
    event.preventDefault();
    const index = this.choices.indexOf(this.activeChoice);
    if (this.choices[index + 1]) {
      this.scrollToChoice(index + 1);
    }
  }

  @HostListener('document:keydown.ArrowUp', ['$event'])
  onArrowUp(event: KeyboardEvent) {
    event.preventDefault();
    const index = this.choices.indexOf(this.activeChoice);
    if (this.choices[index - 1]) {
      this.scrollToChoice(index - 1);
    }
  }

  @HostListener('document:keydown.Enter', ['$event'])
  onEnter(event: KeyboardEvent) {
    if (this.choices.indexOf(this.activeChoice) > -1) {
      event.preventDefault();
      this.selectChoice.next(this.activeChoice);
    }
  }

  private scrollToChoice(index: number) {
    this.activeChoice = this._choices[index];
    if (this.dropdownMenuElement) {
      const ulPosition = this.dropdownMenuElement.nativeElement.getBoundingClientRect();
      const li = this.dropdownMenuElement.nativeElement.children[index];
      const liPosition = li.getBoundingClientRect();
      if (liPosition.top < ulPosition.top) {
        li.scrollIntoView();
      } else if (liPosition.bottom > ulPosition.bottom) {
        li.scrollIntoView(false);
      }
    }
  }
}
