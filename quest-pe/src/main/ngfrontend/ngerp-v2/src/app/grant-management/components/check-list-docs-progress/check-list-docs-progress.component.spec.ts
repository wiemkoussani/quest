import { ComponentFixture, TestBed } from '@angular/core/testing';

import { CheckListDocsProgressComponent } from './check-list-docs-progress.component';

describe('CheckListDocsProgressComponent', () => {
  let component: CheckListDocsProgressComponent;
  let fixture: ComponentFixture<CheckListDocsProgressComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [CheckListDocsProgressComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(CheckListDocsProgressComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
