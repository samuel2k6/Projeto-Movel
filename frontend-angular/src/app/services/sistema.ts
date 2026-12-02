import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Cliente, ClienteFormulario, Movel, MovelFormulario, Pedido } from '../models/sistema.model';

@Injectable({ providedIn: 'root' })
export class SistemaApiService {
  private readonly http = inject(HttpClient);

  private readonly urlClientes = '/api/clientes';
  private readonly urlMoveis = '/api/moveis';
  private readonly urlPedidos = '/api/pedidos';

  // Clientes
  listarClientes() {
    return this.http.get<Cliente[]>(this.urlClientes);
  }

  cadastrarCliente(cliente: ClienteFormulario) {
    return this.http.post<Cliente>(this.urlClientes, cliente);
  }

  atualizarCliente(id: number, cliente: ClienteFormulario) {
    return this.http.put<Cliente>(`${this.urlClientes}/${id}`, cliente);
  }

  excluirCliente(id: number) {
    return this.http.delete<void>(`${this.urlClientes}/${id}`);
  }

  // Móveis
  listarMoveis() {
    return this.http.get<Movel[]>(this.urlMoveis);
  }

  cadastrarMovel(movel: MovelFormulario) {
    return this.http.post<Movel>(this.urlMoveis, movel);
  }

  atualizarMovel(id: number, movel: MovelFormulario) {
    return this.http.put<Movel>(`${this.urlMoveis}/${id}`, movel);
  }

  excluirMovel(id: number) {
    return this.http.delete<void>(`${this.urlMoveis}/${id}`);
  }

  // Pedidos
  listarPedidos() {
    return this.http.get<Pedido[]>(this.urlPedidos);
  }

  cadastrarPedido(pedido: Pedido) {
    return this.http.post<Pedido>(this.urlPedidos, pedido);
  }

  atualizarPedido(id: number, pedido: Pedido) {
    return this.http.put<Pedido>(`${this.urlPedidos}/${id}`, pedido);
  }

  excluirPedido(id: number) {
    return this.http.delete<void>(`${this.urlPedidos}/${id}`);
  }
}
