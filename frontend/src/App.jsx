import { useEffect, useState } from 'react'
import Autenticacao from './components/Autenticacao.jsx'
import ClienteForm from './components/ClienteForm.jsx'
import ClienteList from './components/ClienteList.jsx'
import { somenteDigitos } from './utils/entradaNumerica.js'
import {
  entrar,
  excluirCliente,
  listarClientes,
  obterUsuarioAtual,
  registrarAgente,
  registrarCliente,
  sair,
  salvarCliente,
} from './services/clientesService.js'
import './App.css'

function novoFormularioCliente() {
  return {
    nome: '',
    cpf: '',
    rg: '',
    profissao: '',
    endereco: {
      rua: '',
      numero: '',
      bairro: '',
      cidade: '',
      estado: '',
      cep: '',
    },
    rendimentos: [{ entidadeEmpregadora: '', valorRendimento: '' }],
  }
}

function prepararClienteParaFormulario(cliente) {
  return {
    ...cliente,
    cpf: somenteDigitos(cliente.cpf, 11),
    rg: cliente.rg ?? '',
    endereco: {
      ...cliente.endereco,
      cep: somenteDigitos(cliente.endereco.cep, 8),
    },
    rendimentos: (cliente.rendimentos ?? []).map((rendimento) => ({
      ...rendimento,
      valorRendimento: String(rendimento.valorRendimento),
    })),
  }
}

