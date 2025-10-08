import { Component, OnInit } from '@angular/core';
import { Subscription } from '../subscriptions';
import { NgFor, NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SubscriptionDetailComponent } from '../subscriptions-detail/subscriptions-detail.component';
import { SubscriptionService } from '../subscriptions.service';
import { MessageService } from '../message.service';
import { RouterModule } from '@angular/router';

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
    private messageService: MessageService            // log messages
  ) {}

  ngOnInit(): void {
    // restore draft
    const snapshot = localStorage.getItem('chroma.subscriptions');
    if (snapshot) {
      const parsed = JSON.parse(snapshot);
      if(parsed.draftName) this.draftName = parsed.draftName;
      if(parsed.selectedId) {
        this.subscriptionService.getSubscription(parsed.selectedId).subscribe(s => this.selected = s);
      }
    }

    this.getSubscriptions();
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
    this.persist();
  }

  // fetch all subscriptions from service
  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions()
      .subscribe(list => (this.subscriptions = list));
  }

  // add a new subscription by name
  add(name: string): void {
    name = name.trim();
    if (!name) return;
    this.subscriptionService.addSubscription({ name } as Subscription)
      .subscribe(s => {
        this.subscriptions.push(s);
        this.draftName = ''; // clear draft after saving
        this.persist();
      });
  }

  // delete a subscription
  delete(s: Subscription): void {
    this.subscriptions = this.subscriptions.filter(x => x !== s);
    this.subscriptionService.deleteSubscription(s.id).subscribe();
  }
}
