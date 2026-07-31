import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { SignatureListComponent } from './signature-list.component';

describe('SignatureListComponent', () => {
  let component: SignatureListComponent;
  let fixture: ComponentFixture<SignatureListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SignatureListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SignatureListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
