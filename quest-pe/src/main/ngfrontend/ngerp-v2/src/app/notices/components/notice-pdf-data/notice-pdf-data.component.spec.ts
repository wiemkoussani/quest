import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { NoticePdfDataComponent } from './notice-pdf-data.component';

describe('NoticePdfDataComponent', () => {
  let component: NoticePdfDataComponent;
  let fixture: ComponentFixture<NoticePdfDataComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [NoticePdfDataComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NoticePdfDataComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
