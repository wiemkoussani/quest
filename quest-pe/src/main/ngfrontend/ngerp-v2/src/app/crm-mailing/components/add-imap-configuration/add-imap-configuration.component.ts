import { Component, EventEmitter, Input, OnInit, Output } from '@angular/core';
import { UntypedFormBuilder, FormGroup, Validators } from '@angular/forms';
import { ImapConfig } from '../../models/ImapConfig';
import { ImapConfigService } from '../../services/imap-config/imap-config.service';

@Component({
  selector: 'app-add-imap-configuration',
  templateUrl: './add-imap-configuration.component.html',
  styleUrls: ['./add-imap-configuration.component.css'],
})
export class AddImapConfigurationComponent implements OnInit {
  editForm: FormGroup;
  @Input() data: ImapConfig;
  @Output() closeEvent = new EventEmitter();
  @Output() dataChangeEvent = new EventEmitter();
  constructor(private fb: UntypedFormBuilder, private imapConfigService: ImapConfigService) {
    this.editForm = this.fb.group({
      host: ['', Validators.required],
      port: ['', Validators.required],
      protocol: ['', Validators.required],
      domain: ['', Validators.required],
      defaultConfig: [],
    });
  }

  ngOnInit(): void {
    if (this.data) {
      this.editForm.patchValue(this.data);
    }
  }
  save() {
    if (this.editForm.valid) {
      let updateConfig: ImapConfig = this.editForm.value;
      updateConfig.id = this.data != null && this.data.id != null ? this.data.id : null;
      this.imapConfigService.saveConfig(updateConfig).subscribe((res) => {
        this.dataChangeEvent.emit();
        this.closeEvent.emit();
      });
    }
  }
}
