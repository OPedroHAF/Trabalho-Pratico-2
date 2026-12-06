import { useEffect, useState } from 'react'
import EnderecoCampos from './EnderecoCampos.jsx'
import {
  excluirAgente,
  listarAgentes,
  salvarAgente,
} from '../services/clientesService.js'

const enderecoVazio = {
  rua: '',
  numero: '',
  bairro: '',
  cidade: '',
  estado: '',
  cep: '',
}

const formularioVazio = {
  nome: '',
  cnpj: '',
  tipo: 'EMPRESA',
  endereco: enderecoVazio,
}

function AgentesPainel() {
  const [agentes, setAgentes] = useState([])
  const [formulario, setFormulario] = useState(formularioVazio)
  const [credenciais, setCredenciais] = useState({ email: '', senha: '' })
  const [editandoId, setEditandoId] = useState('')
  const [carregando, setCarregando] = useState(true)
  const [salvando, setSalvando] = useState(false)
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    let ativo = true
    listarAgentes()
      .then((dados) => {
        if (ativo) setAgentes(dados)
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

  function atualizarEndereco(campo, valor) {
    setFormulario((atual) => ({
      ...atual,
      endereco: { ...atual.endereco, [campo]: valor },
    }))
  }

  function limpar() {
    setFormulario(formularioVazio)
    setCredenciais({ email: '', senha: '' })
    setEditandoId('')
  }

  function editar(agente) {
    setFormulario({
      ...agente,
      cnpj: agente.cnpj,
      endereco: { ...agente.endereco },
    })
    setEditandoId(agente.id)
    setErro('')
    setAviso('')
  }

  async function salvar(event) {
    event.preventDefault()
    setErro('')
    setAviso('')
    setSalvando(true)
    try {
      const salvo = await salvarAgente(
        {
          ...formulario,
          cnpj: formulario.cnpj.replace(/\D/g, ''),
        },
        editandoId,
        credenciais,
      )
      setAgentes((atuais) =>
        editandoId
          ? atuais.map((item) => (item.id === salvo.id ? salvo : item))
          : [...atuais, salvo],
      )
      setAviso(editandoId ? 'Agente atualizado.' : 'Agente cadastrado.')
      limpar()
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(agente) {
    if (!window.confirm(`Deseja excluir o cadastro de ${agente.nome}?`)) return
    setErro('')
    try {
      await excluirAgente(agente.id)
      setAgentes((atuais) => atuais.filter((item) => item.id !== agente.id))
      if (editandoId === agente.id) limpar()
      setAviso('Agente excluído.')
    } catch (error) {
      setErro(error.message)
    }
  }

  return (
    <>
      <section className="painel">
        <h2>{editandoId ? 'Editar agente' : 'Cadastrar agente'}</h2>
        <form onSubmit={salvar}>
          <div className="grade">
            <label>
              Nome
              <input required value={formulario.nome} onChange={(event) => atualizar('nome', event.target.value)} />
            </label>
            <label>
              CNPJ
              <input required inputMode="numeric" maxLength={14} pattern="[0-9]{14}" title="Informe os 14 números do CNPJ." value={formulario.cnpj} onChange={(event) => atualizar('cnpj', event.target.value.replace(/\D/g, '').slice(0, 14))} />
            </label>
            <label className="campo-largo">
              Tipo
              <select value={formulario.tipo} onChange={(event) => atualizar('tipo', event.target.value)}>
                <option value="EMPRESA">Empresa</option>
                <option value="BANCO">Banco</option>
              </select>
            </label>
            {!editandoId && (
              <>
                <label>
                  E-mail de acesso
                  <input required type="email" autoComplete="email" value={credenciais.email} onChange={(event) => setCredenciais((atual) => ({ ...atual, email: event.target.value }))} />
                </label>
                <label>
                  Senha inicial
                  <input required type="password" minLength={8} autoComplete="new-password" value={credenciais.senha} onChange={(event) => setCredenciais((atual) => ({ ...atual, senha: event.target.value }))} />
                </label>
              </>
            )}
            <h3 className="campo-largo">Endereço</h3>
            <EnderecoCampos endereco={formulario.endereco} onChange={atualizarEndereco} />
          </div>
          {erro && <p className="mensagem erro" role="alert">{erro}</p>}
          {aviso && <p className="mensagem sucesso" role="status">{aviso}</p>}
          <div className="acoes-formulario">
            <button className="botao-principal" disabled={salvando} type="submit">
              {salvando ? 'Salvando...' : editandoId ? 'Salvar alterações' : 'Cadastrar agente'}
            </button>
            {editandoId && <button className="botao-secundario" type="button" onClick={limpar}>Cancelar</button>}
          </div>
        </form>
      </section>

      <section className="painel">
        <div className="titulo-lista"><h2>Agentes cadastrados</h2><span>{agentes.length}</span></div>
        {carregando ? <p>Carregando agentes...</p> : agentes.length === 0 ? (
          <p className="vazio">Nenhum agente cadastrado.</p>
        ) : (
          <div className="tabela-wrapper">
            <table>
              <thead><tr><th>Nome</th><th>CNPJ</th><th>Tipo</th><th>Ações</th></tr></thead>
              <tbody>
                {agentes.map((agente) => (
                  <tr key={agente.id}>
                    <td>{agente.nome}</td><td>{agente.cnpj}</td><td>{agente.tipo === 'BANCO' ? 'Banco' : 'Empresa'}</td>
                    <td className="acoes-tabela">
                      <button className="botao-secundario" type="button" onClick={() => editar(agente)}>Editar</button>
                      <button className="botao-perigo" type="button" onClick={() => excluir(agente)}>Excluir</button>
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

export default AgentesPainel
