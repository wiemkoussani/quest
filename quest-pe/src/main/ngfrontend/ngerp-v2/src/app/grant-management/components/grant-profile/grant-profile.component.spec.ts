import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantProfileComponent } from './grant-profile.component';

describe('GrantProfileComponent', () => {
  let component: GrantProfileComponent;
  let fixture: ComponentFixture<GrantProfileComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantProfileComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantProfileComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
