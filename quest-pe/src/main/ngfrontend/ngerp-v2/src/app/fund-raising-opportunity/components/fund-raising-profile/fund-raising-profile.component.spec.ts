import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { FundRaisingProfileComponent } from './fund-raising-profile.component';

describe('FundRaisingProfileComponent', () => {
  let component: FundRaisingProfileComponent;
  let fixture: ComponentFixture<FundRaisingProfileComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [FundRaisingProfileComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FundRaisingProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
