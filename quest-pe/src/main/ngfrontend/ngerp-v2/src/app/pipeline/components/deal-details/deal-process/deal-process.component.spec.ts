import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { DealProcessComponent } from './deal-process.component';

describe('DealProcessComponent', () => {
  let component: DealProcessComponent;
  let fixture: ComponentFixture<DealProcessComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DealProcessComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DealProcessComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
