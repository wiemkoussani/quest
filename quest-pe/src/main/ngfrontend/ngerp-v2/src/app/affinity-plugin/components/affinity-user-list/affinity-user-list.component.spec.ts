import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AffinityUserListComponent } from './affinity-user-list.component';

describe('AffinityUserListComponent', () => {
  let component: AffinityUserListComponent;
  let fixture: ComponentFixture<AffinityUserListComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AffinityUserListComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AffinityUserListComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
