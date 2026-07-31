import { ComponentFixture, TestBed } from '@angular/core/testing';

import { AddBidirectionalRelationsComponent } from './add-bidirectional-relations.component';

describe('AddBidirectionalRelationsComponent', () => {
  let component: AddBidirectionalRelationsComponent;
  let fixture: ComponentFixture<AddBidirectionalRelationsComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [AddBidirectionalRelationsComponent],
    }).compileComponents();
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(AddBidirectionalRelationsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).to.exist;
  });
});
