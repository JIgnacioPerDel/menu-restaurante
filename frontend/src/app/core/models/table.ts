/** Mesa tal como la ve el cliente. */
export interface PublicTable {
  name: string;
  active: boolean;
}

/** Mesa tal como la ve el administrador. */
export interface RestaurantTable {
  id: number;
  name: string;
  active: boolean;
  token: string;
  orderUrl: string;
}

/** Lo que el cliente pide desde la mesa sin hacer un pedido. */
export type ServiceCallType = 'WAITER' | 'BILL';

/** Aviso pendiente, tal como lo ve el personal. */
export interface ServiceCall {
  tableId: number;
  tableName: string;
  type: ServiceCallType;
  createdAt: string;
}
