import { useState } from 'react'
import { api, useDados } from '../api.js'
import { SITUACAO_PERIODO, data, situacaoDaOferta } from '../formatar.js'

const NOVO_CURRICULO = { semestre: '', inicioMatriculas: '', fimMatriculas: '' }

export default function Curriculo({ avisar }) {
  const curriculos = useDados('/api/curriculos')
  const [escolhidoId, setEscolhidoId] = useState('')
  const [novo, setNovo] = useState(NOVO_CURRICULO)
  const [salvando, setSalvando] = useState(false)

  function alterar(campo) {
    return (evento) => setNovo({ ...novo, [campo]: evento.target.value })
  }

  async function gerar(evento) {
    evento.preventDefault()
    setSalvando(true)
    try {
      const criado = await api.post('/api/curriculos', novo)
      avisar(`Currículo ${criado.semestre} gerado. Agora adicione as disciplinas do semestre.`)
      setNovo(NOVO_CURRICULO)
      setEscolhidoId(criado.id)
      curriculos.recarregar()
    } catch (erro) {
      avisar(erro.message, true)
    }
    setSalvando(false)
  }

  const lista = curriculos.dados ?? []
  const curriculo = lista.find((item) => item.id === escolhidoId) ?? lista[0]

  let conteudo
  if (!curriculos.dados) {
    conteudo = (
      <p className={curriculos.erro ? 'mensagem mensagem--erro' : 'mensagem'}>{curriculos.erro || 'Carregando…'}</p>
    )
  } else if (!curriculo) {
    conteudo = <p className="mensagem">Nenhum currículo ainda. Gere o primeiro no formulário acima.</p>
  } else {
    const situacao = SITUACAO_PERIODO[curriculo.situacao]
    conteudo = (
      <>
        <div className="secao__cabecalho">
          <div>
            <h2>Currículo {curriculo.semestre}</h2>
            <p className="sub">
              <span className={`selo selo--${situacao.cor}`}>{situacao.texto}</span> Período de matrículas:{' '}
              {data(curriculo.inicioMatriculas)} a {data(curriculo.fimMatriculas)}
            </p>
          </div>
          {lista.length > 1 && (
            <label className="campo campo--curto">
              Semestre
              <select value={curriculo.id} onChange={(evento) => setEscolhidoId(evento.target.value)}>
                {lista.map((item) => (
                  <option key={item.id} value={item.id}>
                    {item.semestre}
                  </option>
                ))}
              </select>
            </label>
          )}
        </div>
        <Ofertas key={curriculo.id} curriculo={curriculo} avisar={avisar} aoMudar={curriculos.recarregar} />
      </>
    )
  }

  return (
    <>
      <section className="faixa">
        <p className="etiqueta">secretaria acadêmica</p>
        <h1>Currículo do semestre</h1>
        <p className="sub">
          Gere o currículo de cada semestre, defina o período de matrículas e escolha as disciplinas ofertadas e o
          professor de cada uma.
        </p>
      </section>

      <section className="secao">
        <h2>Gerar currículo</h2>
        <form className="formulario" onSubmit={gerar}>
          <label className="campo campo--curto">
            Semestre
            <input
              value={novo.semestre}
              onChange={alterar('semestre')}
              placeholder="2027/1"
              pattern="\d{4}/[12]"
              title="Use o formato AAAA/1 ou AAAA/2"
              required
            />
          </label>
          <label className="campo">
            Início das matrículas
            <input type="date" value={novo.inicioMatriculas} onChange={alterar('inicioMatriculas')} required />
          </label>
          <label className="campo">
            Fim das matrículas
            <input type="date" value={novo.fimMatriculas} onChange={alterar('fimMatriculas')} required />
          </label>
          <button type="submit" className="botao" disabled={salvando}>
            {salvando ? 'Gerando…' : 'Gerar currículo'}
          </button>
        </form>
      </section>

      <section className="secao">{conteudo}</section>
    </>
  )
}

