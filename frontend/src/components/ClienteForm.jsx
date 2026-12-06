import EnderecoCampos from './EnderecoCampos.jsx'
import { somenteDigitos } from '../utils/entradaNumerica.js'

function ClienteForm({
  formulario,
  editando,
  salvando,
  titulo,
  mostrarCredenciais = false,
  mostrarCancelar = true,
  credenciais,
  erro,
  aviso,
  onSubmit,
  onChange,
  onEnderecoChange,
  onRendimentoChange,
  onCredenciaisChange,
  onCancel,
}) {
  function adicionarRendimento() {
    onChange('rendimentos', [
      ...formulario.rendimentos,
      { entidadeEmpregadora: '', valorRendimento: '' },
    ])
  }

  function removerRendimento(indice) {
    onChange(
      'rendimentos',
      formulario.rendimentos.filter((_, posicao) => posicao !== indice),
    )
  }

  return (
    <section className="painel">
      <h2>{titulo || (editando ? 'Editar cliente' : 'Novo cliente')}</h2>
      <form onSubmit={onSubmit}>
        {mostrarCredenciais && (
          <>
            <div className="grade">
              <label>
                E-mail
                <input
                  autoComplete="email"
                  required
                  type="email"
                  value={credenciais.email}
                  onChange={(event) =>
                    onCredenciaisChange('email', event.target.value)
                  }
                />
              </label>
              <label>
                Senha (mínimo 8 caracteres)
                <input
                  autoComplete="new-password"
                  minLength="8"
                  required
                  type="password"
                  value={credenciais.senha}
                  onChange={(event) =>
                    onCredenciaisChange('senha', event.target.value)
                  }
                />
              </label>
            </div>
          </>
        )}
        <div className="grade">
          <label>
            Nome
            <input
              required
              value={formulario.nome}
              onChange={(event) => onChange('nome', event.target.value)}
            />
          </label>
          <label>
            CPF (11 números)
            <input
              required
              inputMode="numeric"
              maxLength={11}
              pattern="[0-9]{11}"
              title="Informe os 11 números do CPF."
              value={formulario.cpf}
              onChange={(event) =>
                onChange('cpf', somenteDigitos(event.target.value, 11))
              }
            />
          </label>
          <label>
            RG (opcional)
            <input
              maxLength={20}
              value={formulario.rg}
              onChange={(event) => onChange('rg', event.target.value)}
            />
          </label>
          <label>
            Profissão
            <input
              required
              value={formulario.profissao}
              onChange={(event) => onChange('profissao', event.target.value)}
            />
          </label>
        </div>

        <h3>Endereço</h3>
        <div className="grade">
          <EnderecoCampos
            endereco={formulario.endereco}
            onChange={onEnderecoChange}
          />
        </div>

        <div className="titulo-rendimentos">
          <h3>Rendimentos</h3>
          <span>{formulario.rendimentos.length}/3</span>
        </div>
        {formulario.rendimentos.map((rendimento, indice) => (
          <div className="linha-rendimento" key={indice}>
            <label>
              Entidade empregadora
              <input
                required
                value={rendimento.entidadeEmpregadora}
                onChange={(event) =>
                  onRendimentoChange(
                    indice,
                    'entidadeEmpregadora',
                    event.target.value,
                  )
                }
              />
            </label>
            <label>
              Rendimento mensal (R$)
              <input
                required
                min="0"
                step="0.01"
                type="number"
                value={rendimento.valorRendimento}
                onChange={(event) =>
                  onRendimentoChange(
                    indice,
                    'valorRendimento',
                    event.target.value,
                  )
                }
              />
            </label>
            <button
              className="botao-secundario"
              type="button"
              onClick={() => removerRendimento(indice)}
              aria-label={`Remover rendimento ${indice + 1}`}
            >
              Remover
            </button>
          </div>
        ))}
        <button
          className="botao-secundario"
          type="button"
          onClick={adicionarRendimento}
          disabled={formulario.rendimentos.length >= 3}
        >
          Adicionar rendimento
        </button>

        {erro && (
          <p className="mensagem erro" role="alert">
            {erro}
          </p>
        )}
        {aviso && (
          <p className="mensagem sucesso" role="status">
            {aviso}
          </p>
        )}
        <div className="acoes-formulario">
          <button className="botao-principal" type="submit" disabled={salvando}>
            {salvando
              ? 'Salvando...'
              : mostrarCredenciais
                ? 'Criar conta e cadastrar'
              : editando
                ? 'Salvar alterações'
                : 'Cadastrar cliente'}
          </button>
          {editando && mostrarCancelar && (
            <button
              className="botao-secundario"
              type="button"
              onClick={onCancel}
              disabled={salvando}
            >
              Cancelar edição
            </button>
          )}
        </div>
      </form>
    </section>
  )
}

export default ClienteForm
