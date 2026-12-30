import { NgTemplateOutlet } from '@angular/common';
import { Directive, Component, TemplateRef, computed, contentChild, input, linkedSignal, signal } from '@angular/core';

export interface AdminColumn<T> {
  label: string;
  value: (row: T) => string | number;
  descending?: boolean;
  searchValue?: (row: T) => string;
}

@Component({
  selector: 'app-admin-table',
  standalone: true,
  imports: [NgTemplateOutlet],
  templateUrl: './admin-table.component.html',
  styleUrl: './admin-table.component.scss',
})
export class AdminTableComponent<T extends { id: string | number }> {

  readonly rows = input.required<readonly T[]>();
  readonly columns = input.required<readonly AdminColumn<T>[]>();
  readonly label = input.required<string>();
  readonly emptyMessage = input.required<string>();
  readonly cells = contentChild.required<TemplateRef<{ $implicit: T }>>(TemplateRef);

  //broj redova u tabeli!! broj stavki
  readonly pageSize = 10;
  readonly searchQuery = signal('');

  private readonly collator = new Intl.Collator('sr-Latn', {
    numeric: true,
    sensitivity: 'accent',
  });

  readonly sort = linkedSignal(() => {
    const index = this.columns().findIndex(column => column.descending);

    return {
      index: Math.max(0, index),
      descending: index >= 0,
    };
  });


  //redosled stavki je po pretrazi, filteru pa onda paginaciji
  readonly filteredRows = computed(() => {
    const query = this.normalizeText(this.searchQuery());

    if (!query) {
      return this.rows();
    }

    return this.rows().filter(row => {
      return this.columns().some(column => {
        const value = column.searchValue ? column.searchValue(row) : column.value(row);

        return this.normalizeText(String(value ?? '')).includes(query);
      });
    });
  });

  readonly totalPages = computed(() => Math.ceil(this.filteredRows().length / this.pageSize));

  readonly page = linkedSignal<number, number>({
    source: this.totalPages,
    computation: (count, previous) => Math.max(0, Math.min(previous?.value ?? 0, count - 1)),
  });

  private readonly sortedRows = computed(() => {
    const { index, descending } = this.sort();
    const column = this.columns()[index];

    return [...this.filteredRows()].sort((left, right) => {
      const a = column.value(left);
      const b = column.value(right);

      const result = typeof a === 'number' && typeof b === 'number' ? a - b : this.collator.compare(String(a), String(b));

      return descending ? -result : result;
    });
  });

  readonly visibleRows = computed(() => {
    const start = this.page() * this.pageSize;

    return this.sortedRows().slice(start, start + this.pageSize);
  });

  onSearch(value: string): void {
    this.searchQuery.set(value);
    this.page.set(0);
  }

  clearSearch(): void {
    this.searchQuery.set('');
    this.page.set(0);
  }

  sortBy(index: number): void {
    const current = this.sort();

    this.sort.set({
      index,
      descending: current.index === index && !current.descending,
    });

    this.page.set(0);
  }

  goToPage(index: number, container: HTMLElement): void {
    if (index < 0 || index >= this.totalPages()) {
      return;
    }

    this.page.set(index);
    container.scrollIntoView({ block: 'start' });
  }

  private normalizeText(value: string): string {
    return value.trim().toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '').replace(/đ/g, 'dj');
  }
}

@Directive({
  selector: 'ng-template[adminRow]',
  standalone: true,
})
export class AdminRowDirective<T> {

  readonly adminRow = input.required<readonly T[]>();

  static ngTemplateContextGuard<T>(_directive: AdminRowDirective<T>, _context: unknown): _context is { $implicit: T } {
    return true;
  }
}