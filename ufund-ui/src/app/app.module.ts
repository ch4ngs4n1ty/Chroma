import { FormsModule } from "@angular/forms";
import { NgModule } from '@angular/core';
import { BrowserModule } from "@angular/platform-browser";
import { AppRoutingModule } from './app-routing.module';

import { AppComponent } from "./app.component";
import { MessagesComponent } from "./messages/messages.component";
import { DashboardComponent } from "./dashboard/dashboard.component";
import { SubscriptionDetailComponent } from "./subscriptions-detail/subscriptions-detail.component";
import { SubscriptionsComponent } from "./subscriptions/subscriptions.component";
import { SubscriptionSearchComponent } from "./subscriptions-search/subscriptions-search.component";
import { HomepageComponent } from "./homepage/homepage.component";


@NgModule({
    declarations: [
        AppComponent,
        // HeroesComponent,
        // DashboardComponent,
        // MessagesComponent,
        // HeroDetailComponent
    ],
    imports: [
        BrowserModule,
        FormsModule,
        AppRoutingModule,
        MessagesComponent,
        DashboardComponent,
        SubscriptionDetailComponent,
        SubscriptionsComponent,
        SubscriptionSearchComponent,
        HomepageComponent
    ],
    providers: [],
    bootstrap: []//AppComponent]
})

export class AppModule {}