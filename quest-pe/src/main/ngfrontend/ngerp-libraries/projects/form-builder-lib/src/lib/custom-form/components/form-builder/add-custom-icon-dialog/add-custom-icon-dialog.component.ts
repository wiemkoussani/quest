import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { FontIcons } from '../../../config/font-icons';

@Component({
  selector: 'lib-add-custom-icon-dialog',
  templateUrl: './add-custom-icon-dialog.component.html',
  styleUrls: ['./add-custom-icon-dialog.component.css'],
})
export class AddCustomIconDialogComponent implements OnInit {
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  @Input() data;

  fontIcons: FontIcons = new FontIcons();
  icons: any[] = [];
  filteredIcons: any = [];
  selectedIcon: string;
  constructor() {
    this.icons = this.fontIcons.getIcons();
    this.filteredIcons = [...this.icons];
  }

  filterIcons(searchText: string) {
    if (searchText) {
      const lowerCaseSearchText = searchText.toLowerCase();
      this.filteredIcons = this.icons.filter(
        (icon) =>
          icon.name.toLowerCase().includes(lowerCaseSearchText) ||
          (icon.filter && icon.filter.some((tag) => tag.toLowerCase().includes(lowerCaseSearchText))),
      );
    } else {
      this.filteredIcons = [...this.icons];
    }
  }
  selectIcon(icon: string) {
    this.selectedIcon = icon;
    this.dataChangeEvent.emit(this.selectedIcon);
    this.closeEvent.emit();
  }
  ngOnInit(): void {
    this.selectedIcon = this.data?.selectedIcon;
  }
}
