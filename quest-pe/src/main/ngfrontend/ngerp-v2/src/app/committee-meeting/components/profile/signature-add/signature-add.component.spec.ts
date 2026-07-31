import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { SignatureAddComponent } from './signature-add.component';

describe('SignatureAddComponent', () => {
  let component: SignatureAddComponent;
  let fixture: ComponentFixture<SignatureAddComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [SignatureAddComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SignatureAddComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
