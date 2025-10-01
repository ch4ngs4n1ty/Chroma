import { FormsModule } from "@angular/forms";
import { NgModule } from '@angular/core';
import { BrowserModule } from "@angular/platform-browser";
import { AppRoutingModule } from './app-routing.module';

import { AppComponent } from "./app.component";
import { MessagesComponent } from "./messages/messages.component";
import { DashboardComponent } from "./dashboard/dashboard.component";
<<<<<<< HEAD
import { HeroDetailComponent } from "./hero-detail/hero-detail.component";
import { HeroesComponent } from "./heroes/heroes.component";
import { HeroSearchComponent } from "./hero-search/hero-search.component";
//
=======
import { SubscriptionDetailComponent } from "./subscriptions-detail/subscriptions-detail.component";
import { SubscriptionsComponent } from "./subscriptions/subscriptions.component";
import { SubscriptionSearchComponent } from "./subscriptions-search/subscriptions-search.component";
import { HomepageComponent } from "./homepage/homepage.component";

>>>>>>> c980e75831f4d1f2da8a52b6cab67fc53ac60867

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
<<<<<<< HEAD
        HeroDetailComponent,
        HeroesComponent,
        HeroSearchComponent,
=======
        SubscriptionDetailComponent,
        SubscriptionsComponent,
        SubscriptionSearchComponent,
        HomepageComponent
>>>>>>> c980e75831f4d1f2da8a52b6cab67fc53ac60867
    ],
    providers: [],
    bootstrap: []//AppComponent]
})

export class AppModule {}