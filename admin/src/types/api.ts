export interface ApiResponse<T> {
  data: T
  message: string | null
}

export interface PageResponse<T> {
  data: {
    content: T[]
    page: number
    size: number
    totalElements: number
    totalPages: number
  }
  message: string | null
}

export interface MoneyDTO {
  amount: number
  currency: string
}

export interface Product {
  id: string
  name: string
  slug: string
  description: string
  price: MoneyDTO
  categoryId: string | null
  stockQuantity: number
  active: boolean
  createdAt: string
  updatedAt: string
}

export interface Category {
  id: string
  name: string
  slug: string
  active: boolean
}

export interface ShippingAddress {
  street: string
  number: string
  complement?: string
  city: string
  state: string
  zipCode: string
  country: string
}

export interface OrderItem {
  productId: string
  productName: string
  unitPrice: number
  quantity: number
  subtotal: number
}

export type OrderStatus =
  | 'PENDING'
  | 'PAID'
  | 'PROCESSING'
  | 'SHIPPED'
  | 'DELIVERED'
  | 'CANCELLED'

export interface Order {
  id: string
  userId: string
  status: OrderStatus
  items: OrderItem[]
  shippingAddress: ShippingAddress
  total: number
  createdAt: string
  updatedAt: string
}

export interface UserSummary {
  id: string
  email: string
  name: string | null
  phone: string | null
  role: string
  emailVerified: boolean
  createdAt: string
}

export interface TokenResponse {
  accessToken: string
  tokenType: string
  expiresIn: number
}

export interface UserProfile {
  id: string
  email: string
  name: string | null
  phone: string | null
  role: string
  emailVerified: boolean
}

// Report types
export interface SalesReportData {
  totalOrders: number
  totalRevenue: number
  averageOrderValue: number
  from: string
  to: string
}

export interface TopProduct {
  productId: string
  productName: string
  totalQuantitySold: number
  totalRevenue: number
}

export interface OrdersByStatus {
  status: OrderStatus
  count: number
}