function App() {
  const [formulario, setFormulario] = useState(novoFormularioCliente)
  const [credenciais, setCredenciais] = useState({ email: '', senha: '' })
  const [usuario, setUsuario] = useState(null)
  const [clientes, setClientes] = useState([])
  const [verificandoSessao, setVerificandoSessao] = useState(true)
  const [carregandoClientes, setCarregandoClientes] = useState(false)
  const [salvando, setSalvando] = useState(false)
  const [removendoId, setRemovendoId] = useState('')
  const [editandoId, setEditandoId] = useState('')
  const [erro, setErro] = useState('')
  const [aviso, setAviso] = useState('')

  useEffect(() => {
    let ativo = true

    async function iniciar() {
      try {
        const usuarioAtual = await obterUsuarioAtual()
        if (!ativo) return
        if (usuarioAtual) await carregarDadosUsuario(usuarioAtual, () => ativo)
      } catch (error) {
        if (ativo) setErro(error.message)
      } finally {
        if (ativo) setVerificandoSessao(false)
      }
    }

    iniciar()
    return () => {
      ativo = false
    }
  }, [])

  async function carregarDadosUsuario(usuarioAtual, estaAtivo = () => true) {
    setUsuario(usuarioAtual)
    setErro('')
    setCarregandoClientes(true)
    try {
      const dados = await listarClientes()
      if (!estaAtivo()) return
      setClientes(dados)
      if (usuarioAtual.perfil === 'CLIENTE' && dados.length > 0) {
        const cliente = dados[0]
        setEditandoId(cliente.id)
        setFormulario(prepararClienteParaFormulario(cliente))
      } else {
        setEditandoId('')
        setFormulario(novoFormularioCliente())
      }
    } catch (error) {
      if (estaAtivo()) setErro(error.message)
    } finally {
      if (estaAtivo()) setCarregandoClientes(false)
    }
  }

  function atualizarCampo(campo, valor) {
    setFormulario((atual) => ({ ...atual, [campo]: valor }))
  }

  function atualizarEndereco(campo, valor) {
    setFormulario((atual) => ({
      ...atual,
      endereco: { ...atual.endereco, [campo]: valor },
    }))
  }

  function atualizarRendimento(indice, campo, valor) {
    setFormulario((atual) => ({
      ...atual,
      rendimentos: atual.rendimentos.map((rendimento, posicao) =>
        posicao === indice ? { ...rendimento, [campo]: valor } : rendimento,
      ),
    }))
  }

  function iniciarEdicao(cliente) {
    setEditandoId(cliente.id)
    setErro('')
    setAviso('')
    setFormulario(prepararClienteParaFormulario(cliente))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  function cancelarEdicao() {
    setEditandoId('')
    setFormulario(novoFormularioCliente())
    setErro('')
    setAviso('')
  }

  async function iniciarSessao(acesso) {
    setErro('')
    setSalvando(true)
    try {
      const usuarioAtual = await entrar(acesso)
      await carregarDadosUsuario(usuarioAtual)
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function cadastrarContaCliente(event) {
    event.preventDefault()
    setErro('')
    setSalvando(true)
    try {
      await registrarCliente({
        ...credenciais,
        cliente: {
          ...formulario,
          rendimentos: formulario.rendimentos.map((rendimento) => ({
            ...rendimento,
            valorRendimento: Number(rendimento.valorRendimento),
          })),
        },
      })
      await iniciarSessao(credenciais)
      setCredenciais({ email: '', senha: '' })
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function cadastrarContaAgente(cadastro) {
    setErro('')
    setSalvando(true)
    try {
      await registrarAgente(cadastro)
      await iniciarSessao({ email: cadastro.email, senha: cadastro.senha })
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function salvar(event) {
    event.preventDefault()
    setErro('')
    setAviso('')
    setSalvando(true)
    const editando = Boolean(editandoId)
    const cliente = {
      ...formulario,
      rendimentos: formulario.rendimentos.map((rendimento) => ({
        ...rendimento,
        valorRendimento: Number(rendimento.valorRendimento),
      })),
    }

    try {
      const clienteSalvo = await salvarCliente(cliente, editandoId)
      setClientes((atuais) =>
        editando
          ? atuais.map((item) =>
              item.id === clienteSalvo.id ? clienteSalvo : item,
            )
          : [...atuais, clienteSalvo],
      )
      if (editando || usuario.perfil === 'CLIENTE') {
        setFormulario(prepararClienteParaFormulario(clienteSalvo))
        setEditandoId(clienteSalvo.id)
      } else {
        setFormulario(novoFormularioCliente())
        setEditandoId('')
      }
      setAviso(editando ? 'Cliente atualizado com sucesso.' : 'Cliente cadastrado com sucesso.')
    } catch (error) {
      setErro(error.message)
    } finally {
      setSalvando(false)
    }
  }

  async function excluir(cliente) {
    if (!window.confirm(`Deseja excluir o cadastro de ${cliente.nome}?`)) return

    setErro('')
    setAviso('')
    setRemovendoId(cliente.id)
    try {
      await excluirCliente(cliente.id)
      if (usuario.perfil === 'CLIENTE') {
        await sair()
        setUsuario(null)
        setClientes([])
        setEditandoId('')
        setFormulario(novoFormularioCliente())
      } else {
        setClientes((atuais) => atuais.filter((item) => item.id !== cliente.id))
        if (editandoId === cliente.id) cancelarEdicao()
        setAviso('Cliente excluído com sucesso.')
      }
    } catch (error) {
      setErro(error.message)
    } finally {
      setRemovendoId('')
    }
  }

  async function encerrarSessao() {
    setErro('')
    try {
      await sair()
      setUsuario(null)
      setClientes([])
      setEditandoId('')
      setFormulario(novoFormularioCliente())
    } catch (error) {
      setErro(error.message)
    }
  }

  function atualizarCredenciais(campo, valor) {
    setCredenciais((atuais) => ({ ...atuais, [campo]: valor }))
  }

  if (verificandoSessao) {
    return <main className="app">Verificando sessão...</main>
  }

  if (!usuario) {
    return (
      <Autenticacao
        formularioCliente={formulario}
        credenciaisCliente={credenciais}
        salvando={salvando}
        erro={erro}
        onLogin={iniciarSessao}
        onRegistrarCliente={cadastrarContaCliente}
        onRegistrarAgente={cadastrarContaAgente}
        onClienteChange={atualizarCampo}
        onEnderecoClienteChange={atualizarEndereco}
        onRendimentoClienteChange={atualizarRendimento}
        onCredenciaisClienteChange={atualizarCredenciais}
      />
    )
  }

  return (
    <main className="app">
      <header className="cabecalho">
        <p className="sobretitulo">Aluguel de automóveis</p>
        <h1>{usuario.perfil === 'CLIENTE' ? 'Meu cadastro' : 'Clientes'}</h1>
        <p>
          Conta: {usuario.email} ·{' '}
          {{
            CLIENTE: 'Cliente',
            AGENTE: 'Agente',
            ADMIN: 'Administrador',
          }[usuario.perfil] ?? 'Usuário'}
        </p>
        <button className="botao-secundario botao-sair" type="button" onClick={encerrarSessao}>
          Sair
        </button>
      </header>

      {usuario.perfil !== 'CLIENTE' && (
        <ClienteForm
          formulario={formulario}
          editando={Boolean(editandoId)}
          salvando={salvando}
          erro={erro}
          aviso={aviso}
          onSubmit={salvar}
          onChange={atualizarCampo}
          onEnderecoChange={atualizarEndereco}
          onRendimentoChange={atualizarRendimento}
          onCancel={cancelarEdicao}
        />
      )}

      {usuario.perfil === 'CLIENTE' && (
        <ClienteForm
          formulario={formulario}
          editando
          mostrarCancelar={false}
          titulo="Meus dados"
          salvando={salvando}
          erro={erro}
          aviso={aviso}
          onSubmit={salvar}
          onChange={atualizarCampo}
          onEnderecoChange={atualizarEndereco}
          onRendimentoChange={atualizarRendimento}
          onCancel={cancelarEdicao}
        />
      )}

      <ClienteList
        clientes={clientes}
        carregando={carregandoClientes}
        removendoId={removendoId}
        podeExcluir
        onEdit={iniciarEdicao}
        onDelete={excluir}
      />
    </main>
  )
}

export default App
