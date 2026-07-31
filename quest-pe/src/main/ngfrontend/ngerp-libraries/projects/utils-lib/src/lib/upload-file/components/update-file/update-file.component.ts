import { Component, Inject, Input, OnInit } from '@angular/core';
import { Window } from 'window-lib';
import { ProcessInstanceServiceInterface } from '../../interfaces/process-instance-service.interface';

@Component({
  selector: 'app-update-file',
  templateUrl: './update-file.component.html',
  styleUrls: ['./update-file.component.css'],
})
export class UpdateFileComponent extends Window implements OnInit {
  @Input() oldDocument: { id: number; name: string } = { id: null, name: '' };
  recentDocuments: any[] = [];
  constructor(@Inject('ProcessInstanceService') private processInstanceService: ProcessInstanceServiceInterface) {
    super();
  }

  ngOnInit() {
    this.oldDocument.id = this.data.id;
    this.oldDocument.name = this.data.name;
  }

  cancel() {
    this.closeEvent.emit();
  }

  save() {
    this.processInstanceService
      .replaceFile(
        this.oldDocument.id,
        this.recentDocuments.map((doc) => doc.id),
      )
      .subscribe((res) => {
        this.dataChangeEvent.emit(res);
        this.closeEvent.emit();
      });
  }
}
