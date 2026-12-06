let tokenCsrf = ''

async function atualizarTokenCsrf() {
  const resposta = await fetch('/api/auth/csrf')
  if (!resposta.ok) {
    throw new Error('Não foi possível iniciar uma sessão segura.')
  }

  const dados = await resposta.json()
  tokenCsrf = dados.token
}

export async function requisitar(url, opcoes = {}) {
  const metodo = opcoes.method ?? 'GET'
  const headers = new Headers(opcoes.headers)

  if (!['GET', 'HEAD', 'OPTIONS'].includes(metodo.toUpperCase())) {
    if (!tokenCsrf) await atualizarTokenCsrf()
    headers.set('X-CSRF-TOKEN', tokenCsrf)
  }

  const resposta = await fetch(url, { ...opcoes, headers })
  if (!resposta.ok) {
    const detalhes = await resposta.json().catch(() => null)
    throw new Error(
      detalhes?.detail ||
        detalhes?.message ||
        'Não foi possível concluir a operação.',
    )
  }

  return resposta.status === 204 ? null : resposta.json()
}

export async function obterUsuarioAtual() {
  const resposta = await fetch('/api/auth/me')
  if (resposta.status === 401) return null
  if (!resposta.ok) {
    throw new Error('Não foi possível verificar a sessão.')
  }
  return resposta.json()
}

export async function entrar({ email, senha }) {
  await atualizarTokenCsrf()
  const resposta = await fetch('/api/auth/login', {
    method: 'POST',
    headers: {
      'Content-Type': 'application/x-www-form-urlencoded',
      'X-CSRF-TOKEN': tokenCsrf,
    },
    body: new URLSearchParams({ email, senha }),
  })

  if (resposta.status === 401) {
    throw new Error('E-mail ou senha incorretos.')
  }
  if (!resposta.ok) {
    throw new Error('Não foi possível entrar na conta.')
  }

  await atualizarTokenCsrf()
  return obterUsuarioAtual()
}

export function registrarCliente(cadastro) {
  return requisitar('/api/auth/clientes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(cadastro),
  })
}

export function registrarAgente(cadastro) {
  return requisitar('/api/auth/agentes', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(cadastro),
  })
}

export async function sair() {
  await requisitar('/api/auth/logout', { method: 'POST' })
  tokenCsrf = ''
}

export function listarClientes() {
  return requisitar('/api/clientes')
}

export function salvarCliente(cliente, id = '') {
  const editando = Boolean(id)

  return requisitar(editando ? `/api/clientes/${id}` : '/api/clientes', {
    method: editando ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(cliente),
  })
}

export function excluirCliente(id) {
  return requisitar(`/api/clientes/${id}`, { method: 'DELETE' })
}

export async function listarAgentes() {
  return requisitar('/api/agentes')
}

export function buscarAgente(id) {
  return requisitar(`/api/agentes/${id}`)
}

export function salvarAgente(agente, id = '', credenciais = {}) {
  const editando = Boolean(id)
  return requisitar(editando ? `/api/agentes/${id}` : '/api/agentes', {
    method: editando ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(
      editando ? agente : { ...credenciais, agente },
    ),
  })
}

export function excluirAgente(id) {
  return requisitar(`/api/agentes/${id}`, { method: 'DELETE' })
}

export function listarAutomoveis() {
  return requisitar('/api/automoveis')
}

export function salvarAutomovel(automovel, id = '') {
  const editando = Boolean(id)
  return requisitar(editando ? `/api/automoveis/${id}` : '/api/automoveis', {
    method: editando ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(automovel),
  })
}

export function excluirAutomovel(id) {
  return requisitar(`/api/automoveis/${id}`, { method: 'DELETE' })
}

export function listarPedidos() {
  return requisitar('/api/pedidos')
}

export function listarPedidosPendentes() {
  return requisitar('/api/pedidos/pendentes')
}

export function salvarPedido(pedido, id = '') {
  const editando = Boolean(id)
  return requisitar(editando ? `/api/pedidos/${id}` : '/api/pedidos', {
    method: editando ? 'PUT' : 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(pedido),
  })
}

export function cancelarPedido(id) {
  return requisitar(`/api/pedidos/${id}/cancelar`, { method: 'POST' })
}

export function avaliarPedido(id, avaliacao) {
  return requisitar(`/api/pedidos/${id}/avaliacao`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(avaliacao),
  })
}

export function listarContratosCredito() {
  return requisitar('/api/contratos-credito')
}

export function salvarContratoCredito(contrato, id = '') {
  const editando = Boolean(id)
  return requisitar(
    editando ? `/api/contratos-credito/${id}` : '/api/contratos-credito',
    {
      method: editando ? 'PUT' : 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(contrato),
    },
  )
}

export function excluirContratoCredito(id) {
  return requisitar(`/api/contratos-credito/${id}`, { method: 'DELETE' })
}
