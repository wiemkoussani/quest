import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DocumentRBACConfigComponent } from './document-rbacconfig.component';

describe('DocumentRBACConfigComponent', () => {
  let component: DocumentRBACConfigComponent;
  let fixture: ComponentFixture<DocumentRBACConfigComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DocumentRBACConfigComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DocumentRBACConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
