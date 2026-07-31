import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantStatusComponent } from './grant-status.component';

describe('GrantStatusComponent', () => {
  let component: GrantStatusComponent;
  let fixture: ComponentFixture<GrantStatusComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantStatusComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantStatusComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
