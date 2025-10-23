import { Component, OnInit, inject } from '@angular/core';
import { CommonModule, CurrencyPipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';
import { NeedsService } from '../../services/needs.service';
import { ProgressService } from '../../services/progress.service';
import { AuthService } from '../../services/auth.service';
import { Need } from '../../models/needs';
import { Observable } from 'rxjs';

@Component({
  selector: 'app-needs',
  standalone: true,
  // Standalone component: declare required Angular features here instead of an NgModule
  imports: [CommonModule, FormsModule, RouterModule, CurrencyPipe],
  templateUrl: './needs.component.html',
  styleUrls: ['./needs.component.css']
})
export class NeedsComponent implements OnInit {
  // --- Component state ---

  /** Full list of needs rendered in the UI. */
  needs: Need[] = [];

  /** The currently selected need (e.g., for detail pane). */
  selected?: Need;

  /** Model for the "add new need" input text box. */
  draftName = '';

  // --- Auth / Roles ---

  /** Inject AuthService using the new `inject()` API (constructor-free DI). */
  private auth = inject(AuthService);

  /**
   * Emits whether the current user is an admin/manager.
   * Used by the template (via `async` pipe) to gate admin-only actions (add/delete).
   */
  isAdmin$: Observable<boolean> = this.auth.isManager$;

  // --- Services ---

  constructor(
    private needsService: NeedsService, // CRUD for needs
    private progress: ProgressService,  // tiny client-side persistence of UI state
  ) {}

  // --- Lifecycle ---

  /**
   * On init:
   *  - Restore persisted UI bits (draft text, previously selected need)
   *  - Fetch the current list of needs
   */
  ngOnInit(): void {
    // Restore tiny UI state from ProgressService
    const snap = this.progress.load();
    const feat = snap?.features?.needs as {
      draftName?: string;
      selectedId?: string;
      searchTerm?: string;
      lastFromDashboardId?: string;
    } | undefined;

    // Rehydrate input draft if present
    if (feat?.draftName) this.draftName = feat.draftName;

    // If there was a previously selected need, refetch it (keeps data fresh)
    if (feat?.selectedId) {
      this.needsService.getNeed(feat.selectedId).subscribe(n => (this.selected = n || undefined));
    }

    // Load the full list for the dashboard/grid view
    this.getNeeds();
  }

  // --- Data fetching ---

  /**
   * Retrieve all needs and store locally.
   * Note: HttpClient observables complete after one emission, so no manual unsubscribe.
   */
  getNeeds(): void {
    this.needsService.getNeeds().subscribe(list => (this.needs = list || []));
  }

  // --- UI event handlers & persistence ---

  /**
   * Track input changes for the "add" text field and persist lightweight UI state.
   * The persistence allows restoring user state on navigation or refresh.
   */
  onDraftChange(val: string) {
    this.draftName = val;
    this.progress.upsertFeature('needs', {
      draftName: this.draftName,
      selectedId: this.selected?.name
    });
  }

  /**
   * Mark a need as selected (e.g., to show details alongside the list)
   * and persist the selection so it can be restored later.
   */
  onSelect(n: Need) {
    this.selected = n;
    this.progress.upsertFeature('needs', {
      draftName: this.draftName,
      selectedId: n.name
    });
  }

  // --- Mutations (add / delete) ---

  /**
   * Create a new Need from the draft input.
   * Guards:
   *  - Trim whitespace
   *  - Ignore empty strings
   * Defaults:
   *  - type: 'hardware'
   *  - cost: 0 (can be edited later)
   *  - currentQuantity: 0
   *  - requiredQuantity: 1
   *
   * After successful creation:
   *  - Push into local array for instant UI feedback
   *  - Clear draft
   *  - Persist updated UI state
   */
  add(name: string) {
    const trimmed = (name || '').trim();
    if (!trimmed) return; // ignore empty/whitespace input

    const payload: Need = {
      name: trimmed,
      type: 'hardware',
      cost: 0,
      currentQuantity: 0,
      requiredQuantity: 1
    };

    this.needsService.addNeed(payload).subscribe(n => {
      if (n) {
        // Optimistically update local list to reflect backend success
        this.needs.push(n);
        // Reset input
        this.draftName = '';
        // Persist UI state
        this.progress.upsertFeature('needs', {
          draftName: '',
          selectedId: this.selected?.name
        });
      }
      // Note: In a production app you might also handle errors, show toasts, etc.
    });
  }

  /**
   * Delete a Need from both UI and backend.
   * Steps:
   *  1. Optimistically remove from local `needs` array for snappy UX
   *  2. Fire backend delete request
   *  3. If the deleted item was selected, clear selection
   *  4. Persist updated selection/draft state
   *
   * Consideration: If backend deletion fails, you may want to re-add the item
   * or show an error. Current implementation is optimistic without rollback.
   */
  delete(n: Need) {
    // 1) Optimistic UI update
    this.needs = this.needs.filter(x => x !== n);

    // 2) Backend call (fire-and-forget here)
    this.needsService.deleteNeed(n.name).subscribe();

    // 3) Clear selection if it was the deleted item
    if (this.selected?.name === n.name) this.selected = undefined;

    // 4) Persist new UI state
    this.progress.upsertFeature('needs', {
      draftName: this.draftName,
      selectedId: this.selected?.name
    });
  }
}
