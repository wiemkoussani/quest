import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { ExtraProcessComponent } from './extra-process.component';

describe('ExtraProcessComponent', () => {
  let component: ExtraProcessComponent;
  let fixture: ComponentFixture<ExtraProcessComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ExtraProcessComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ExtraProcessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
