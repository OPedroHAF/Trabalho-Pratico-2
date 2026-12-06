import { useState } from 'react'
import ClienteForm from './ClienteForm.jsx'
import EnderecoCampos from './EnderecoCampos.jsx'
import { somenteDigitos } from '../utils/entradaNumerica.js'

const formularioAgenteInicial = {
  chaveProvisionamento: '',
  email: '',
  senha: '',
  agente: {
    nome: '',
    cnpj: '',
    tipo: 'EMPRESA',
    endereco: {
      rua: '',
      numero: '',
      bairro: '',
      cidade: '',
      estado: '',
      cep: '',
    },
  },
}

function Autenticacao({
  formularioCliente,
  credenciaisCliente,
  salvando,
  erro,
  onLogin,
  onRegistrarCliente,
  onRegistrarAgente,
  onClienteChange,
  onEnderecoClienteChange,
  onRendimentoClienteChange,
  onCredenciaisClienteChange,
}) {
  const [modo, setModo] = useState('entrar')
  const [login, setLogin] = useState({ email: '', senha: '' })
  const [cadastroAgente, setCadastroAgente] = useState(formularioAgenteInicial)

  function atualizarLogin(campo, valor) {
    setLogin((atual) => ({ ...atual, [campo]: valor }))
  }

  function atualizarAgente(campo, valor) {
    setCadastroAgente((atual) => ({ ...atual, [campo]: valor }))
  }

  function atualizarPerfilAgente(campo, valor) {
    setCadastroAgente((atual) => ({
      ...atual,
      agente: { ...atual.agente, [campo]: valor },
    }))
  }

  function atualizarEnderecoAgente(campo, valor) {
    setCadastroAgente((atual) => ({
      ...atual,
      agente: {
        ...atual.agente,
        endereco: { ...atual.agente.endereco, [campo]: valor },
      },
    }))
  }

  function enviarCadastroAgente(event) {
    event.preventDefault()
    onRegistrarAgente(cadastroAgente)
  }

  return (
    <main className="app app-autenticacao">
      <header className="cabecalho">
        <p className="sobretitulo">Aluguel de automóveis</p>
        <h1>Acesse sua conta</h1>
        <p>Entre para acompanhar os cadastros do sistema.</p>
      </header>

      <nav className="alternador-autenticacao" aria-label="Acesso">
        <button
          className={modo === 'entrar' ? 'selecionado' : ''}
          type="button"
          onClick={() => setModo('entrar')}
        >
          Entrar
        </button>
        <button
          className={modo === 'cliente' ? 'selecionado' : ''}
          type="button"
          onClick={() => setModo('cliente')}
        >
          Criar conta de cliente
        </button>
        <button
          className={modo === 'agente' ? 'selecionado' : ''}
          type="button"
          onClick={() => setModo('agente')}
        >
          Cadastro de agente
        </button>
      </nav>

      {modo === 'entrar' && (
        <section className="painel">
          <h2>Entrar</h2>
          <form
            className="formulario-autenticacao"
            onSubmit={(event) => {
              event.preventDefault()
              onLogin(login)
            }}
          >
            <label>
              E-mail
              <input
                autoComplete="email"
                required
                type="email"
                value={login.email}
                onChange={(event) => atualizarLogin('email', event.target.value)}
              />
            </label>
            <label>
              Senha
              <input
                autoComplete="current-password"
                required
                type="password"
                value={login.senha}
                onChange={(event) => atualizarLogin('senha', event.target.value)}
              />
            </label>
            {erro && (
              <p className="mensagem erro" role="alert">
                {erro}
              </p>
            )}
            <button className="botao-principal" type="submit" disabled={salvando}>
              {salvando ? 'Aguarde...' : 'Entrar'}
            </button>
          </form>
        </section>
      )}

      {modo === 'cliente' && (
        <ClienteForm
          formulario={formularioCliente}
          credenciais={credenciaisCliente}
          mostrarCredenciais
          titulo="Criar conta de cliente"
          salvando={salvando}
          erro={erro}
          onSubmit={onRegistrarCliente}
          onChange={onClienteChange}
          onEnderecoChange={onEnderecoClienteChange}
          onRendimentoChange={onRendimentoClienteChange}
          onCredenciaisChange={onCredenciaisClienteChange}
        />
      )}

      {modo === 'agente' && (
        <section className="painel">
          <h2>Criar conta de agente</h2>
          <p className="vazio">
            Para criar uma conta de agente, solicite o código de autorização ao
            responsável pelo sistema.
          </p>
          <form className="formulario-autenticacao" onSubmit={enviarCadastroAgente}>
            <label>
              Código de autorização
              <input
                required
                type="password"
                value={cadastroAgente.chaveProvisionamento}
                onChange={(event) =>
                  atualizarAgente('chaveProvisionamento', event.target.value)
                }
              />
            </label>
            <div className="grade">
              <label>
                E-mail
                <input
                  autoComplete="email"
                  required
                  type="email"
                  value={cadastroAgente.email}
                  onChange={(event) => atualizarAgente('email', event.target.value)}
                />
              </label>
              <label>
                Senha (mínimo 8 caracteres)
                <input
                  autoComplete="new-password"
                  minLength="8"
                  required
                  type="password"
                  value={cadastroAgente.senha}
                  onChange={(event) => atualizarAgente('senha', event.target.value)}
                />
              </label>
            </div>
            <div className="grade">
              <label>
                Nome
                <input
                  required
                  value={cadastroAgente.agente.nome}
                  onChange={(event) =>
                    atualizarPerfilAgente('nome', event.target.value)
                  }
                />
              </label>
              <label>
                CNPJ (14 números)
                <input
                  required
                  inputMode="numeric"
                  maxLength={14}
                  pattern="[0-9]{14}"
                  title="Informe os 14 números do CNPJ."
                  value={cadastroAgente.agente.cnpj}
                  onChange={(event) =>
                    atualizarPerfilAgente(
                      'cnpj',
                      somenteDigitos(event.target.value, 14),
                    )
                  }
                />
              </label>
              <label>
                Tipo de agente
                <select
                  value={cadastroAgente.agente.tipo}
                  onChange={(event) =>
                    atualizarPerfilAgente('tipo', event.target.value)
                  }
                >
                  <option value="EMPRESA">Empresa</option>
                  <option value="BANCO">Banco</option>
                </select>
              </label>
            </div>
            <h3>Endereço do agente</h3>
            <div className="grade">
              <EnderecoCampos
                endereco={cadastroAgente.agente.endereco}
                onChange={atualizarEnderecoAgente}
              />
            </div>
            {erro && (
              <p className="mensagem erro" role="alert">
                {erro}
              </p>
            )}
            <button className="botao-principal" type="submit" disabled={salvando}>
              {salvando ? 'Aguarde...' : 'Criar conta de agente'}
            </button>
          </form>
        </section>
      )}
    </main>
  )
}

export default Autenticacao
