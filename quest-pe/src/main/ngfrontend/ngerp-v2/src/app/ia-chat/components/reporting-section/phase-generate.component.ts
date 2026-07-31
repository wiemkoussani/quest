import { ChangeDetectorRef, Component, NgZone, OnInit, OnDestroy, AfterViewChecked, ViewChild, ElementRef } from '@angular/core';
import { Subscription } from 'rxjs';
import { DomSanitizer, SafeHtml } from '@angular/platform-browser';
import { ReportingStateService } from './reporting-state.service';
import { ChatBubble } from './reporting-state.service';
import {
  AiReportingService,
  FillTemplateResponse,
  MarkTemplateResponse,
  TemplateMark,
} from '../../services/ai-reporting.service';

export interface ProgressItem {
  title: string;
  subsections: string[];
  status: 'pending' | 'generating' | 'done';
}

/**
 * A mark in the editable outline; {@link removed} excludes it from the fill,
 * {@link n} is its 1-based pin number shared between the list row and the slide pin.
 */
export interface EditableMark extends TemplateMark {
  removed: boolean;
  n: number;
}

/** Marks grouped under their slide + section title, in document order. */
export interface MarkGroup {
  group: string;
  marks: EditableMark[];
}

/** One faithfully-rendered slide image plus the mark pins that sit on it. */
export interface SlideView {
  index: number;
  image: string;
  pins: EditableMark[];
}

@Component({
  selector: 'app-phase-generate',
  templateUrl: './phase-generate.component.html',
  styleUrl: './phase-generate.component.css',
})
export class PhaseGenerateComponent implements OnInit, OnDestroy, AfterViewChecked {
  @ViewChild('reportFrame') reportFrame!: ElementRef<HTMLIFrameElement>;
  @ViewChild('reportChatBubbles') reportChatBubbles?: ElementRef;

  rawHtmlContent: string = '';
  safeHtmlContent: SafeHtml | null = null;
  isGenerating = false;
  isExporting = false;
  showExportModal = false;
  exportFormat: 'pdf' | 'word' | 'pptx' | null = null;
  error: string | null = null;
  progressItems: ProgressItem[] = [];

  // History persistence: id of the saved report backing this view (from auto-save on generation or
  // from a report reopened from history), and the state of the manual "Save" action.
  savedReportId: number | null = null;
  isSaving = false;
  justSaved = false;

  chatBubbles: ChatBubble[] = [];
  isEditing = false;
  editPrompt = '';

  // Template-fill mode: the user verifies marks on the faithfully-rendered slides → submit → filled.
  marked: MarkTemplateResponse | null = null;
  markGroups: MarkGroup[] = [];
  orderedMarks: EditableMark[] = [];
  slideViews: SlideView[] = [];
  hasSlides = false;
  selectedMark: EditableMark | null = null;
  readonly markTypes = ['DATE', 'VALUE', 'CURRENCY', 'PROSE', 'LIST'];
  filledResult: FillTemplateResponse | null = null;
  isFilling = false;
  safeSlidesHtml: SafeHtml | null = null;
  private filledViewSub?: Subscription;

  // Split-screen chat on the filled result: the user asks for edits in plain language and the
  // backend re-fills only the affected boxes. lastFilledMarks carries each box's resolved value
  // (cachedValue) so an edit regenerates only what it touches.
  @ViewChild('templateChatBubbles') templateChatBubbles?: ElementRef;
  templateChat: ChatBubble[] = [];
  templateChatPrompt = '';
  isTemplateEditing = false;
  private lastFilledMarks: EditableMark[] = [];

  constructor(
    private reportingState: ReportingStateService,
    private aiReportingService: AiReportingService,
    private sanitizer: DomSanitizer,
    private ngZone: NgZone,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (this.reportingState.isTemplateMode) {
      this.showMarkedTemplate();
      // When "Previous" steps the sub-view back from the filled result to the mark review, the
      // shared flag flips to false — drop the filled result so the editable marks show again.
      this.filledViewSub = this.reportingState.templateFilledView$.subscribe((filled) => {
        if (!filled && this.filledResult) {
          this.filledResult = null;
          this.cdr.detectChanges();
        }
      });
    } else if (this.reportingState.loadedReportHtml) {
      this.showSavedReport(this.reportingState.loadedReportHtml);
    } else {
      this.generateReport();
    }
  }

