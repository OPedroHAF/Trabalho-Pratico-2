import { useEffect, useState } from 'react'

const estados = [
  { sigla: 'AC', nome: 'Acre' },
  { sigla: 'AL', nome: 'Alagoas' },
  { sigla: 'AP', nome: 'Amapá' },
  { sigla: 'AM', nome: 'Amazonas' },
  { sigla: 'BA', nome: 'Bahia' },
  { sigla: 'CE', nome: 'Ceará' },
  { sigla: 'DF', nome: 'Distrito Federal' },
  { sigla: 'ES', nome: 'Espírito Santo' },
  { sigla: 'GO', nome: 'Goiás' },
  { sigla: 'MA', nome: 'Maranhão' },
  { sigla: 'MT', nome: 'Mato Grosso' },
  { sigla: 'MS', nome: 'Mato Grosso do Sul' },
  { sigla: 'MG', nome: 'Minas Gerais' },
  { sigla: 'PA', nome: 'Pará' },
  { sigla: 'PB', nome: 'Paraíba' },
  { sigla: 'PR', nome: 'Paraná' },
  { sigla: 'PE', nome: 'Pernambuco' },
  { sigla: 'PI', nome: 'Piauí' },
  { sigla: 'RJ', nome: 'Rio de Janeiro' },
  { sigla: 'RN', nome: 'Rio Grande do Norte' },
  { sigla: 'RS', nome: 'Rio Grande do Sul' },
  { sigla: 'RO', nome: 'Rondônia' },
  { sigla: 'RR', nome: 'Roraima' },
  { sigla: 'SC', nome: 'Santa Catarina' },
  { sigla: 'SP', nome: 'São Paulo' },
  { sigla: 'SE', nome: 'Sergipe' },
  { sigla: 'TO', nome: 'Tocantins' },
]

function EnderecoCampos({ endereco, onChange }) {
  const [resultadoMunicipios, setResultadoMunicipios] = useState(null)
  const [tentativa, setTentativa] = useState(0)

  useEffect(() => {
    if (!endereco.estado) return

    const controlador = new AbortController()
    const estado = endereco.estado
    const tentativaAtual = tentativa

    async function carregarMunicipios() {
      try {
        const resposta = await fetch(
          `https://servicodados.ibge.gov.br/api/v1/localidades/estados/${estado}/municipios?orderBy=nome`,
          { signal: controlador.signal },
        )
        if (!resposta.ok) {
          throw new Error('Falha ao carregar cidades.')
        }

        const dados = await resposta.json()
        if (!Array.isArray(dados)) {
          throw new Error('Resposta inválida ao carregar cidades.')
        }

        setResultadoMunicipios({
          estado,
          tentativa: tentativaAtual,
          municipios: dados,
          erro: false,
        })
      } catch (error) {
        if (error.name !== 'AbortError') {
          setResultadoMunicipios({
            estado,
            tentativa: tentativaAtual,
            municipios: [],
            erro: true,
          })
        }
      }
    }

    carregarMunicipios()
    return () => controlador.abort()
  }, [endereco.estado, tentativa])

  const resultadoAtual =
    resultadoMunicipios?.estado === endereco.estado &&
    resultadoMunicipios?.tentativa === tentativa
      ? resultadoMunicipios
      : null
  const municipios = resultadoAtual?.municipios ?? []
  const carregandoMunicipios = Boolean(endereco.estado) && !resultadoAtual
  const erroMunicipios = resultadoAtual?.erro ?? false

  function atualizarEstado(event) {
    onChange('estado', event.target.value)
    onChange('cidade', '')
  }

  const cidadeAtualDisponivel = municipios.some(
    (municipio) => municipio.nome === endereco.cidade,
  )

  return (
    <>
      <label className="campo-largo">
        Rua
        <input
          required
          autoComplete="address-line1"
          value={endereco.rua}
          onChange={(event) => onChange('rua', event.target.value)}
        />
      </label>
      <label>
        Número
        <input
          required
          value={endereco.numero}
          onChange={(event) => onChange('numero', event.target.value)}
        />
      </label>
      <label>
        Bairro
        <input
          required
          value={endereco.bairro}
          onChange={(event) => onChange('bairro', event.target.value)}
        />
      </label>
      <label>
        Estado
        <select required value={endereco.estado} onChange={atualizarEstado}>
          <option value="">Selecione um estado</option>
          {estados.map((estado) => (
            <option key={estado.sigla} value={estado.sigla}>
              {estado.nome}
            </option>
          ))}
        </select>
      </label>
      <label>
        Cidade
        <select
          required
          value={endereco.cidade}
          disabled={
            !endereco.estado ||
            carregandoMunicipios ||
            erroMunicipios ||
            !resultadoAtual
          }
          onChange={(event) => onChange('cidade', event.target.value)}
        >
          <option value="">
            {carregandoMunicipios
              ? 'Carregando cidades...'
              : endereco.estado
                ? 'Selecione uma cidade'
                : 'Selecione o estado primeiro'}
          </option>
          {endereco.cidade && !cidadeAtualDisponivel && (
            <option value={endereco.cidade}>{endereco.cidade}</option>
          )}
          {municipios.map((municipio) => (
            <option key={municipio.id} value={municipio.nome}>
              {municipio.nome}
            </option>
          ))}
        </select>
      </label>
      {erroMunicipios && (
        <div className="campo-largo">
          <p className="mensagem erro" role="alert">
            Não foi possível carregar as cidades. Verifique sua conexão e tente
            novamente.
          </p>
          <button
            className="botao-secundario"
            type="button"
            onClick={() => setTentativa((atual) => atual + 1)}
          >
            Tentar novamente
          </button>
        </div>
      )}
      <label>
        CEP
        <input
          required
          inputMode="numeric"
          maxLength={8}
          pattern="[0-9]{8}"
          title="Informe os 8 números do CEP."
          value={endereco.cep}
          onChange={(event) =>
            onChange(
              'cep',
              event.target.value.replace(/\D/g, '').slice(0, 8),
            )
          }
        />
      </label>
    </>
  )
}

export default EnderecoCampos
