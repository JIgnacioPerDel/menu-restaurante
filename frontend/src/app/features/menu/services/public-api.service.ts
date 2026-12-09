import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { MenuCategory } from '../../../core/models/menu';
import { CreateOrderRequest, Order } from '../../../core/models/order';
import { PublicTable, ServiceCallType } from '../../../core/models/table';

@Injectable({ providedIn: 'root' })
export class PublicApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = `${environment.apiUrl}/public`;

  /** Carta en el idioma indicado; lo que no esté traducido llega en español. */
  getMenu(lang: string): Observable<MenuCategory[]> {
    return this.http.get<MenuCategory[]>(`${this.baseUrl}/menu`, { params: { lang } });
  }

  getTable(token: string): Observable<PublicTable> {
    return this.http.get<PublicTable>(`${this.baseUrl}/tables/${encodeURIComponent(token)}`);
  }

  createOrder(token: string, request: CreateOrderRequest): Observable<Order> {
    return this.http.post<Order>(`${this.baseUrl}/tables/${encodeURIComponent(token)}/orders`, request);
  }

  /** Llamar al camarero o pedir la cuenta. */
  callStaff(token: string, type: ServiceCallType): Observable<unknown> {
    return this.http.post(`${this.baseUrl}/tables/${encodeURIComponent(token)}/calls`, { type });
  }

  /** Avisos de la mesa que el personal aún no ha atendido. */
  getCalls(token: string): Observable<ServiceCallType[]> {
    return this.http.get<ServiceCallType[]>(`${this.baseUrl}/tables/${encodeURIComponent(token)}/calls`);
  }

  getOrders(token: string, ids: number[]): Observable<Order[]> {
    return this.http.get<Order[]>(`${this.baseUrl}/tables/${encodeURIComponent(token)}/orders`, {
      params: { ids: ids.join(',') },
    });
  }
}