  /** Reopened from history: show the stored html directly in the editable preview (no regeneration). */
  private showSavedReport(html: string): void {
    this.isGenerating = false;
    this.rawHtmlContent = html;
    this.safeHtmlContent = this.sanitizer.bypassSecurityTrustHtml(html);
    this.savedReportId = this.reportingState.openedReportId;
  }

  ngOnDestroy(): void {
    this.filledViewSub?.unsubscribe();
  }

  get isTemplateMode(): boolean {
    return this.reportingState.isTemplateMode;
  }

  ngAfterViewChecked(): void {
    const chat = this.reportChatBubbles?.nativeElement ?? this.templateChatBubbles?.nativeElement;
    if (chat) {
      setTimeout(() => { chat.scrollTop = chat.scrollHeight; }, 0);
    }
  }

  sendReportEdit(): void {
    const text = this.editPrompt.trim();
    if (!text || this.isEditing) return;

    const id = () => Math.random().toString(36).slice(2, 10);
    this.chatBubbles = [...this.chatBubbles, { id: id(), role: 'user', text }];
    this.editPrompt = '';
    this.isEditing = true;
    this.cdr.detectChanges();

    const currentHtml = this.getEditedHtml();

    this.aiReportingService.editReport({ prompt: text, currentHtml }).subscribe({
      next: (resp) => {
        this.ngZone.run(() => {
          this.isEditing = false;
          if (resp.kind === 'HTML' && resp.html) {
            this.rawHtmlContent = resp.html;
            this.safeHtmlContent = this.sanitizer.bypassSecurityTrustHtml(resp.html);
            this.chatBubbles = [...this.chatBubbles, {
              id: id(), role: 'assistant',
              text: 'Done! I\'ve updated the report based on your request.',
            }];
          } else {
            this.chatBubbles = [...this.chatBubbles, {
              id: id(), role: 'assistant',
              text: resp.message || 'I couldn\'t apply that change. Please try rephrasing.',
            }];
          }
          this.cdr.detectChanges();
        });
      },
      error: (err) => {
        this.ngZone.run(() => {
          this.isEditing = false;
          this.chatBubbles = [...this.chatBubbles, {
            id: Math.random().toString(36).slice(2, 10), role: 'assistant',
            text: err?.error?.message || 'Something went wrong. Please try again.',
          }];
          this.cdr.detectChanges();
        });
      },
    });
  }

  generateReport(): void {
    this.isGenerating = true;
    this.error = null;

    const draft = this.reportingState.draft;

    this.progressItems = draft.outline.map((s) => ({
      title: s.title,
      subsections: s.subsections.map((sub) => sub.title),
      status: 'pending' as const,
    }));

    const request = {
      outline: {
        title: draft.reportTitle || 'Report',
        sections: draft.outline.map((s) => ({
          title: s.title,
          agentName: s.agentName || '',
          focus: s.focus || '',
          subsections: s.subsections.map((sub) => sub.title),
        })),
      },
      templateId: draft.templateId || 'corporate',
      reportTitle: draft.reportTitle || 'Report',
      subject: draft.prompt || '',
    };

    this.aiReportingService.generateReportStream(
      request,
      (current, _total, _title) => {
        this.ngZone.run(() => {
          this.progressItems = this.progressItems.map((item, index) => {
            if (index === current - 2) return { ...item, status: 'done' as const };
            if (index === current - 1) return { ...item, status: 'generating' as const };
            return item;
          });
          this.cdr.detectChanges();
        });
      },
      (html) => {
        this.ngZone.run(() => {
          this.progressItems = this.progressItems.map((item) => ({ ...item, status: 'done' as const }));
          this.cdr.detectChanges();
          setTimeout(() => {
            this.ngZone.run(() => {
              this.isGenerating = false;
              this.rawHtmlContent = html;
              this.safeHtmlContent = this.sanitizer.bypassSecurityTrustHtml(html);
              this.cdr.detectChanges();
            });
          }, 700);
        });
      },
      (message) => {
        this.ngZone.run(() => {
          this.isGenerating = false;
          this.error = message || 'Failed to generate report. Please try again.';
          this.cdr.detectChanges();
        });
      },
      (reportId) => {
        // The backend auto-saved this freshly generated report; keep its id so a later Save
        // overwrites the same record instead of creating a duplicate.
        this.ngZone.run(() => {
          this.savedReportId = reportId;
          this.reportingState.setOpenedReportId(reportId);
        });
      }
    );
  }

