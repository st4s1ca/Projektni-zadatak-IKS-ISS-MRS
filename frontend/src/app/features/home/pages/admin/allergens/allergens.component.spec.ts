import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Allergens } from './allergens.component';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

describe('Allergens', () => {
  let component: Allergens;
  let fixture: ComponentFixture<Allergens>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [Allergens],
    }).compileComponents();

    fixture = TestBed.createComponent(Allergens);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});

await TestBed.configureTestingModule({
  declarations: [Allergens],
  imports: [CommonModule, FormsModule],
}).compileComponents();