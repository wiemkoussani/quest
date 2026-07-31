import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
})
export class ScrollUpService {
  constructor() {}

  scrollSidebarTop(sidebarRef): void {
    setTimeout(() => {
      const host: HTMLElement =
        (sidebarRef as any)?.containerViewChild?.nativeElement ?? (sidebarRef as any)?.el?.nativeElement;

      const contentEl = host?.querySelector('.p-sidebar-content') as HTMLElement | null;
      contentEl?.scrollTo({ top: 0, behavior: 'smooth' });
    }, 0);
  }
}