  /** Persist the current (possibly edited) report html back to the user's history on demand. */
  saveReport(): void {
    if (this.isSaving) return;
    this.isSaving = true;
    this.justSaved = false;

    const body = {
      title: this.reportingState.draft.reportTitle || 'Report',
      subject: this.reportingState.draft.prompt || null,
      templateId: this.reportingState.draft.templateId,
      html: this.getEditedHtml(),
    };

    const request$ = this.savedReportId
      ? this.aiReportingService.updateReport(this.savedReportId, body)
      : this.aiReportingService.saveReport(body);

    request$.subscribe({
      next: (saved) => {
        this.ngZone.run(() => {
          this.savedReportId = saved.id;
          this.reportingState.setOpenedReportId(saved.id);
          this.isSaving = false;
          this.justSaved = true;
          this.cdr.detectChanges();
          setTimeout(() => this.ngZone.run(() => { this.justSaved = false; this.cdr.detectChanges(); }), 2000);
        });
      },
      error: (err) => {
        this.ngZone.run(() => {
          this.isSaving = false;
          this.error = err?.error?.message || 'Failed to save the report. Please try again.';
          this.cdr.detectChanges();
        });
      },
    });
  }

  onFrameLoad(): void {
    // Template-fill previews are read-only — only the from-scratch HTML report is click-to-edit.
    if (this.isTemplateMode) return;
    const iframe = this.reportFrame?.nativeElement;
    if (iframe?.contentDocument) {
      iframe.contentDocument.designMode = 'on';
    }
  }

  /**
   * Stage A — show the auto-marked template. When the backend rendered the slides, the user
   * sees the real document with each mark pinned in place beside the editable list; otherwise
   * the list alone is shown (the pins fall back gracefully).
   */
  showMarkedTemplate(): void {
    this.marked = this.reportingState.markResult;
    if (!this.marked) {
      this.error = 'No marked template found. Please go back and upload the template again.';
      return;
    }
    this.markGroups = this.buildGroups(this.marked.marks || []);
    this.buildSlideViews(this.marked.slideImages || []);
  }

  /**
   * Groups marks under their slide + section title (preserving document order) and assigns each
   * a stable 1-based number {@link EditableMark.n}, shared by its list row and its slide pin. The
   * created instances are reused in {@link slideViews}, so editing/removing in either view stays
   * in sync.
   */
  private buildGroups(marks: TemplateMark[]): MarkGroup[] {
    const order: string[] = [];
    const byGroup = new Map<string, EditableMark[]>();
    this.orderedMarks = [];
    marks.forEach((m, i) => {
      const em: EditableMark = { ...m, removed: false, n: i + 1 };
      this.orderedMarks.push(em);
      const g = m.group || 'Marks';
      if (!byGroup.has(g)) {
        byGroup.set(g, []);
        order.push(g);
      }
      byGroup.get(g)!.push(em);
    });
    return order.map((g) => ({ group: g, marks: byGroup.get(g)! }));
  }

  /** Pairs each rendered slide image with the (same) mark instances whose box sits on it. */
  private buildSlideViews(images: string[]): void {
    this.slideViews = images.map((image, index) => ({
      index,
      image,
      pins: this.orderedMarks.filter((m) => m.box != null && m.box.slide === index),
    }));
    this.hasSlides = this.slideViews.length > 0;
  }

  /** Highlights a mark in both views and scrolls its counterpart into view. */
  selectMark(mark: EditableMark, source: 'pin' | 'row'): void {
    this.selectedMark = mark;
    const targetId = source === 'pin' ? 'mark-row-' + mark.n : 'mark-pin-' + mark.n;
    setTimeout(() => {
      document.getElementById(targetId)?.scrollIntoView({ behavior: 'smooth', block: 'center' });
    }, 0);
  }

  /** Excludes a mark from (or restores it to) the fill. */
  toggleMark(mark: EditableMark): void {
    mark.removed = !mark.removed;
  }

