import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class LanguageService {
  private currentLang = 'en';

  constructor() {
    const savedLang = localStorage.getItem('lang');
    if (savedLang) {
      this.currentLang = savedLang;
    }
  }

  get lang(): string {
    return this.currentLang;
  }

  set lang(value: string) {
    this.currentLang = value;
    localStorage.setItem('lang', value);
  }
}
