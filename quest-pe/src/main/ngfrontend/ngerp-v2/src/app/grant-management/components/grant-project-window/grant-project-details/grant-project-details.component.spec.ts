import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantProjectDetailsComponent } from './grant-project-details.component';

describe('GrantProjectDetailsComponent', () => {
  let component: GrantProjectDetailsComponent;
  let fixture: ComponentFixture<GrantProjectDetailsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantProjectDetailsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantProjectDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
