import { Component, Input, OnInit } from '@angular/core';
import { TemplateService } from '../../services/template/template.service';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { MergeTagsService } from '../../services/merge-tags/merge-tags.service';

@Component({
  selector: 'app-template-preview',
  templateUrl: './template-preview.component.html',
  styleUrls: ['./template-preview.component.css'],
})
export class TemplatePreviewComponent implements OnInit {
  htmlCodeSafe: SafeHtml;
  @Input() data: any;

  constructor(
    private templateService: TemplateService,
    private mergeTagsService: MergeTagsService,
    private sanitizer: DomSanitizer,
  ) {}

  ngOnInit(): void {
    console.log(this.data);
    if (this.data) {
      let htmlCode: string;
      if (this.data.contactId) {
        this.mergeTagsService
          .addMergeTags(this.data.templateId, this.data.contactId)
          .subscribe((mailBodyAfterReplacement) => {
            let html: string[] = mailBodyAfterReplacement;
            this.htmlCodeSafe = this.sanitizer.bypassSecurityTrustHtml(html[0]);
          });
      } else {
        this.templateService.getTemplate(this.data.templateId).subscribe((template) => {
          htmlCode = template.htmlData;
          console.log(htmlCode);
          this.htmlCodeSafe = this.sanitizer.bypassSecurityTrustHtml(htmlCode);
        });
      }
    }
  }
}
