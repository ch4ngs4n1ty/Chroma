import { Subscription } from './subscriptions';

export const SUBSCRIPTIONS: Subscription[] = [
  {
    id: 100,
    name: 'Chroma Basic',
    priceMonthlyCents: 3500,
    bandwidthMbpsDown: 50,
    bandwidthMbpsUp: 10,
    dataCapGB: 500,
    eligibilityNote: 'Students, Low-income',
    bundledMobile: true
  },
  {
    id: 200,
    name: 'Student Plus',
    priceMonthlyCents: 5500,
    bandwidthMbpsDown: 200,
    bandwidthMbpsUp: 20,
    dataCapGB: 1000,
    eligibilityNote: 'Students only',
    bundledMobile: true
  },
  {
    id: 300,
    name: 'Community Family',
    priceMonthlyCents: 7500,
    bandwidthMbpsDown: 500,
    bandwidthMbpsUp: 50,
    dataCapGB: undefined, // Unlimited
    eligibilityNote: 'Families, shared housing',
    bundledMobile: true
  }
];
