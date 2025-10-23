import { Component, OnInit } from '@angular/core';
import { Subscription } from '../../models/subscriptions';
import { NgFor, NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SubscriptionDetailComponent } from '../subscriptions-detail/subscriptions-detail.component';
import { SubscriptionService } from '../../services/subscriptions.service';
import { MessageService } from '../../services/message.service';
import { RouterModule } from '@angular/router';
import { ProgressService } from '../../progress.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-subscriptions', // HTML tag <app-subscriptions>
  standalone: true,
  imports: [NgFor, FormsModule, NgIf, UpperCasePipe, SubscriptionDetailComponent, RouterModule, CommonModule],
  templateUrl: './subscriptions.component.html',
  styleUrls: ['./subscriptions.component.css']
})
export class SubscriptionsComponent implements OnInit {
  selected?: Subscription;              // currently selected subscription
  subscriptions: Subscription[] = [];   // list of all subscriptions
  draftName: string = '';  

  constructor(
    private subscriptionService: SubscriptionService, // fetch data
    private messageService: MessageService ,           // log messages
    private progress: ProgressService,                 // data persistence
    private location: Location                         // location
  ) {}

  ngOnInit(): void {
    // restore small UI state from ProgressService
    const snap = this.progress.load();
    const feat = snap?.features?.subscriptions;
    if (feat?.draftName) this.draftName = feat.draftName;
    if (feat?.selectedId) {
      this.subscriptionService.getSubscription(feat.selectedId)
        .subscribe(s => (this.selected = s));
    }

    this.getSubscriptions();
  }

  // Update draftName as user types (bind in template via (ngModelChange))
  onDraftChange(val: string) {
    this.draftName = val;
    this.progress.upsertFeature('subscriptions', { draftName: this.draftName, selectedId: this.selected?.id });
  }

    // save draft + selection
  private persist() {
    localStorage.setItem('chroma.subscriptions', JSON.stringify({
      draftName: this.draftName,
      selectedId: this.selected?.id
    }));
  }

  // when a subscription is clicked
  onSelect(s: Subscription): void {
    this.selected = s;
    this.progress.upsertFeature('subscriptions', { draftName: this.draftName, selectedId: s.id });
  }

  // fetch all subscriptions from service
  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions().subscribe(list => (this.subscriptions = list));
  }

  // add a new subscription by name
  add(name: string): void {
    name = (name || '').trim();
    if (!name) return;

    this.subscriptionService.addSubscription({ name } as Subscription)
      .subscribe(s => {
        this.subscriptions.push(s);
        this.draftName = ''; // clear input after saving
        this.progress.upsertFeature('subscriptions', { draftName: '', selectedId: this.selected?.id });
      });
  }

  // delete a subscription
  delete(s: Subscription): void {
    this.subscriptions = this.subscriptions.filter(x => x !== s);
    this.subscriptionService.deleteSubscription(s.id).subscribe();

    // if we deleted the selected one, clear selection in progress
    const selectedId = this.selected?.id === s.id ? undefined : this.selected?.id;
    if (this.selected?.id === s.id) this.selected = undefined;
    this.progress.upsertFeature('subscriptions', { draftName: this.draftName, selectedId });
  }


  // back button
  goBack(): void {
    this.location.back();
  }
}
