import { Component, OnInit } from '@angular/core';
import { NgFor, NgIf, CommonModule } from '@angular/common';
import { Observable, Subject } from 'rxjs';
import { debounceTime, distinctUntilChanged, switchMap } from 'rxjs/operators';
import { Subscription } from '../subscriptions';
import { SubscriptionService } from '../subscriptions.service';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-subscription-search',
  standalone: true,
  imports: [NgFor, NgIf, CommonModule, RouterModule],
  templateUrl: './subscriptions-search.component.html',
  styleUrls: ['./subscriptions-search.component.css']
})
export class SubscriptionSearchComponent implements OnInit {
  subscriptions$!: Observable<Subscription[]>;
  private searchTerms = new Subject<string>();

  constructor(private subscriptionService: SubscriptionService) {}

  search(term: string): void {
    this.searchTerms.next(term);
  }

  ngOnInit(): void {
    this.subscriptions$ = this.searchTerms.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      switchMap((term: string) => this.subscriptionService.searchSubscriptions(term)),
    );
  }
}
