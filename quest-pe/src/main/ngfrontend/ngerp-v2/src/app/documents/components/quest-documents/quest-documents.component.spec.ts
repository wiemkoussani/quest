import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { QuestDocumentsComponent } from './quest-documents.component';

describe('QuestDocumentsComponent', () => {
  let component: QuestDocumentsComponent;
  let fixture: ComponentFixture<QuestDocumentsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [QuestDocumentsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(QuestDocumentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
