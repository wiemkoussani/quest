import { Component, ElementRef, ViewChild } from '@angular/core';
import { Observable } from 'rxjs';
import { ChatBubble, ReportingStateService } from './reporting-state.service';

@Component({
  selector: 'app-phase-subject',
  templateUrl: './phase-subject.component.html',
  styleUrl: './phase-subject.component.css',
})
export class PhaseSubjectComponent {
  @ViewChild('fileInput') fileInput!: ElementRef<HTMLInputElement>;

  prompt: string = '';
  attachedFile: File | null = null;
  readonly generating$: Observable<boolean>;
  readonly chat$: Observable<ChatBubble[]>;

  constructor(private readonly state: ReportingStateService) {
    this.generating$ = state.generating$;
    this.chat$ = state.chat$;
  }

  trackBubble = (_: number, b: ChatBubble) => b.id;

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    this.attachedFile = input.files?.[0] ?? null;
  }

  removeFile(): void {
    this.attachedFile = null;
    if (this.fileInput?.nativeElement) {
      this.fileInput.nativeElement.value = '';
    }
  }

  send(): void {
    const text = this.prompt.trim();
    if (!text) return;

    if (this.attachedFile) {
      this.state.submitPromptWithTemplate(text, this.attachedFile);
    } else {
      this.state.submitPrompt(text);
    }

    this.prompt = '';
    this.attachedFile = null;
    if (this.fileInput?.nativeElement) {
      this.fileInput.nativeElement.value = '';
    }
  }

  applySuggestion(suggestion: string): void {
    const current = this.prompt.trim();
    this.prompt = current ? `${current} ${suggestion}`.replace(/\s+/g, ' ').trim() : suggestion;
  }
}
