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

  constructor(
    private subscriptionService: SubscriptionService, // fetch data
    private messageService: MessageService            // log messages
  ) {}

  ngOnInit(): void {
    this.getSubscriptions(); // load data when component starts
  }

  // when a subscription is clicked
  onSelect(s: Subscription): void {
    this.selected = s;
    this.messageService.add(`SubscriptionsComponent: Selected subscription id=${s.id}`);
  }

  // fetch all subscriptions from service
  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions()
      .subscribe(list => (this.subscriptions = list));
  }

  // add a new subscription by name
  add(name: string): void {
    name = name.trim();
    if (!name) return; // ignore empty input
    this.subscriptionService.addSubscription({ name } as Subscription)
      .subscribe(s => this.subscriptions.push(s)); // push into local list
  }

  // delete a subscription
  delete(s: Subscription): void {
    this.subscriptions = this.subscriptions.filter(x => x !== s);
    this.subscriptionService.deleteSubscription(s.id).subscribe();
  }
}
