export interface TimeSeriesPoint {
  date: string;
  count: number;
  amount?: number;
}

export interface UserDashboardMetrics {
  userId: string;
  activeListings: number;
  soldListings: number;
  totalViews: number;
  activeBids: number;
  winningBids: number;
  openOrders: number;
  totalSpent: number;
  totalEarned: number;
  viewsOverTime: TimeSeriesPoint[];
}

export interface AdminDashboardMetrics {
  mrr: number;
  totalUsers: number;
  newUsersThisMonth: number;
  userGrowthPercent: number;
  totalListings: number;
  newListingsThisWeek: number;
  listingVelocity: number;
  totalBids: number;
  convertedBids: number;
  bidConversionRate: number;
  openReports: number;
  openDisputes: number;
  grossMerchandiseValue: number;
  platformRevenue: number;
  viewsOverTime: TimeSeriesPoint[];
  userGrowthOverTime: TimeSeriesPoint[];
  revenueOverTime: TimeSeriesPoint[];
}

export interface PlatformFeeConfig {
  id?: string;
  feePercent: number;
  minFee: number;
  maxFee: number;
  active?: boolean;
}

export interface ReportItem {
  id: string;
  listingId: string;
  listingTitle: string;
  reporterEmail: string;
  reason: string;
  status: 'OPEN' | 'RESOLVED' | 'DISMISSED';
  createdAt: string;
}

export interface DisputeItem {
  id: string;
  orderId: string;
  buyerEmail: string;
  sellerEmail: string;
  reason: string;
  status: 'OPEN' | 'RESOLVED_BUYER' | 'RESOLVED_SELLER' | 'CLOSED';
  amount: number;
  createdAt: string;
}
