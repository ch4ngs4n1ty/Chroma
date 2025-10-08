import { Component } from '@angular/core';
import { Need } from '../needs';
import { NgIf, UpperCasePipe, CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterModule } from '@angular/router';
import { NeedsService } from '../needs.service';
import { Location } from '@angular/common';

@Component({
  selector: 'app-needs-detail',
  standalone: true,
  imports: [FormsModule, NgIf, UpperCasePipe, RouterModule, CommonModule],
  templateUrl: './needs-detail.component.html',
  styleUrl: './needs-detail.component.css'
})
export class NeedsDetailComponent {

}
