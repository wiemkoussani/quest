import { CdkDragDrop, moveItemInArray } from '@angular/cdk/drag-drop';
import { Component, ViewChild, ElementRef, AfterViewChecked } from '@angular/core';
import { Observable } from 'rxjs';
import { ChatBubble, OutlineSection, ReportingStateService } from './reporting-state.service';

@Component({
  selector: 'app-phase-outline',
  templateUrl: './phase-outline.component.html',
  styleUrl: './phase-outline.component.css',
})
export class PhaseOutlineComponent implements AfterViewChecked {
  readonly outline$: Observable<OutlineSection[]>;
  readonly chat$: Observable<ChatBubble[]>;
  readonly generating$: Observable<boolean>;
  prompt: string = '';

  @ViewChild('chatBubbles') private chatBubbles?: ElementRef;

  constructor(private readonly state: ReportingStateService) {
    this.outline$ = state.outline$;
    this.chat$ = state.chat$;
    this.generating$ = state.generating$;
  }

  ngAfterViewChecked(): void {
    this.scrollChatToBottom();
  }

  private scrollChatToBottom(): void {
    if (this.chatBubbles?.nativeElement) {
      const el = this.chatBubbles.nativeElement;
      setTimeout(() => {
        el.scrollTop = el.scrollHeight;
      }, 0);
    }
  }

  trackSection = (_: number, s: OutlineSection) => s.id;
  trackSub = (_: number, s: { id: string }) => s.id;
  trackBubble = (_: number, b: ChatBubble) => b.id;

  sendOutlineEdit(): void {
    const text = this.prompt.trim();
    if (!text) return;
    this.state.editOutlineViaChat(text);
    this.prompt = '';
  }

  promptFromSuggestion(suggestion: string): void {
    const current = this.prompt.trim();
    this.prompt = current ? `${current} ${suggestion}`.replace(/\s+/g, ' ').trim() : suggestion;
  }

  onSectionDrop(event: CdkDragDrop<OutlineSection[]>): void {
    if (event.previousIndex === event.currentIndex) return;
    this.state.moveSection(event.previousIndex, event.currentIndex);
  }

  onSubsectionDrop(sectionId: string, event: CdkDragDrop<unknown>): void {
    if (event.previousIndex === event.currentIndex) return;
    this.state.moveSubsection(sectionId, event.previousIndex, event.currentIndex);
  }

  addSection(): void {
    this.state.addSection();
  }

  removeSection(id: string): void {
    this.state.removeSection(id);
  }

  renameSection(id: string, title: string): void {
    this.state.renameSection(id, title);
  }

  addSubsection(sectionId: string): void {
    this.state.addSubsection(sectionId);
  }

  removeSubsection(sectionId: string, subId: string): void {
    this.state.removeSubsection(sectionId, subId);
  }

  renameSubsection(sectionId: string, subId: string, title: string): void {
    this.state.renameSubsection(sectionId, subId, title);
  }

  submit(): void {
    this.state.submitOutline();
  }
}
