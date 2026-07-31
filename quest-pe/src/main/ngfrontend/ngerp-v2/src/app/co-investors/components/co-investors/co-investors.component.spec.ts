import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { CoInvestorsComponent } from './co-investors.component';

describe('CoInvestorsComponent', () => {
  let component: CoInvestorsComponent;
  let fixture: ComponentFixture<CoInvestorsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [CoInvestorsComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CoInvestorsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
