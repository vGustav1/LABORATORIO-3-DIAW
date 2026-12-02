import { useState } from 'react'
import { api, useDados } from '../api.js'
import { TIPO_MATRICULA, data, moeda } from '../formatar.js'

const LIMITE = { OBRIGATORIA: 4, OPTATIVA: 2 }

export default function Aluno({ usuario, avisar }) {
  const curriculos = useDados('/api/aluno/curriculos')
  const ofertas = useDados('/api/aluno/ofertas')
  const matriculas = useDados('/api/aluno/matriculas')
  const [ocupado, setOcupado] = useState(false)

  async function executar(acao, mensagemDeSucesso) {
    setOcupado(true)
    try {
      await acao()
      avisar(mensagemDeSucesso)
    } catch (erro) {
      avisar(erro.message, true)
    }
    setOcupado(false)
    curriculos.recarregar()
    ofertas.recarregar()
    matriculas.recarregar()
  }

  function matricular(oferta, tipo) {
    executar(
      () => api.post('/api/aluno/matriculas', { ofertaId: oferta.id, tipo }),
      `Matrícula feita em ${oferta.codigo} · ${oferta.nome} (${TIPO_MATRICULA[tipo]}).`,
    )
  }

  function cancelar(matricula, oferta) {
    if (!window.confirm(`Cancelar sua matrícula em ${oferta.codigo} · ${oferta.nome}?`)) return
    executar(() => api.delete(`/api/aluno/matriculas/${matricula.id}`), `Matrícula em ${oferta.codigo} cancelada.`)
  }

  const cabecalho = (
    <section className="faixa">
      <p className="etiqueta">área do aluno</p>
      <h1>Olá, {usuario.nome.split(' ')[0]}!</h1>
      <p className="sub">
        Escolha até 4 disciplinas obrigatórias (1ª opção) e 2 optativas por semestre. Ao fim do período, disciplinas com
        menos de 3 alunos são canceladas.
      </p>
    </section>
  )

  if (!curriculos.dados || !ofertas.dados || !matriculas.dados) {
    const erro = curriculos.erro || ofertas.erro || matriculas.erro
    return (
      <>
        {cabecalho}
        <p className={erro ? 'mensagem mensagem--erro' : 'mensagem'}>{erro || 'Carregando…'}</p>
      </>
    )
  }

  if (curriculos.dados.length === 0) {
    return (
      <>
        {cabecalho}
        <p className="mensagem">
          Nenhum período de matrículas aberto no momento. Quando a secretaria abrir, as disciplinas aparecem aqui.
        </p>
      </>
    )
  }

  const minhas = matriculas.dados
    .map((matricula) => ({ matricula, oferta: ofertas.dados.find((oferta) => oferta.id === matricula.ofertaId) }))
    .filter((item) => item.oferta)
  const total = minhas.reduce((soma, item) => soma + Number(item.oferta.valor), 0)

  return (
    <>
      {cabecalho}

      {curriculos.dados.map((curriculo) => {
        const doSemestre = minhas.filter((item) => item.oferta.curriculoId === curriculo.id)
        const quantas = (tipo) => doSemestre.filter((item) => item.matricula.tipo === tipo).length
        const obrigatorias = quantas('OBRIGATORIA')
        const optativas = quantas('OPTATIVA')
        const ofertasDoSemestre = ofertas.dados.filter((oferta) => oferta.curriculoId === curriculo.id)

        return (
          <section className="secao" key={curriculo.id}>
            <div className="secao__cabecalho">
              <div>
                <h2>Disciplinas de {curriculo.semestre}</h2>
                <p className="sub">
                  Matrículas abertas de {data(curriculo.inicioMatriculas)} a {data(curriculo.fimMatriculas)}
                </p>
              </div>
              <div className="contadores">
                <p className="contador">
                  <strong>
                    {obrigatorias} de {LIMITE.OBRIGATORIA}
                  </strong>
                  obrigatórias
                </p>
                <p className="contador">
                  <strong>
                    {optativas} de {LIMITE.OPTATIVA}
                  </strong>
                  optativas
                </p>
              </div>
            </div>

            {ofertasDoSemestre.length === 0 ? (
              <p className="mensagem">Nenhuma disciplina ofertada neste semestre ainda.</p>
            ) : (
              <div className="grade">
                {ofertasDoSemestre.map((oferta) => (
                  <CartaoDisciplina
                    key={oferta.id}
                    oferta={oferta}
                    minhaMatricula={doSemestre.find((item) => item.oferta.id === oferta.id)?.matricula}
                    podeObrigatoria={obrigatorias < LIMITE.OBRIGATORIA}
                    podeOptativa={optativas < LIMITE.OPTATIVA}
                    ocupado={ocupado}
                    aoMatricular={matricular}
                  />
                ))}
              </div>
            )}
          </section>
        )
      })}

      <section className="secao">
        <div className="secao__cabecalho">
          <div>
            <h2>Minhas matrículas</h2>
            <p className="sub">Cada matrícula ou cancelamento é enviado na hora para o sistema de cobranças.</p>
          </div>
        </div>

        {minhas.length === 0 ? (
          <p className="mensagem">Você ainda não escolheu nenhuma disciplina.</p>
        ) : (
          <div className="tabela-rolagem">
            <table className="tabela">
              <thead>
                <tr>
                  <th>Disciplina</th>
                  <th>Tipo</th>
                  <th>Data</th>
                  <th className="numero">Valor</th>
                  <th className="numero">Ação</th>
                </tr>
              </thead>
              <tbody>
                {minhas.map(({ matricula, oferta }) => (
                  <tr key={matricula.id}>
                    <td>
                      <strong>{oferta.codigo}</strong> · {oferta.nome}
                    </td>
                    <td>{TIPO_MATRICULA[matricula.tipo]}</td>
                    <td>{data(matricula.data)}</td>
                    <td className="numero">{moeda(oferta.valor)}</td>
                    <td className="numero">
                      <button
                        type="button"
                        className="botao-link perigo"
                        disabled={ocupado}
                        onClick={() => cancelar(matricula, oferta)}
                      >
                        Cancelar
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
              <tfoot>
                <tr>
                  <td colSpan="3">Total enviado ao sistema de cobranças</td>
                  <td className="numero">{moeda(total)}</td>
                  <td />
                </tr>
              </tfoot>
            </table>
          </div>
        )}
      </section>
    </>
  )
}

function CartaoDisciplina({ oferta, minhaMatricula, podeObrigatoria, podeOptativa, ocupado, aoMatricular }) {
  let selo = <span className="selo selo--azul">{oferta.vagas} vagas</span>
  if (minhaMatricula) selo = <span className="selo selo--verde">Matriculado</span>
  else if (oferta.lotada) selo = <span className="selo selo--vermelho">Lotada</span>

  return (
    <article className={minhaMatricula ? 'cartao cartao--destaque' : 'cartao'}>
      <div className="cartao__topo">
        <span className="codigo">{oferta.codigo}</span>
        {selo}
      </div>

      <div>
        <h3>{oferta.nome}</h3>
        <p className="detalhe">
          {oferta.professorNome} · {oferta.creditos} créditos
        </p>
      </div>

      <div className="cartao__rodape">
        <span className="preco">{moeda(oferta.valor)}</span>
        <span className="detalhe">{oferta.totalInscritos} de 60 alunos</span>
      </div>

      {minhaMatricula && <p className="detalhe">Escolhida como {TIPO_MATRICULA[minhaMatricula.tipo]}.</p>}

      {!minhaMatricula && !oferta.lotada && (
        <div className="cartao__acoes">
          <button
            type="button"
            className="botao"
            disabled={ocupado || !podeObrigatoria}
            title={podeObrigatoria ? undefined : 'Você já escolheu 4 obrigatórias'}
            onClick={() => aoMatricular(oferta, 'OBRIGATORIA')}
          >
            1ª opção
          </button>
          <button
            type="button"
            className="botao contorno"
            disabled={ocupado || !podeOptativa}
            title={podeOptativa ? undefined : 'Você já escolheu 2 optativas'}
            onClick={() => aoMatricular(oferta, 'OPTATIVA')}
          >
            Optativa
          </button>
        </div>
      )}
    </article>
  )
}
