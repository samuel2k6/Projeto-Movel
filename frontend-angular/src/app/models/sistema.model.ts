export interface Cliente {
  idCliente?: number;
  nomeCliente: string;
  cpf: string;
  telefone: string;
  endereco: string;
}

export type ClienteFormulario = Omit<Cliente, 'idCliente'>;

export function clienteVazio(): ClienteFormulario {
  return {
    nomeCliente: '',
    cpf: '',
    telefone: '',
    endereco: ''
  };
}

export interface Movel {
  idMovel?: number;
  nomeMovel: string;
  materialMovel: string;
  precoMovel: number;
  quantidadeEstoque: number;
}

export type MovelFormulario = Omit<Movel, 'idMovel'>;

export function movelVazio(): MovelFormulario {
  return {
    nomeMovel: '',
    materialMovel: '',
    precoMovel: 0,
    quantidadeEstoque: 0
  };
}

export interface Pedido {
  idPedido?: number;
  movel: Movel;
  cliente: Cliente;
  dataPedido?: string;
  DataPedido?: string;
  valorTotal: number;
  statusPedido: boolean;
}

export interface PedidoFormulario {
  idCliente: number | null;
  idMovel: number | null;
  dataPedido: string;
  valorTotal: number;
  statusPedido: boolean;
}

export function pedidoVazio(): PedidoFormulario {
  const hoje = new Date().toISOString().slice(0, 10);
  return {
    idCliente: null,
    idMovel: null,
    dataPedido: hoje,
    valorTotal: 0,
    statusPedido: true
  };
}
