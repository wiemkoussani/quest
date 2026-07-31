import { ComponentFixture, TestBed, waitForAsync } from '@angular/core/testing';

import { AddAffinityUserComponent } from './add-affinity-user.component';

describe('AddAffinityUserComponent', () => {
  let component: AddAffinityUserComponent;
  let fixture: ComponentFixture<AddAffinityUserComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [AddAffinityUserComponent],
    }).compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AddAffinityUserComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
