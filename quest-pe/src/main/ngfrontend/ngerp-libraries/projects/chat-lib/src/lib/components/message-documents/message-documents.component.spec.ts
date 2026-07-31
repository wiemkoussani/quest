import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MessageDocumentsComponent } from './message-documents.component';

describe('MessageDocumentsComponent', () => {
  let component: MessageDocumentsComponent;
  let fixture: ComponentFixture<MessageDocumentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [MessageDocumentsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(MessageDocumentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
