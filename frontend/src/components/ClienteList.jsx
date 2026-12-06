function ClienteList({
  clientes,
  carregando,
  removendoId,
  podeExcluir,
  onEdit,
  onDelete,
}) {
  return (
    <section className="painel">
      <div className="titulo-lista">
        <h2>Clientes cadastrados</h2>
        <span>{clientes.length}</span>
      </div>
      {carregando ? (
        <p>Carregando clientes...</p>
      ) : clientes.length === 0 ? (
        <p className="vazio">Nenhum cliente cadastrado ainda.</p>
      ) : (
        <div className="tabela-wrapper">
          <table>
            <thead>
              <tr>
                <th>Nome</th>
                <th>CPF</th>
                <th>Profissão</th>
                <th>Rendimentos</th>
                <th>Ações</th>
              </tr>
            </thead>
            <tbody>
              {clientes.map((cliente) => (
                <tr key={cliente.id}>
                  <td>{cliente.nome}</td>
                  <td>{cliente.cpf}</td>
                  <td>{cliente.profissao}</td>
                  <td>{cliente.rendimentos?.length ?? 0}</td>
                  <td className="acoes-tabela">
                    <button
                      className="botao-secundario"
                      type="button"
                      onClick={() => onEdit(cliente)}
                      disabled={Boolean(removendoId)}
                    >
                      Editar
                    </button>
                    {podeExcluir && (
                      <button
                        className="botao-perigo"
                        type="button"
                        onClick={() => onDelete(cliente)}
                        disabled={Boolean(removendoId)}
                      >
                        {removendoId === cliente.id ? 'Excluindo...' : 'Excluir'}
                      </button>
                    )}
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </section>
  )
}

export default ClienteList
