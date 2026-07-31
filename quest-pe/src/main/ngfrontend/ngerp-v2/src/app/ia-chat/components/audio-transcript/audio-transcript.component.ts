import { AfterViewInit, Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild } from '@angular/core';
import { AiAudioTranscriptService } from '../../services/ai-audio-transcript.service';

@Component({
  selector: 'app-audio-transcript',
  templateUrl: './audio-transcript.component.html',
  styleUrl: './audio-transcript.component.css',
})
export class AudioTranscriptComponent implements AfterViewInit, OnInit {
  @Output() transcript = new EventEmitter<string>();
  @Input() language: string = null;
  @ViewChild('lordicon', { static: true }) lordIconRef!: ElementRef;
  @Input() disabled = false;

  isListening = false;
  mediaRecorder!: MediaRecorder;
  audioChunks: Blob[] = [];
  mediaStream!: MediaStream;
  showNote = false;


  constructor(private audioTranscriptService: AiAudioTranscriptService) {}

  ngOnInit() {}

  ngAfterViewInit() {}

  async startListening() {
    this.audioChunks = [];
    this.isListening = true;

    try {
      this.mediaStream = await navigator.mediaDevices.getUserMedia({ audio: true });
      this.mediaRecorder = new MediaRecorder(this.mediaStream);

      this.mediaRecorder.ondataavailable = (event) => {
        this.audioChunks.push(event.data);
      };

      this.mediaRecorder.onstop = () => {
        const audioBlob = new Blob(this.audioChunks, { type: 'audio/webm' });
        this.audioTranscriptService.transcribeAudio(audioBlob, this.language).subscribe({
          next: (text) => {
            this.transcript.emit(text);
            console.log(text);
          },
          error: (err) => console.error('Transcription failed', err),
        });

        this.isListening = false;
        this.mediaStream.getTracks().forEach((track) => track.stop());
      };

      this.mediaRecorder.start();
    } catch (err) {
      this.isListening = false;
      console.error('Microphone error', err);
    }
  }

  endListening() {
    if (this.mediaRecorder && this.mediaRecorder.state === 'recording') {
      this.mediaRecorder.stop();
    }
  }
}
