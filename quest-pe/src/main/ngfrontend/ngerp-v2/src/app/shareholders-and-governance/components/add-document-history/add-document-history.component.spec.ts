import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddDocumentHistoryComponent } from './add-document-history.component';

describe('AddDocumentComponent', () => {
  let component: AddDocumentHistoryComponent;
  let fixture: ComponentFixture<AddDocumentHistoryComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddDocumentHistoryComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddDocumentHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
