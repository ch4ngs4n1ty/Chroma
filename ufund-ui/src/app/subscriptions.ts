export interface Subscription {
  id: number;
  name: string;

  priceMonthlyCents?: number;
  bandwidthMbpsDown?: number;
  bandwidthMbpsUp?: number;
  dataCapGB?: number;
  eligibilityNote?: string; 
  bundledMobile?: boolean;  
}
