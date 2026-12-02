import { CommonModule, isPlatformBrowser } from '@angular/common';
import { Component, OnInit, PLATFORM_ID, ChangeDetectorRef, inject } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';

import { HttpErrorResponse } from '@angular/common/http';

import { forkJoin } from 'rxjs';

import { Cliente, ClienteFormulario, 
    clienteVazio, Movel, MovelFormulario, movelVazio, 
    Pedido, PedidoFormulario, pedidoVazio } 
from '../models/sistema.model';

import { SistemaApiService } from '../services/sistema';

type AbaSistema = 'clientes' | 'moveis' | 'pedidos';

@Component({
  selector: 'app-sistema',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule
  ],
  templateUrl: './sistema.html',
  styleUrl: './sistema.css'
})
export class Sistema implements OnInit {

  // INJEÇÃO DE DEPENDÊNCIAS

  private readonly api = inject(SistemaApiService);
  private readonly plataforma = inject(PLATFORM_ID);
  private readonly cdr = inject(ChangeDetectorRef);

  // CONTROLE DA INTERFACE

  abaAtiva: AbaSistema = 'clientes';

  exibindoFormulario = false;

  editandoId: number | null = null;

  carregando = false;

  salvando = false;

  mensagem = '';

  erro = '';

  filtro = '';

  // LISTAS

  clientes: Cliente[] = [];

  moveis: Movel[] = [];

  pedidos: Pedido[] = [];

  // FORMULÁRIOS

  formCliente: ClienteFormulario = clienteVazio();

  formMovel: MovelFormulario = movelVazio();

  formPedido: PedidoFormulario = pedidoVazio();

  // INICIALIZAÇÃO

  ngOnInit(): void {

    if (isPlatformBrowser(this.plataforma)) {
      this.carregarTudo();
    }
  }

  // NAVEGAÇÃO ENTRE ABAS

  selecionarAba(aba: AbaSistema): void {
    this.abaAtiva = aba;

    this.exibindoFormulario = false;

    this.editandoId = null;

    this.filtro = '';

    this.erro = '';

    this.mensagem = '';

    this.cdr.markForCheck();
  }

  // CARREGAMENTO DOS DADOS

  carregarTudo(): void {
    this.carregando = true;

    this.erro = '';

    this.cdr.markForCheck();
    forkJoin({
      clientes: this.api.listarClientes(),
      moveis: this.api.listarMoveis(),
      pedidos: this.api.listarPedidos()
    }).subscribe({

      next: (dados: { clientes: Cliente[]; moveis: Movel[]; pedidos: Pedido[] }) => {

        this.clientes = dados.clientes ?? [];

        this.moveis = dados.moveis ?? [];

        this.pedidos = dados.pedidos ?? [];

        this.carregando = false;

        this.cdr.markForCheck();

      },

      error: (e: HttpErrorResponse) => {

        this.carregando = false;

        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();

      }

    });

  }

  // FILTRO DE CLIENTES

  get clientesFiltrados(): Cliente[] {

    const termo = this.filtro
      .trim()
      .toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.clientes;
    }

