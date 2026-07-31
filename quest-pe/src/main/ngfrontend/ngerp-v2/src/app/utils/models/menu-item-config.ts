import { ElementRef, Renderer2 } from '@angular/core';

export class MenuItemConfig {
  constructor(
    public id: string,
    public label: string,
    public expanded: boolean,
    public visible: boolean = true,
    public disabled: boolean = false,
    public icon: string = '',
    public command?: () => void,
    public items?: MenuItemConfig[],
    public styleClass?: any,
    public order?: number,
    public visibilityKey?: string,
  ) {}

  static openMenu(menu: ElementRef) {
    const menuItem = (menu.nativeElement.getElementsByClassName('p-menuitem-link') as HTMLCollectionOf<HTMLElement>)[0];
    menuItem.classList.add('selectedMenu');
  }
}
