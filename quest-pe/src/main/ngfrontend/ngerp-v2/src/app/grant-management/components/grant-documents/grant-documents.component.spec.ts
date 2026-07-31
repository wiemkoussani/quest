import { ComponentFixture, TestBed } from '@angular/core/testing';

import { GrantDocumentsComponent } from './grant-documents.component';

describe('GrantDocumentsComponent', () => {
  let component: GrantDocumentsComponent;
  let fixture: ComponentFixture<GrantDocumentsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [GrantDocumentsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(GrantDocumentsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
