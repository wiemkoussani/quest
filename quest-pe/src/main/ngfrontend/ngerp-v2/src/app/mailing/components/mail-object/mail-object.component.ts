import { Component, OnInit } from '@angular/core';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { Window } from 'window-lib';

@Component({
  selector: 'app-mail-object',
  templateUrl: './mail-object.component.html',
  styleUrls: ['./mail-object.component.css'],
})
export class MailObjectComponent extends Window implements OnInit {
  mailSubject = '';
  mailBody = '';
  mailAddress = '';
  constructor(private sanitizer: DomSanitizer) {
    super();
  }

  ngOnInit(): void {
    this.mailSubject = this.data.mailObject.mailSubject;
    this.mailBody = this.data.mailObject.mailContent;
    this.mailAddress = this.data.mailObject.mailTo;
  }
  getSanitizedHtml(): SafeHtml {
    return this.sanitizer.bypassSecurityTrustHtml(this.mailBody);
  }
}
