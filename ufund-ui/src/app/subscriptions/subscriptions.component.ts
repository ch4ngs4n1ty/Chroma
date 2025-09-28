import { Component, OnInit } from '@angular/core';
import { Subscription } from '../subscriptions';
import { NgFor, NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SubscriptionDetailComponent } from '../subscriptions-detail/subscriptions-detail.component';
import { SubscriptionService } from '../subscriptions.service';
import { MessageService } from '../message.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-subscriptions',
  standalone: true,
  imports: [NgFor, FormsModule, NgIf, UpperCasePipe, SubscriptionDetailComponent, RouterModule, CommonModule],
  templateUrl: './subscriptions.component.html',
  styleUrls: ['./subscriptions.component.css']
})
export class SubscriptionsComponent implements OnInit {
  selected?: Subscription;
  subscriptions: Subscription[] = [];

  constructor(
    private subscriptionService: SubscriptionService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.getSubscriptions();
  }

  onSelect(s: Subscription): void {
    this.selected = s;
    this.messageService.add(`SubscriptionsComponent: Selected subscription id=${s.id}`);
  }

  getSubscriptions(): void {
    this.subscriptionService.getSubscriptions()
      .subscribe(list => (this.subscriptions = list));
  }

  add(name: string): void {
    name = name.trim();
    if (!name) return;
    this.subscriptionService.addSubscription({ name } as Subscription)
      .subscribe(s => this.subscriptions.push(s));
  }

  delete(s: Subscription): void {
    this.subscriptions = this.subscriptions.filter(x => x !== s);
    this.subscriptionService.deleteSubscription(s.id).subscribe();
  }
}
