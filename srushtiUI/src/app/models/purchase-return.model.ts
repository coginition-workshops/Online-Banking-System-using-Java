export interface PurchaseReturnData {
  id: number;
  productName: string;
  category: string;
  quantity: number;
  unitPrice: number;
  totalAmount: number;
  supplierName: string;
  returnDate: string;
  reason: string;
  refundMethod: string;
  remarks: string;
}