  /** Set a section to text, pie or bar; the fill step draws the chart from grounded data by title. */
  setChartKind(mark: EditableMark, kind: string): void {
    mark.chartKind = kind ? kind : null;
    this.onMarkEdited(mark);
  }

  /**
   * A box's instruction/type/chart was changed — drop its cached value so the next fill regenerates
   * THIS box while every untouched box is reused verbatim. Called from the instruction, type and
   * chart-kind controls.
   */
  onMarkEdited(mark: EditableMark): void {
    mark.cachedValue = null;
  }

  /** Number of marks that will actually be filled. */
  get activeMarkCount(): number {
    return this.markGroups.reduce(
      (n, grp) => n + grp.marks.filter((m) => !m.removed).length,
      0,
    );
  }

  /** The verified, non-removed mark instances that will be filled, in document order. */
  private marksToFill(): EditableMark[] {
    return this.markGroups.flatMap((grp) => grp.marks).filter((m) => !m.removed && m.location);
  }

  /** Stage B — submit the verified marks to be filled with real data. */
  runFill(): void {
    const file = this.reportingState.draft.uploadedTemplate;
    if (!file || this.isFilling) return;
    const sent = this.marksToFill();
    if (sent.length === 0) {
      this.error = 'No marks to fill — every mark was removed.';
      return;
    }
    // Strip view-only fields; cachedValue rides along so unchanged boxes are reused server-side.
    const payload: TemplateMark[] = sent.map(({ removed, n, ...mark }) => ({
      ...mark,
      instruction: (mark.instruction || '').trim(),
    }));
    this.isFilling = true;
    this.error = null;
    this.cdr.detectChanges();

    this.aiReportingService.fillTemplate(file, this.reportingState.draft.prompt, payload).subscribe({
      next: (resp) => {
        this.ngZone.run(() => {
          this.isFilling = false;
          if (resp.kind === 'FILLED') {
            this.filledResult = resp;
            this.safeSlidesHtml = this.sanitizer.bypassSecurityTrustHtml(resp.slidesHtml || '');
            this.reportingState.setTemplateFilledView(true); // now showing the filled result
            // Cache each box's resolved text (aligned to what we sent) so a later re-fill regenerates
            // only the boxes the user edits next; everything else is reused verbatim.
            if (resp.markValues) {
              sent.forEach((m, i) => (m.cachedValue = resp.markValues![i]));
            }
            // Keep the filled marks (with their cached values) for the chat-edit round-trip.
            this.lastFilledMarks = sent;
          } else {
            this.error = resp.message || 'I couldn\'t fill the template. Please try again.';
          }
          this.cdr.detectChanges();
        });
      },
      error: (err) => {
        this.ngZone.run(() => {
          this.isFilling = false;
          this.error = err?.error?.message || 'Failed to fill the template. Please try again.';
          this.cdr.detectChanges();
        });
      },
    });
  }

  /**
   * Split-screen chat on the filled result. Sends the user's plain-language request plus the current
   * filled marks (each carrying its resolved value) to the edit endpoint; the backend interprets which
   * box(es) to change and re-fills only those, returning fresh slide images and a chat reply.
   */
  sendTemplateEdit(): void {
    const text = this.templateChatPrompt.trim();
    const file = this.reportingState.draft.uploadedTemplate;
    if (!text || this.isTemplateEditing || !file || this.lastFilledMarks.length === 0) return;

    const id = () => Math.random().toString(36).slice(2, 10);
    this.templateChat = [...this.templateChat, { id: id(), role: 'user', text }];
    this.templateChatPrompt = '';
    this.isTemplateEditing = true;
    this.cdr.detectChanges();

    const sent = this.lastFilledMarks;
    const payload: TemplateMark[] = sent.map(({ removed, n, ...mark }) => ({
      ...mark,
      instruction: (mark.instruction || '').trim(),
    }));

    this.aiReportingService
      .editTemplate(file, this.reportingState.draft.prompt, payload, text)
      .subscribe({
        next: (resp) => {
          this.ngZone.run(() => {
            this.isTemplateEditing = false;
            if (resp.kind === 'FILLED') {
              this.filledResult = resp;
              this.safeSlidesHtml = this.sanitizer.bypassSecurityTrustHtml(resp.slidesHtml || '');
              // Re-cache the resolved values so a follow-up edit again touches only what changes.
              if (resp.markValues) {
                sent.forEach((m, i) => (m.cachedValue = resp.markValues![i]));
              }
              this.templateChat = [...this.templateChat, {
                id: id(), role: 'assistant',
                text: resp.reply || 'Done — I\'ve updated the report.',
              }];
            } else {
              this.templateChat = [...this.templateChat, {
                id: id(), role: 'assistant',
                text: resp.message || 'I couldn\'t apply that change. Please try rephrasing.',
              }];
            }
            this.cdr.detectChanges();
          });
        },
        error: (err) => {
          this.ngZone.run(() => {
            this.isTemplateEditing = false;
            this.templateChat = [...this.templateChat, {
              id: id(), role: 'assistant',
              text: err?.error?.message || 'Something went wrong. Please try again.',
            }];
            this.cdr.detectChanges();
          });
        },
      });
  }

