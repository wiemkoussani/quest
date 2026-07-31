import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { LoansConfigurationComponent } from './loans-configuration.component';

describe('LoansConfigurationComponent', () => {
  let component: LoansConfigurationComponent;
  let fixture: ComponentFixture<LoansConfigurationComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LoansConfigurationComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LoansConfigurationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