function Ofertas({ curriculo, avisar, aoMudar }) {
  const ofertas = useDados(`/api/curriculos/${curriculo.id}/ofertas`)
  const disciplinas = useDados('/api/disciplinas')
  const professores = useDados('/api/professores')
  const [nova, setNova] = useState({ disciplinaId: '', professorId: '' })
  const [ocupado, setOcupado] = useState(false)

  async function executar(acao, mensagemDeSucesso) {
    setOcupado(true)
    let deuCerto = false
    try {
      await acao()
      avisar(mensagemDeSucesso)
      deuCerto = true
    } catch (erro) {
      avisar(erro.message, true)
    }
    setOcupado(false)
    ofertas.recarregar()
    aoMudar()
    return deuCerto
  }

  async function adicionar(evento) {
    evento.preventDefault()
    const disciplina = disciplinas.dados.find((item) => item.id === nova.disciplinaId)
    const deuCerto = await executar(
      () => api.post(`/api/curriculos/${curriculo.id}/ofertas`, nova),
      `${disciplina.codigo} adicionada ao currículo.`,
    )
    if (deuCerto) setNova({ disciplinaId: '', professorId: '' })
  }

  function remover(oferta) {
    if (!window.confirm(`Remover ${oferta.codigo} · ${oferta.nome} do currículo?`)) return
    executar(
      () => api.delete(`/api/curriculos/${curriculo.id}/ofertas/${oferta.id}`),
      `${oferta.codigo} removida do currículo.`,
    )
  }

  function encerrar() {
    const confirmou = window.confirm(
      'Encerrar o período de matrículas? Disciplinas com menos de 3 alunos serão canceladas e isso não pode ser desfeito.',
    )
    if (!confirmou) return
    executar(
      () => api.post(`/api/curriculos/${curriculo.id}/encerramento`),
      'Período encerrado. Veja na tabela quais disciplinas ficaram ativas e quais foram canceladas.',
    )
  }

  if (!ofertas.dados) {
    return <p className={ofertas.erro ? 'mensagem mensagem--erro' : 'mensagem'}>{ofertas.erro || 'Carregando…'}</p>
  }

  const jaOfertadas = ofertas.dados.map((oferta) => oferta.disciplinaId)
  const disponiveis = (disciplinas.dados ?? []).filter((disciplina) => !jaOfertadas.includes(disciplina.id))
  const podeEncerrar = curriculo.situacao === 'ABERTO' || curriculo.situacao === 'AGUARDANDO_ENCERRAMENTO'

  return (
    <>
      {curriculo.encerrado ? (
        <p className="nota">O período foi encerrado: a lista de disciplinas não pode mais ser alterada.</p>
      ) : (
        <form className="formulario" onSubmit={adicionar}>
          <label className="campo">
            Disciplina
            <select
              value={nova.disciplinaId}
              onChange={(evento) => setNova({ ...nova, disciplinaId: evento.target.value })}
              required
            >
              <option value="">{disponiveis.length ? 'Selecione…' : 'Todas as disciplinas já foram ofertadas'}</option>
              {disponiveis.map((disciplina) => (
                <option key={disciplina.id} value={disciplina.id}>
                  {disciplina.codigo} · {disciplina.nome}
                </option>
              ))}
            </select>
          </label>
          <label className="campo">
            Professor
            <select
              value={nova.professorId}
              onChange={(evento) => setNova({ ...nova, professorId: evento.target.value })}
              required
            >
              <option value="">Selecione…</option>
              {(professores.dados ?? []).map((professor) => (
                <option key={professor.id} value={professor.id}>
                  {professor.nome}
                </option>
              ))}
            </select>
          </label>
          <button type="submit" className="botao" disabled={ocupado || disponiveis.length === 0}>
            Adicionar disciplina
          </button>
        </form>
      )}

      {ofertas.dados.length === 0 ? (
        <p className="mensagem">Nenhuma disciplina neste currículo ainda.</p>
      ) : (
        <div className="tabela-rolagem">
          <table className="tabela">
            <thead>
              <tr>
                <th>Disciplina</th>
                <th>Professor</th>
                <th>Inscritos</th>
                <th>Situação</th>
                <th className="numero">Ação</th>
              </tr>
            </thead>
            <tbody>
              {ofertas.dados.map((oferta) => {
                const situacao = situacaoDaOferta(oferta)
                return (
                  <tr key={oferta.id}>
                    <td>
                      <strong>{oferta.codigo}</strong> · {oferta.nome}
                    </td>
                    <td>{oferta.professorNome}</td>
                    <td>{oferta.totalInscritos} / 60</td>
                    <td>
                      <span className={`selo selo--${situacao.cor}`}>{situacao.texto}</span>
                    </td>
                    <td className="numero">
                      {!curriculo.encerrado && oferta.totalInscritos === 0 ? (
                        <button
                          type="button"
                          className="botao-link perigo"
                          disabled={ocupado}
                          onClick={() => remover(oferta)}
                        >
                          Remover
                        </button>
                      ) : (
                        '—'
                      )}
                    </td>
                  </tr>
                )
              })}
            </tbody>
          </table>
        </div>
      )}

      {podeEncerrar && (
        <div className="banner">
          <div>
            <h2>Encerrar o período de matrículas?</h2>
            <p>Disciplinas com 3 alunos ou mais ficam ativas. As demais são canceladas e saem da cobrança.</p>
          </div>
          <button type="button" className="botao branco" disabled={ocupado} onClick={encerrar}>
            Encerrar período
          </button>
        </div>
      )}
    </>
  )
}
