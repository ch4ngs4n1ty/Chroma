import { Injectable } from '@angular/core';

// Mark this class as a service available app-wide
@Injectable({
  providedIn: 'root'  // makes the service available everywhere without re-importing
})
export class MessageService {
  messages: string[] = []; // stores messages in an array

  // Add a new message
  add(message: string) {
    this.messages.push(message);
  }

  // Clear all messages
  clear() {
    this.messages = [];
  }

  // Empty constructor (no dependencies yet, but can inject later if needed)
  constructor() { }
}
