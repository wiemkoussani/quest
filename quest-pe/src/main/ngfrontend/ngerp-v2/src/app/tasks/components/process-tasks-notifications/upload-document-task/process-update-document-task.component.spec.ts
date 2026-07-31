import { async, ComponentFixture, TestBed } from '@angular/core/testing';

import { ProcessUpdateDocumentTaskComponent } from './process-update-document-task.component';

describe('ProcessUpdateDocumentTaskComponent', () => {
  let component: ProcessUpdateDocumentTaskComponent;
  let fixture: ComponentFixture<ProcessUpdateDocumentTaskComponent>;

  beforeEach(async(() => {
    TestBed.configureTestingModule({
      declarations: [ProcessUpdateDocumentTaskComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProcessUpdateDocumentTaskComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
