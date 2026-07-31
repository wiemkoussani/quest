import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class DarkModeService {
  darkMode = false;
  bodyElement: HTMLBodyElement;
  constructor() {
    const storedDarkMode = localStorage.getItem('darkMode');
    this.darkMode = storedDarkMode === 'true';
  }
  init() {
    this.bodyElement = document.getElementsByTagName('body')[0];
    this.bodyElement.id = 'main-div';
    this.bodyElement.className = this.darkMode ? 'dark-mode' : '';
  }
  toggleDarkMode() {
    this.darkMode = !this.darkMode;
    this.bodyElement.className = this.darkMode ? 'dark-mode' : '';
    localStorage.setItem('darkMode', this.darkMode.toString());
  }
}
