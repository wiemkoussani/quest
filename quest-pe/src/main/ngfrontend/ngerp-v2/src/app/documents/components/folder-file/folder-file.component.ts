import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-folder-file',
  templateUrl: './folder-file.component.html',
  styleUrls: ['./folder-file.component.css'],
})
export class FolderFileComponent {
  @Input() col: any;
  @Input() isFolder: boolean;
}
