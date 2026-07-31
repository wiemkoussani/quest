import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AffinityProfileComponent } from './affinity-profile.component';

describe('AffinityProfileComponent', () => {
  let component: AffinityProfileComponent;
  let fixture: ComponentFixture<AffinityProfileComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AffinityProfileComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AffinityProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
