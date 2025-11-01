// Represents a group of Needs that can be supported together
export interface Bundle {
  id: string;              // unique identifier (e.g., slug or UUID)
  name: string;            // human-friendly name
  description?: string;    // optional details

  // List of Need identifiers (need names)
  needNames: string[];

  // Optional, if the backend computes and returns it
  totalCostUsd?: number;
}

