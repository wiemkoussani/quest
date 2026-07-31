import { Injectable } from '@angular/core';
import introJs from 'intro.js';

@Injectable({
  providedIn: 'root',
})
export class IntroJsService {
  startIntro(tutoInfo: any, translateFn?: (key: string) => string): void {
    const intro = introJs();
    tutoInfo.autoStart = false;
    const translatedSteps = this.translateSteps(tutoInfo.steps, translateFn);
    const filteredSteps = translatedSteps.filter((step) => {
      return step.title.startsWith('Welcome') || this.elementExists(step.element);
    });
    const finalSteps = this.filterSteps(filteredSteps).map((step) => {
      if (step.element) {
        const elements = Array.from(document.querySelectorAll(step.element)) as HTMLElement[];
        const visibles = elements.filter((el) => {
          const style = getComputedStyle(el);
          return el.offsetParent !== null && style.display !== 'none' && style.visibility !== 'hidden';
        });
        let target: HTMLElement | undefined;
        // special case : fundraising dashboard
        if (step.element === '#dashboards' || step.element === '#stageWorkflow') {
          target = visibles[visibles.length - 1];
        } else {
          //this is a target selection for carousel active elements
          const activeVisible = visibles.find((el) => {
            const item = el.closest('.p-carousel-item');
            const rect = el.getBoundingClientRect();

            return item?.classList.contains('p-carousel-item-active') && rect.width > 0 && rect.height > 0;
          });
          target = activeVisible || visibles[0];
        }
        return target ? { ...step, element: target } : step;
      }
      return step;
    });
    intro.setOptions({
      ...tutoInfo,
      steps: finalSteps,
    });
    intro.onexit(() => {
      this.markIntroAsCompleted();
    });
    //skip step when not visible
    intro.onchange((targetElement) => {
      if (!targetElement) {
        intro.nextStep();
        return;
      }

      const el = targetElement as HTMLElement;

      const hidden =
        el.offsetParent === null ||
        getComputedStyle(el).display === 'none' ||
        getComputedStyle(el).visibility === 'hidden';

      if (hidden) {
        setTimeout(() => intro.nextStep(), 0);
      }
    });
    intro.start();
  }

  private translateSteps(steps: any[], translateFn?: (key: string) => string): any[] {
    if (!translateFn) return steps; // there is no translate
    return steps.map((step) => ({
      ...step,
      title: translateFn(step.titleKey || step.title),
      intro: translateFn(step.introKey || step.intro),
    }));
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
    const elements = document.querySelectorAll(selector);
    return elements.length > 0;
  }
}
