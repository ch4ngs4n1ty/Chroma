import { Component } from '@angular/core';
import { RouterModule } from '@angular/router';

@Component({
  selector: 'app-homepage', // tag for homepage
  standalone: true,
  imports: [RouterModule],
  templateUrl: './homepage.component.html',
  styleUrls: ['./homepage.component.css']
})
export class HomepageComponent {
  // store current year to display in footer
  currentYear = new Date().getFullYear();
}
