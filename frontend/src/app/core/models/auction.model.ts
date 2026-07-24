export type AuctionStatus =
  | 'PENDING_REVIEW'
  | 'REJECTED'
  | 'SCHEDULED'
  | 'LIVE'
  | 'ENDED'
  | 'CANCELLED'
  | 'SETTLED'
  | 'SOLD';

export interface Auction {
  id: string;
  listingId: string;
  listingTitle: string;
  description?: string;
  makeName?: string;
  modelName?: string;
  year?: number;
  mileage?: number;
  fuelType?: string;
  transmission?: string;
  bodyType?: string;
  colour?: string;
  doors?: number;
  seats?: number;
  previousOwners?: number;
  city?: string;
  postcode?: string;
  sellerId: string;
  sellerName: string;
  status: AuctionStatus;
  startingBid: number;
  reservePrice?: number;
  currentHighestBid?: number;
  bidIncrement: number;
  minimumNextBid: number;
  highestBidderId?: string;
  startTime: string;
  endTime: string;
  bidCount: number;
  reserveMet: boolean;
  imageUrl?: string;
  imageUrls?: string[];
  requestedStartTime?: string;
  requestedEndTime?: string;
  reviewedById?: string;
  reviewedByName?: string;
  reviewedAt?: string;
  reviewNotes?: string;
}

export interface Bid {
  id: string;
  auctionId: string;
  bidderId: string;
  bidderName: string;
  amount: number;
  placedAt: string;
  winning: boolean;
}

export interface PlaceBidRequest {
  amount: number;
  bidderId?: string;
}

export interface ReviewDecisionRequest {
  confirmedStartTime?: string;
  confirmedEndTime?: string;
  notes?: string;
}
