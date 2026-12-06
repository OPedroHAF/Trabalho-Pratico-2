import { useEffect, useState } from 'react'
import {
  avaliarPedido,
  listarAutomoveis,
  listarClientes,
  listarPedidosPendentes,
} from '../services/clientesService.js'

function AvaliacoesAgentePainel() {
  const [pedidos, setPedidos] = useState([])
  const [automoveis, setAutomoveis] = useState([])
  const [clientes, setClientes] = useState([])
  const [pareceres, setPareceres] = useState({})
  const [carregando, setCarregando] = useState(true)
  const [salvandoId, setSalvandoId] = useState('')
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  async function carregarDados() {
    const [listaPedidos, listaAutomoveis, listaClientes] = await Promise.all([
      listarPedidosPendentes(),
      listarAutomoveis(),
      listarClientes(),
    ])
    setPedidos(listaPedidos)
    setAutomoveis(listaAutomoveis)
    setClientes(listaClientes)
  }

  useEffect(() => {
    let ativo = true
    Promise.all([listarPedidosPendentes(), listarAutomoveis(), listarClientes()])
      .then(([listaPedidos, listaAutomoveis, listaClientes]) => {
        if (!ativo) return
        setPedidos(listaPedidos)
        setAutomoveis(listaAutomoveis)
        setClientes(listaClientes)
      })
      .catch((error) => {
        if (ativo) setErro(error.message)
      })
      .finally(() => {
        if (ativo) setCarregando(false)
      })
    return () => {
      ativo = false
    }
  }, [])

  function atualizarParecer(id, campo, valor) {
    setPareceres((atuais) => ({
      ...atuais,
      [id]: {
        parecer: 'APROVADO',
        justificativa: '',
        ...atuais[id],
        [campo]: valor,
      },
    }))
  }

  async function avaliar(pedido) {
    const avaliacao = pareceres[pedido.id] ?? {}
    if (!avaliacao.justificativa?.trim()) {
      setErro('Informe uma justificativa para registrar a avaliação.')
      return
    }
    setErro('')
    setAviso('')
    setSalvandoId(pedido.id)
    try {
      await avaliarPedido(pedido.id, {
        parecer: avaliacao.parecer ?? 'APROVADO',
        justificativa: avaliacao.justificativa.trim(),
      })
      await carregarDados()
      setPareceres((atuais) => {
        const novos = { ...atuais }
        delete novos[pedido.id]
        return novos
      })
      setAviso('Avaliação registrada e status do pedido atualizado.')
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvandoId('')
    }
  }

  function localizarNome(lista, id, fallback) {
    return lista.find((item) => item.id === id)?.nome ?? fallback
  }

  return (
    <section className="painel">
      <div className="titulo-lista"><h2>Pedidos aguardando avaliação</h2><span>{pedidos.length}</span></div>
      {erro && <p className="mensagem erro" role="alert">{erro}</p>}
      {aviso && <p className="mensagem sucesso" role="status">{aviso}</p>}
      {carregando ? <p>Carregando pedidos...</p> : pedidos.length === 0 ? (
        <p className="vazio">Não há pedidos pendentes de análise.</p>
      ) : (
        <div className="lista-pedidos">
          {pedidos.map((pedido) => {
            const avaliacao = pareceres[pedido.id] ?? {
              parecer: 'APROVADO',
              justificativa: '',
            }
            return (
              <article className="cartao-pedido" key={pedido.id}>
                <div>
                  <h3>{localizarNome(clientes, pedido.clienteId, 'Cliente')}</h3>
                  <p>{localizarNome(automoveis, pedido.automovelId, 'Automóvel')}</p>
                  <p>Período: {pedido.dataInicio} a {pedido.dataFim}</p>
                  <p>Solicitado em: {new Date(pedido.dataCriacao).toLocaleDateString('pt-BR')}</p>
                </div>
                <div className="grade">
                  <label>
                    Parecer
                    <select value={avaliacao.parecer} onChange={(event) => atualizarParecer(pedido.id, 'parecer', event.target.value)}>
                      <option value="APROVADO">Aprovar</option>
                      <option value="REPROVADO">Reprovar</option>
                    </select>
                  </label>
                  <label className="campo-largo">
                    Justificativa
                    <textarea required maxLength={500} rows={3} value={avaliacao.justificativa} onChange={(event) => atualizarParecer(pedido.id, 'justificativa', event.target.value)} />
                  </label>
                </div>
                <button className="botao-principal" type="button" disabled={salvandoId === pedido.id} onClick={() => avaliar(pedido)}>
                  {salvandoId === pedido.id ? 'Registrando...' : 'Registrar avaliação'}
                </button>
              </article>
            )
          })}
        </div>
      )}
    </section>
  )
}

export default AvaliacoesAgentePainel
