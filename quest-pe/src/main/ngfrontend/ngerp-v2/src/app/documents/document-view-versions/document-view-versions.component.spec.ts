import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DocumentViewVersionsComponent } from './document-view-versions.component';

describe('DocumentViewVersionsComponent', () => {
  let component: DocumentViewVersionsComponent;
  let fixture: ComponentFixture<DocumentViewVersionsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [DocumentViewVersionsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(DocumentViewVersionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
