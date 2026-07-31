import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantProjectWindowComponent } from './grant-project-window.component';

describe('GrantProjectWindowComponent', () => {
  let component: GrantProjectWindowComponent;
  let fixture: ComponentFixture<GrantProjectWindowComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantProjectWindowComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantProjectWindowComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
