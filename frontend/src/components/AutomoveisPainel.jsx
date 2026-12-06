import { useEffect, useState } from 'react'
import {
  excluirAutomovel,
  listarAgentes,
  listarAutomoveis,
  listarClientes,
  salvarAutomovel,
} from '../services/clientesService.js'

const automovelVazio = {
  marca: '',
  modelo: '',
  ano: '',
  placa: '',
  identificador: '',
  proprietarioTipo: 'CLIENTE',
  proprietarioId: '',
}

function AutomoveisPainel() {
  const [automoveis, setAutomoveis] = useState([])
  const [clientes, setClientes] = useState([])
  const [agentes, setAgentes] = useState([])
  const [formulario, setFormulario] = useState(automovelVazio)
  const [editandoId, setEditandoId] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    let ativo = true
    Promise.all([listarAutomoveis(), listarClientes(), listarAgentes()])
      .then(([listaAutomoveis, listaClientes, listaAgentes]) => {
        if (!ativo) return
        setAutomoveis(listaAutomoveis)
        setClientes(listaClientes)
        setAgentes(listaAgentes)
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

  const proprietarios =
    formulario.proprietarioTipo === 'CLIENTE'
      ? clientes
      : agentes.filter((agente) =>
          formulario.proprietarioTipo === 'BANCO'
            ? agente.tipo === 'BANCO'
            : agente.tipo === 'EMPRESA',
        )

  function atualizar(campo, valor) {
    setFormulario((atual) => ({
      ...atual,
      [campo]: valor,
      ...(campo === 'proprietarioTipo' ? { proprietarioId: '' } : {}),
    }))
  }

  function editar(automovel) {
    setFormulario({ ...automovel, ano: String(automovel.ano) })
    setEditandoId(automovel.id)
    setErro('')
    setAviso('')
  }

  function limpar() {
    setFormulario(automovelVazio)
    setEditandoId('')
  }

  async function salvar(event) {
    event.preventDefault()
    setErro('')
    setAviso('')
    setSalvando(true)
    try {
      const salvo = await salvarAutomovel(
        { ...formulario, ano: Number(formulario.ano) },
        editandoId,
      )
      setAutomoveis((atuais) =>
        editandoId
          ? atuais.map((item) => (item.id === salvo.id ? salvo : item))
          : [...atuais, salvo],
      )
      setAviso(editandoId ? 'Automóvel atualizado.' : 'Automóvel cadastrado.')
      limpar()
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(automovel) {
    if (!window.confirm(`Deseja excluir ${automovel.marca} ${automovel.modelo}?`)) return
    setErro('')
    try {
      await excluirAutomovel(automovel.id)
      setAutomoveis((atuais) => atuais.filter((item) => item.id !== automovel.id))
      if (editandoId === automovel.id) limpar()
      setAviso('Automóvel excluído.')
    } catch (error) {
      setErro(error.message)
    }
  }

  function nomeProprietario(automovel) {
    const origem =
      automovel.proprietarioTipo === 'CLIENTE' ? clientes : agentes
    return (
      origem.find((item) => item.id === automovel.proprietarioId)?.nome ??
      'Proprietário não encontrado'
    )
  }

  return (
    <>
      <section className="painel">
        <h2>{editandoId ? 'Editar automóvel' : 'Cadastrar automóvel'}</h2>
        <form onSubmit={salvar}>
          <div className="grade">
            <label>
              Marca
              <input required value={formulario.marca} onChange={(event) => atualizar('marca', event.target.value)} />
            </label>
            <label>
              Modelo
              <input required value={formulario.modelo} onChange={(event) => atualizar('modelo', event.target.value)} />
            </label>
            <label>
              Ano
              <input required type="number" min="1886" max="2100" value={formulario.ano} onChange={(event) => atualizar('ano', event.target.value)} />
            </label>
            <label>
              Placa
              <input required maxLength={7} pattern="[A-Za-z]{3}[0-9][A-Za-z0-9][0-9]{2}" title="Informe uma placa no formato ABC1D23." value={formulario.placa} onChange={(event) => atualizar('placa', event.target.value.toUpperCase())} />
            </label>
            <label>
              Matrícula ou identificador
              <input required value={formulario.identificador} onChange={(event) => atualizar('identificador', event.target.value)} />
            </label>
            <label>
              Tipo de proprietário
              <select required value={formulario.proprietarioTipo} onChange={(event) => atualizar('proprietarioTipo', event.target.value)}>
                <option value="CLIENTE">Cliente</option>
                <option value="EMPRESA">Empresa</option>
                <option value="BANCO">Banco</option>
              </select>
            </label>
            <label className="campo-largo">
              Proprietário
              <select required value={formulario.proprietarioId} onChange={(event) => atualizar('proprietarioId', event.target.value)}>
                <option value="">Selecione o proprietário</option>
                {proprietarios.map((proprietario) => (
                  <option key={proprietario.id} value={proprietario.id}>
                    {proprietario.nome}
                  </option>
                ))}
              </select>
            </label>
          </div>
          {erro && <p className="mensagem erro" role="alert">{erro}</p>}
          {aviso && <p className="mensagem sucesso" role="status">{aviso}</p>}
          <div className="acoes-formulario">
            <button className="botao-principal" disabled={salvando} type="submit">
              {salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Cadastrar automóvel'}
            </button>
            {editandoId && <button className="botao-secundario" type="button" onClick={limpar}>Cancelar</button>}
          </div>
        </form>
      </section>

      <section className="painel">
        <div className="titulo-lista"><h2>Automóveis cadastrados</h2><span>{automoveis.length}</span></div>
        {carregando ? <p>Carregando automóveis...</p> : automoveis.length === 0 ? (
          <p className="vazio">Nenhum automóvel cadastrado.</p>
        ) : (
          <div className="tabela-wrapper">
            <table>
              <thead><tr><th>Automóvel</th><th>Ano</th><th>Placa</th><th>Proprietário</th><th>Ações</th></tr></thead>
              <tbody>
                {automoveis.map((automovel) => (
                  <tr key={automovel.id}>
                    <td>{automovel.marca} {automovel.modelo}</td>
                    <td>{automovel.ano}</td>
                    <td>{automovel.placa}</td>
                    <td>{nomeProprietario(automovel)}</td>
                    <td className="acoes-tabela">
                      <button className="botao-secundario" type="button" onClick={() => editar(automovel)}>Editar</button>
                      <button className="botao-perigo" type="button" onClick={() => excluir(automovel)}>Excluir</button>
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

export default AutomoveisPainel
