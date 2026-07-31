import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticePdfComponent } from './notice-pdf.component';

describe('NoticePdfComponent', () => {
  let component: NoticePdfComponent;
  let fixture: ComponentFixture<NoticePdfComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticePdfComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticePdfComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