  downloadFilled(): void {
    if (!this.filledResult?.fileBase64) return;
    const name = this.reportingState.draft.uploadedTemplate?.name ?? 'template.pptx';
    const base = name.replace(/\.[^.]+$/, '');
    const blob = this.base64ToBlob(this.filledResult.fileBase64, this.filledResult.contentType || '');
    this.downloadFile(blob, `${base}.filled.${this.filledResult.extension || 'pptx'}`);
  }

  private base64ToBlob(base64: string, type: string): Blob {
    const binary = atob(base64);
    const buffer = new ArrayBuffer(binary.length);
    const bytes = new Uint8Array(buffer);
    for (let i = 0; i < binary.length; i++) {
      bytes[i] = binary.charCodeAt(i);
    }
    return new Blob([buffer], { type });
  }

  private getEditedHtml(): string {
    const iframe = this.reportFrame?.nativeElement;
    if (iframe?.contentDocument) {
      return iframe.contentDocument.documentElement.outerHTML;
    }
    return this.rawHtmlContent;
  }

  openExportModal(): void {
    this.showExportModal = true;
  }

  closeExportModal(): void {
    this.showExportModal = false;
    this.exportFormat = null;
  }

  exportReport(format: 'pdf' | 'word' | 'pptx'): void {
    this.isExporting = true;
    this.exportFormat = format;

    const htmlContent = this.getEditedHtml();

    if (format === 'pdf') {
      this.aiReportingService.exportToPdf(htmlContent, this.reportingState.draft.reportTitle || 'report').subscribe({
        next: (blob) => {
          this.isExporting = false;
          this.downloadFile(blob, `${this.reportingState.draft.reportTitle}.pdf`);
          this.closeExportModal();
        },
        error: (err) => {
          this.isExporting = false;
          this.error = 'Failed to export to PDF. Please try again.';
          console.error('PDF export failed', err);
        },
      });
    } else if (format === 'word') {
      this.aiReportingService.exportToWord(htmlContent, this.reportingState.draft.reportTitle || 'report').subscribe({
        next: (blob) => {
          this.isExporting = false;
          this.downloadFile(blob, `${this.reportingState.draft.reportTitle}.docx`);
          this.closeExportModal();
        },
        error: (err) => {
          this.isExporting = false;
          this.error = 'Failed to export to Word. Please try again.';
          console.error('Word export failed', err);
        },
      });
    } else if (format === 'pptx') {
      this.aiReportingService.exportToPptx(htmlContent, this.reportingState.draft.reportTitle || 'report').subscribe({
        next: (blob) => {
          this.isExporting = false;
          this.downloadFile(blob, `${this.reportingState.draft.reportTitle}.pptx`);
          this.closeExportModal();
        },
        error: (err) => {
          this.isExporting = false;
          this.error = 'Failed to export to PowerPoint. Please try again.';
          console.error('PPTX export failed', err);
        },
      });
    }
  }

  private downloadFile(blob: Blob, filename: string): void {
    const url = window.URL.createObjectURL(blob);
    const link = document.createElement('a');
    link.href = url;
    link.download = filename;
    link.click();
    window.URL.revokeObjectURL(url);
  }
}