    return this.clientes.filter((cliente) => {

      const dados = `
        ${cliente.idCliente ?? ''}
        ${cliente.nomeCliente ?? ''}
        ${cliente.cpf ?? ''}
        ${cliente.telefone ?? ''}
        ${cliente.endereco ?? ''}
      `.toLocaleLowerCase('pt-BR');
      return dados.includes(termo);
    });

  }

  // FILTRO DE MÓVEIS

  get moveisFiltrados(): Movel[] {

    const termo = this.filtro
      .trim()
      .toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.moveis;
    }

    return this.moveis.filter((movel) => {

      const dados = `
        ${movel.idMovel ?? ''}
        ${movel.nomeMovel ?? ''}
        ${movel.materialMovel ?? ''}
        ${movel.precoMovel ?? ''}
        ${movel.quantidadeEstoque ?? ''}
      `.toLocaleLowerCase('pt-BR');

      return dados.includes(termo);

    });

  }

  // FILTRO DE PEDIDOS

  get pedidosFiltrados(): Pedido[] {

    const termo = this.filtro
      .trim()
      .toLocaleLowerCase('pt-BR');

    if (!termo) {
      return this.pedidos;
    }

    return this.pedidos.filter((pedido) => {
      const dados = `
        ${pedido.idPedido ?? ''}
        ${pedido.cliente?.nomeCliente ?? ''}
        ${pedido.movel?.nomeMovel ?? ''}
        ${pedido.statusPedido ?? ''}
        ${pedido.valorTotal ?? ''}
      `.toLocaleLowerCase('pt-BR');

      return dados.includes(termo);
    });
  }

  // NOVO REGISTRO

  novo(): void {

    this.editandoId = null;

    this.exibindoFormulario = true;

    this.erro = '';

    this.mensagem = '';

    switch (this.abaAtiva) {

      case 'clientes':
        this.formCliente = clienteVazio();
        break;

      case 'moveis':
        this.formMovel = movelVazio();
        break;

      case 'pedidos':
        this.formPedido = pedidoVazio();
        break;

    }

    this.cdr.markForCheck();

  }

  // CANCELAR FORMULÁRIO

  cancelar(): void {
    this.exibindoFormulario = false;

    this.editandoId = null;

    this.erro = '';

    this.cdr.markForCheck();
  }

  // CRUD DE CLIENTES

  editarCliente(cliente: Cliente): void {

    if (cliente.idCliente == null) {
      return;
    }

    this.editandoId = cliente.idCliente;

    this.formCliente = {
      nomeCliente: cliente.nomeCliente ?? '',

      cpf: cliente.cpf ?? '',

      telefone: cliente.telefone ?? '',

      endereco: cliente.endereco ?? ''
    };

    this.exibindoFormulario = true;

    this.erro = '';

    this.mensagem = '';

    this.cdr.markForCheck();
  }

  salvarCliente(form: NgForm): void {
    if (form.invalid || this.salvando) {
      form.control.markAllAsTouched();

      return;
    }

    this.salvando = true;

    this.erro = '';

    const criando = this.editandoId === null;

    const operacao = criando

      ? this.api.cadastrarCliente(this.formCliente)

      : this.api.atualizarCliente(
          this.editandoId!,
          this.formCliente
        );

    operacao.subscribe({
      next: () => {

        this.salvando = false;

        this.cancelar();

        this.mensagem = criando

          ? 'Cliente salvo com sucesso!'

          : 'Cliente atualizado com sucesso!';

        this.carregarTudo();
      },

      error: (e: HttpErrorResponse) => {

        this.salvando = false;

        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  excluirCliente(cliente: Cliente): void {

    if (cliente.idCliente == null) {
      return;
    }

    const confirmar = confirm(
      `Deseja realmente excluir o cliente "${cliente.nomeCliente}"?`
    );

    if (!confirmar) {
      return;
    }

    this.erro = '';

    this.mensagem = '';

    this.api.excluirCliente(cliente.idCliente).subscribe({

      next: () => {
        this.mensagem = 'Cliente excluído com sucesso!';

        this.carregarTudo();
      },

      error: (e: unknown) => {
        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  // CRUD DE MÓVEIS

  editarMovel(movel: Movel): void {

    if (movel.idMovel == null) {
      return;
    }

    this.editandoId = movel.idMovel;

    this.formMovel = {
      nomeMovel: movel.nomeMovel ?? '',

      materialMovel: movel.materialMovel ?? '',

      precoMovel: movel.precoMovel ?? 0,

      quantidadeEstoque: movel.quantidadeEstoque ?? 0
    };

    this.exibindoFormulario = true;

    this.erro = '';

    this.mensagem = '';

    this.cdr.markForCheck();
  }

  salvarMovel(form: NgForm): void {

    if (form.invalid || this.salvando) {
      form.control.markAllAsTouched();

      return;
    }

    this.salvando = true;

    this.erro = '';

    const criando = this.editandoId === null;

    const operacao = criando

      ? this.api.cadastrarMovel(this.formMovel)

      : this.api.atualizarMovel(
          this.editandoId!,
          this.formMovel
        );

    operacao.subscribe({
      next: () => {

        this.salvando = false;

        this.cancelar();

        this.mensagem = criando

          ? 'Móvel salvo com sucesso!'

          : 'Móvel atualizado com sucesso!';

        this.carregarTudo();
      },

      error: (e: unknown) => {
        this.salvando = false;

        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  excluirMovel(movel: Movel): void {

    if (movel.idMovel == null) {
      return;
    }

    const confirmar = confirm(
      `Deseja realmente excluir o móvel "${movel.nomeMovel}"?`
    );

    if (!confirmar) {
      return;
    }

    this.erro = '';

    this.mensagem = '';

    this.api.excluirMovel(movel.idMovel).subscribe({
      next: () => {
        this.mensagem = 'Móvel excluído com sucesso!';

        this.carregarTudo();
      },

      error: (e: unknown) => {
        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  // CRUD DE PEDIDOS

  aoSelecionarMovelNoPedido(): void {

    const idMovel = Number(this.formPedido.idMovel);

    const movelSelecionado = this.moveis.find(
      (movel) => movel.idMovel === idMovel
    );

    if (movelSelecionado) {
      this.formPedido.valorTotal = movelSelecionado.precoMovel;
    }
  }

  editarPedido(pedido: Pedido): void {
    if (pedido.idPedido == null) {
      return;
    }

    this.editandoId = pedido.idPedido;

    const dataBruta = pedido.dataPedido || pedido.DataPedido || '';

    this.formPedido = {
      idCliente: pedido.cliente?.idCliente ?? null,

      idMovel: pedido.movel?.idMovel ?? null,

      dataPedido: dataBruta
        ? String(dataBruta).slice(0, 10)
        : '',

      valorTotal: pedido.valorTotal ?? 0,

      statusPedido: pedido.statusPedido ?? true
    };

    this.exibindoFormulario = true;

    this.erro = '';

    this.mensagem = '';

    this.cdr.markForCheck();
  }

  salvarPedido(form: NgForm): void {
    if (form.invalid || this.salvando) {
      form.control.markAllAsTouched();

      return;
    }

    const clienteObj = this.clientes.find(
      (cliente) =>
        cliente.idCliente === Number(this.formPedido.idCliente)
    );

    const movelObj = this.moveis.find(
      (movel) =>
        movel.idMovel === Number(this.formPedido.idMovel)
    );

    if (!clienteObj || !movelObj) {
      this.erro = 'Selecione um cliente e um móvel válidos.';

      this.cdr.markForCheck();

      return;
    }

    this.salvando = true;

    this.erro = '';

    const criando = this.editandoId === null;

    const payload: Pedido = {
      cliente: clienteObj,

      movel: movelObj,

      dataPedido: this.formPedido.dataPedido,

      valorTotal: Number(this.formPedido.valorTotal),

      statusPedido: this.formPedido.statusPedido
    };

    const operacao = criando

      ? this.api.cadastrarPedido(payload)

      : this.api.atualizarPedido(
          this.editandoId!,
          payload
        );

    operacao.subscribe({
      next: () => {

        this.salvando = false;

        this.cancelar();

        this.mensagem = criando

          ? 'Pedido registrado com sucesso!'

          : 'Pedido atualizado com sucesso!';

        this.carregarTudo();
      },

      error: (e: HttpErrorResponse) => {
        this.salvando = false;

        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  excluirPedido(pedido: Pedido): void {

    if (pedido.idPedido == null) {
      return;
    }

    const confirmar = confirm(
      `Deseja realmente excluir o pedido #${pedido.idPedido}?`
    );

    if (!confirmar) {
      return;
    }

    this.erro = '';

    this.mensagem = '';

    this.api.excluirPedido(pedido.idPedido).subscribe({
      next: () => {
        this.mensagem = 'Pedido excluído com sucesso!';

        this.carregarTudo();
      },

      error: (e: HttpErrorResponse) => {
        this.erro = this.descreverErro(e);

        this.cdr.markForCheck();
      }
    });
  }

  // FORMATAÇÃO DE DATA

  formatarDataPedido(pedido: Pedido): string {

    const raw = pedido.dataPedido || pedido.DataPedido;

    if (!raw) {
      return '—';
    }

    const apenasData = String(raw).slice(0, 10);

    const partes = apenasData.split('-');

    if (partes.length !== 3) {
      return apenasData;
    }
    return `${partes[2]}/${partes[1]}/${partes[0]}`;
  }

  // TRATAMENTO DE ERROS DA API

  private descreverErro(falha: unknown): string {
    if (!(falha instanceof HttpErrorResponse)) {
      return 'Ocorreu um erro inesperado.';
    }

    const erro = falha as HttpErrorResponse;

    if (erro.status === 0) {
      return 'Não foi possível acessar a API Spring Boot. Verifique se o servidor está rodando na porta 8080.';

    }

    if (erro.status === 400) {
      return typeof erro.error === 'string' && erro.error

        ? erro.error

        : 'Dados inválidos ou estoque insuficiente. Confira o formulário.';
    }

    if (erro.status === 404) {
      return 'Registro não encontrado no banco de dados.';
    }

    if (erro.status === 409) {
      return 'Não foi possível concluir a operação devido a um conflito ou vínculo existente.';
    }

    if (erro.status === 500) {
      return 'Erro interno no servidor Spring Boot. Verifique os logs da API.';
    }
    return `Erro HTTP ${erro.status}. Verifique os dados e tente novamente.`;
  }
}
