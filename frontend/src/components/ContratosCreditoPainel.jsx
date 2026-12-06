import { useEffect, useState } from 'react'
import {
  excluirContratoCredito,
  listarPedidos,
  listarContratosCredito,
  salvarContratoCredito,
} from '../services/clientesService.js'

const situacoes = {
  ATIVO: 'Ativo',
  ENCERRADO: 'Encerrado',
  CANCELADO: 'Cancelado',
}

function ContratosCreditoPainel({ podeConceder, administrador }) {
  const [contratos, setContratos] = useState([])
  const [pedidos, setPedidos] = useState([])
  const [pedidoId, setPedidoId] = useState('')
  const [valorFinanciado, setValorFinanciado] = useState('')
  const [prazoMeses, setPrazoMeses] = useState('')
  const [editandoId, setEditandoId] = useState('')
  const [situacao, setSituacao] = useState('ATIVO')
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  async function carregarDados() {
    const [listaContratos, listaPedidos] = await Promise.all([
      listarContratosCredito(),
      listarPedidos(),
    ])
    setContratos(listaContratos)
    setPedidos(listaPedidos)
  }

  useEffect(() => {
    let ativo = true
    Promise.all([listarContratosCredito(), listarPedidos()])
      .then(([listaContratos, listaPedidos]) => {
        if (!ativo) return
        setContratos(listaContratos)
        setPedidos(listaPedidos)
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

  const pedidosElegiveis = pedidos.filter(
    (pedido) =>
      pedido.status === 'APROVADO' && !pedido.contratoCreditoId,
  )

  function limpar() {
    setPedidoId('')
    setValorFinanciado('')
    setPrazoMeses('')
    setSituacao('ATIVO')
    setEditandoId('')
  }

  function editar(contrato) {
    setValorFinanciado(String(contrato.valorFinanciado))
    setPrazoMeses(String(contrato.prazoMeses))
    setSituacao(contrato.situacao)
    setEditandoId(contrato.id)
    setErro('')
    setAviso('')
  }

  async function salvar(event) {
    event.preventDefault()
    setErro('')
    setAviso('')
    setSalvando(true)
    try {
      const payload = {
        valorFinanciado: Number(valorFinanciado),
        prazoMeses: Number(prazoMeses),
        situacao,
      }
      if (editandoId) {
        const atualizado = await salvarContratoCredito(payload, editandoId)
        setContratos((atuais) =>
          atuais.map((item) => (item.id === atualizado.id ? atualizado : item)),
        )
        setAviso('Contrato atualizado.')
      } else {
        const criado = await salvarContratoCredito({
          pedidoId,
          valorFinanciado: payload.valorFinanciado,
          prazoMeses: payload.prazoMeses,
        })
        setContratos((atuais) => [...atuais, criado])
        await carregarDados()
        setAviso('Contrato de crédito criado e pedido atualizado.')
      }
      limpar()
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(contrato) {
    if (!window.confirm('Deseja excluir este contrato de crédito?')) return
    setErro('')
    try {
      await excluirContratoCredito(contrato.id)
      setContratos((atuais) => atuais.filter((item) => item.id !== contrato.id))
      await carregarDados()
      if (editandoId === contrato.id) limpar()
      setAviso('Contrato excluído.')
    } catch (error) {
      setErro(error.message)
    }
  }

  return (
    <>
      {(podeConceder || (administrador && editandoId)) && (
        <section className="painel">
          <h2>{editandoId ? 'Editar contrato de crédito' : 'Conceder crédito'}</h2>
          <form onSubmit={salvar}>
            <div className="grade">
              {!editandoId && (
                <label className="campo-largo">
                  Pedido aprovado
                  <select required value={pedidoId} onChange={(event) => setPedidoId(event.target.value)}>
                    <option value="">Selecione um pedido aprovado</option>
                    {pedidosElegiveis.map((pedido) => (
                      <option key={pedido.id} value={pedido.id}>
                        Pedido {pedido.id.slice(-6)} · {pedido.dataInicio} a {pedido.dataFim}
                      </option>
                    ))}
                  </select>
                </label>
              )}
              <label>
                Valor financiado (R$)
                <input required min="0.01" step="0.01" type="number" value={valorFinanciado} onChange={(event) => setValorFinanciado(event.target.value)} />
              </label>
              <label>
                Prazo (meses)
                <input required min="1" max="360" type="number" value={prazoMeses} onChange={(event) => setPrazoMeses(event.target.value)} />
              </label>
              {editandoId && (
                <label>
                  Situação
                  <select value={situacao} onChange={(event) => setSituacao(event.target.value)}>
                    <option value="ATIVO">Ativo</option>
                    <option value="ENCERRADO">Encerrado</option>
                    <option value="CANCELADO">Cancelado</option>
                  </select>
                </label>
              )}
            </div>
            {erro && <p className="mensagem erro" role="alert">{erro}</p>}
            {aviso && <p className="mensagem sucesso" role="status">{aviso}</p>}
            <div className="acoes-formulario">
              <button className="botao-principal" disabled={salvando || (!editandoId && pedidosElegiveis.length === 0)} type="submit">
                {salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Criar contrato'}
              </button>
              {editandoId && <button className="botao-secundario" type="button" onClick={limpar}>Cancelar edição</button>}
            </div>
            {!editandoId && pedidosElegiveis.length === 0 && (
              <p className="vazio">Não há pedidos aprovados sem contrato de crédito.</p>
            )}
          </form>
        </section>
      )}

      <section className="painel">
        <div className="titulo-lista"><h2>Contratos de crédito</h2><span>{contratos.length}</span></div>
        {erro && !podeConceder && <p className="mensagem erro" role="alert">{erro}</p>}
        {aviso && !podeConceder && <p className="mensagem sucesso" role="status">{aviso}</p>}
        {carregando ? <p>Carregando contratos...</p> : contratos.length === 0 ? (
          <p className="vazio">Nenhum contrato de crédito associado.</p>
        ) : (
          <div className="tabela-wrapper">
            <table>
              <thead><tr><th>Pedido</th><th>Valor</th><th>Prazo</th><th>Situação</th>{(podeConceder || administrador) && <th>Ações</th>}</tr></thead>
              <tbody>
                {contratos.map((contrato) => (
                  <tr key={contrato.id}>
                    <td>{contrato.pedidoId.slice(-6)}</td>
                    <td>{Number(contrato.valorFinanciado).toLocaleString('pt-BR', { style: 'currency', currency: 'BRL' })}</td>
                    <td>{contrato.prazoMeses} meses</td>
                    <td>{situacoes[contrato.situacao] ?? contrato.situacao}</td>
                    {(podeConceder || administrador) && (
                      <td className="acoes-tabela">
                        <button className="botao-secundario" type="button" onClick={() => editar(contrato)}>Editar</button>
                        <button className="botao-perigo" type="button" onClick={() => excluir(contrato)}>Excluir</button>
                      </td>
                    )}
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

export default ContratosCreditoPainel
