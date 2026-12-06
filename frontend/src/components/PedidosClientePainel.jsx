import { useEffect, useState } from 'react'
import {
  cancelarPedido,
  listarAutomoveis,
  listarPedidos,
  salvarPedido,
} from '../services/clientesService.js'

const formularioVazio = {
  automovelId: '',
  dataInicio: '',
  dataFim: '',
}

const statusPedido = {
  EM_ANALISE: 'Em análise',
  APROVADO: 'Aprovado',
  REPROVADO: 'Reprovado',
  CANCELADO: 'Cancelado',
  CONTRATO_EM_EXECUCAO: 'Contrato em execução',
}

function PedidosClientePainel() {
  const [pedidos, setPedidos] = useState([])
  const [automoveis, setAutomoveis] = useState([])
  const [formulario, setFormulario] = useState(formularioVazio)
  const [editandoId, setEditandoId] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  async function carregarDados() {
    const [listaPedidos, listaAutomoveis] = await Promise.all([
      listarPedidos(),
      listarAutomoveis(),
    ])
    setPedidos(listaPedidos)
    setAutomoveis(listaAutomoveis)
  }

  useEffect(() => {
    let ativo = true
    Promise.all([listarPedidos(), listarAutomoveis()])
      .then(([listaPedidos, listaAutomoveis]) => {
        if (!ativo) return
        setPedidos(listaPedidos)
        setAutomoveis(listaAutomoveis)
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

  function atualizar(campo, valor) {
    setFormulario((atual) => ({ ...atual, [campo]: valor }))
  }

  function editar(pedido) {
    setFormulario({
      automovelId: pedido.automovelId,
      dataInicio: pedido.dataInicio,
      dataFim: pedido.dataFim,
    })
    setEditandoId(pedido.id)
    setErro('')
    setAviso('')
  }

  function limpar() {
    setFormulario(formularioVazio)
    setEditandoId('')
  }

  async function salvar(event) {
    event.preventDefault()
    setErro('')
    setAviso('')
    setSalvando(true)
    try {
      await salvarPedido(formulario, editandoId)
      await carregarDados()
      setAviso(editandoId ? 'Pedido atualizado.' : 'Pedido enviado para análise.')
      limpar()
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function cancelar(pedido) {
    if (!window.confirm('Deseja cancelar este pedido?')) return
    setErro('')
    setAviso('')
    try {
      await cancelarPedido(pedido.id)
      await carregarDados()
      setAviso('Pedido cancelado.')
    } catch (error) {
      setErro(error.message)
    }
  }

  function nomeAutomovel(id) {
    const automovel = automoveis.find((item) => item.id === id)
    return automovel ? `${automovel.marca} ${automovel.modelo} (${automovel.placa})` : 'Automóvel indisponível'
  }

  return (
    <>
      <section className="painel">
        <h2>{editandoId ? 'Editar pedido' : 'Novo pedido de aluguel'}</h2>
        {automoveis.length === 0 && !carregando ? (
          <p className="vazio">Não há automóveis cadastrados para solicitar.</p>
        ) : (
          <form onSubmit={salvar}>
            <div className="grade">
              <label className="campo-largo">
                Automóvel
                <select required value={formulario.automovelId} onChange={(event) => atualizar('automovelId', event.target.value)}>
                  <option value="">Selecione um automóvel</option>
                  {automoveis.map((automovel) => (
                    <option key={automovel.id} value={automovel.id}>
                      {automovel.marca} {automovel.modelo} · {automovel.ano} · {automovel.placa}
                    </option>
                  ))}
                </select>
              </label>
              <label>
                Início do aluguel
                <input required type="date" value={formulario.dataInicio} onChange={(event) => atualizar('dataInicio', event.target.value)} />
              </label>
              <label>
                Fim do aluguel
                <input required type="date" min={formulario.dataInicio || undefined} value={formulario.dataFim} onChange={(event) => atualizar('dataFim', event.target.value)} />
              </label>
            </div>
            {erro && <p className="mensagem erro" role="alert">{erro}</p>}
            {aviso && <p className="mensagem sucesso" role="status">{aviso}</p>}
            <div className="acoes-formulario">
              <button className="botao-principal" disabled={salvando} type="submit">
                {salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Enviar pedido'}
              </button>
              {editandoId && <button className="botao-secundario" type="button" onClick={limpar}>Cancelar edição</button>}
            </div>
          </form>
        )}
      </section>

      <section className="painel">
        <div className="titulo-lista"><h2>Meus pedidos</h2><span>{pedidos.length}</span></div>
        {carregando ? <p>Carregando pedidos...</p> : pedidos.length === 0 ? (
          <p className="vazio">Você ainda não possui pedidos de aluguel.</p>
        ) : (
          <div className="tabela-wrapper">
            <table>
              <thead><tr><th>Automóvel</th><th>Período</th><th>Solicitado em</th><th>Status</th><th>Avaliação</th><th>Ações</th></tr></thead>
              <tbody>
                {pedidos.map((pedido) => (
                  <tr key={pedido.id}>
                    <td>{nomeAutomovel(pedido.automovelId)}</td>
                    <td>{pedido.dataInicio} a {pedido.dataFim}</td>
                    <td>{new Date(pedido.dataCriacao).toLocaleDateString('pt-BR')}</td>
                    <td>{statusPedido[pedido.status] ?? pedido.status}</td>
                    <td>{pedido.avaliacao?.justificativa ?? '—'}</td>
                    <td className="acoes-tabela">
                      {pedido.status === 'EM_ANALISE' && (
                        <button className="botao-secundario" type="button" onClick={() => editar(pedido)}>Editar</button>
                      )}
                      {['EM_ANALISE', 'APROVADO'].includes(pedido.status) && (
                        <button className="botao-perigo" type="button" onClick={() => cancelar(pedido)}>Cancelar pedido</button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </section>
    </>
  )
}

export default PedidosClientePainel
