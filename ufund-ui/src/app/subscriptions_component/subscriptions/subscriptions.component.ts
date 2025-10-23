import { Component, OnInit } from '@angular/core';
import { Subscription } from '../../models/subscriptions';
import { NgFor, NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SubscriptionDetailComponent } from '../subscriptions-detail/subscriptions-detail.component';
import { SubscriptionService } from '../../services/subscriptions.service';
import { MessageService } from '../../services/message.service';
import { RouterModule } from '@angular/router';
import { ProgressService } from '../../services/progress.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-subscriptions', // Renders as <app-subscriptions>
  standalone: true,
  // Standalone component: import Angular features + child components directly
  imports: [NgFor, FormsModule, NgIf, UpperCasePipe, SubscriptionDetailComponent, RouterModule, CommonModule],
  templateUrl: './subscriptions.component.html',
  styleUrls: ['./subscriptions.component.css']
})
export class SubscriptionsComponent implements OnInit {

  /** Currently selected subscription in the UI (detail pane). */
  selected?: Subscription;

  /** Full list of subscriptions shown in the table/list. */
  subscriptions: Subscription[] = [];

  /** Input model for the "Add new subscription" text field. */
  draftName: string = '';

  constructor(
    private subscriptionService: SubscriptionService, // CRUD operations for subscriptions
    private messageService: MessageService,           // Optional logging/toasts
    private progress: ProgressService,                // Lightweight UI state persistence
    private location: Location                        // Browser back navigation
  ) {}

  /**
   * Lifecycle: initialize UI state.
   * - Restore draft + selected item from ProgressService snapshot.
   * - Load full list from backend.
   */
  ngOnInit(): void {
    // Restore small UI state from ProgressService (if previously saved)
    const snap = this.progress.load();
    const feat = snap?.features?.subscriptions as
      | { draftName?: string; selectedId?: string }
      | undefined;

    if (feat?.draftName) this.draftName = feat.draftName;

    // If a previously selected subscription exists, refetch it to hydrate `selected`
    if (feat?.selectedId) {
      this.subscriptionService.getSubscription(feat.selectedId)
        .subscribe(s => (this.selected = s));
    }

    // Initial fetch of all subscriptions for the list view
    this.getSubscriptions();
  }

  /**
   * Template handler for the add-input box.
   * Persists draft text + current selection to ProgressService.
   */
  onDraftChange(val: string) {
    this.draftName = val;
    this.progress.upsertFeature('subscriptions', {
      draftName: this.draftName,
      selectedId: this.selected?.id
    });
  }

  /**
   * (Optional) Legacy/local persistence helper.
   * NOTE: You already persist via ProgressService — keep one approach to avoid drift.
   */
  private persist() {
    localStorage.setItem('chroma.subscriptions', JSON.stringify({
      draftName: this.draftName,
      selectedId: this.selected?.id
    }));
  }

  /**
   * When a subscription row/card is clicked:
   * - Update `selected`
   * - Persist the new selection alongside current draft text
   */
  onSelect(s: Subscription): void {
    this.selected = s;
    this.progress.upsertFeature('subscriptions', {
      draftName: this.draftName,
      selectedId: s.id
    });
  }

  /**
   * Fetch all subscriptions from the backend.
   * HttpClient observables complete after one emission — no manual unsubscribe.
   */
  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions()
      .subscribe(list => (this.subscriptions = list));
  }

  /**
   * Create a new subscription by name.
   * Guards:
   *  - Trim whitespace
   *  - Ignore empty input
   * After success:
   *  - Push into local array for instant UI feedback
   *  - Clear draft input
   *  - Persist cleared draft + current selection
   */
  add(name: string): void {
    name = (name || '').trim();
    if (!name) return;

    this.subscriptionService.addSubscription({ name } as Subscription)
      .subscribe(s => {
        this.subscriptions.push(s);
        this.draftName = ''; // clear input after saving

        this.progress.upsertFeature('subscriptions', {
          draftName: '',
          selectedId: this.selected?.id
        });
      });
  }

  /**
   * Delete a subscription (optimistic UI):
   * Steps:
   *  1) Remove from local list immediately
   *  2) Fire backend delete request
   *  3) If deleted item was selected, clear selection
   *  4) Persist updated selection/draft in ProgressService
   *
   * Note: For production, consider handling delete errors and rolling back UI.
   */
  delete(s: Subscription): void {
    // 1) Optimistic update
    this.subscriptions = this.subscriptions.filter(x => x !== s);

    // 2) Backend call
    this.subscriptionService.deleteSubscription(s.id).subscribe();

    // 3) Clear selection if it was the deleted item
    const selectedId = this.selected?.id === s.id ? undefined : this.selected?.id;
    if (this.selected?.id === s.id) this.selected = undefined;

    // 4) Persist new UI state
    this.progress.upsertFeature('subscriptions', {
      draftName: this.draftName,
      selectedId
    });
  }

  /** Simple back navigation helper (uses browser history). */
  goBack(): void {
    this.location.back();
  }
}
