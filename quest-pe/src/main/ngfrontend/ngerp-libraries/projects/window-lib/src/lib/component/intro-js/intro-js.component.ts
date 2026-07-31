import { Component, HostListener } from '@angular/core';
import introJs from 'intro.js';

@Component({
  selector: 'app-intro-js',
  templateUrl: './intro-js.component.html',
  styleUrls: ['./intro-js.component.css'],
})
export class IntroJsComponent {
  constructor() {}
  startIntro(tutoInfo: any): void {
    const intro = introJs();
    tutoInfo.autoStart = false;

    const filteredSdteps = tutoInfo.steps.filter((step) => {
      const selector = step.element; // Utilisez le sélecteur de l'étape
      return step.title.startsWith('Welcome') || this.elementExists(selector);
    });
    const filteredSteps = this.filterSteps(filteredSdteps);
    intro.setOptions({
      ...tutoInfo,
      steps: filteredSteps,
    });

    intro.onexit(() => {
      this.markIntroAsCompleted();
    });
    intro.start();
  }

  private filterSteps(steps: any[]): any[] {
    const isFirstTime = !this.hasIntroBeenCompleted();
    if (!isFirstTime) {
      return steps.filter((step) => step.element !== '#showworkflow');
    }
    return steps;
  }

  private hasIntroBeenCompleted(): boolean {
    return localStorage.getItem('introCompleted') === 'true';
  }
  private markIntroAsCompleted(): void {
    localStorage.setItem('introCompleted', 'true');
  }
  private elementExists(selector: string): boolean {
    const element = document.querySelector(selector);
    return element !== null;
  }
}
