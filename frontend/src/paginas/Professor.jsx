import { useEffect, useRef, useState } from 'react'
import { useDados } from '../api.js'
import { situacaoDaOferta } from '../formatar.js'

export default function Professor({ usuario }) {
  const disciplinas = useDados('/api/professor/disciplinas')
  const [selecionada, setSelecionada] = useState(null)

  let conteudo
  if (!disciplinas.dados) {
    conteudo = (
      <p className={disciplinas.erro ? 'mensagem mensagem--erro' : 'mensagem'}>{disciplinas.erro || 'Carregando…'}</p>
    )
  } else if (disciplinas.dados.length === 0) {
    conteudo = <p className="mensagem">Você ainda não leciona nenhuma disciplina ofertada.</p>
  } else {
    conteudo = (
      <div className="grade">
        {disciplinas.dados.map((oferta) => {
          const situacao = situacaoDaOferta(oferta)
          const ativa = selecionada?.id === oferta.id
          return (
            <article key={oferta.id} className={ativa ? 'cartao cartao--destaque' : 'cartao'}>
              <div className="cartao__topo">
                <span className="codigo">{oferta.codigo}</span>
                <span className={`selo selo--${situacao.cor}`}>{situacao.texto}</span>
              </div>
              <div>
                <h3>{oferta.nome}</h3>
                <p className="detalhe">
                  Semestre {oferta.semestre} · {oferta.creditos} créditos
                </p>
              </div>
              <div className="cartao__rodape">
                <span className="preco">
                  {oferta.totalInscritos} {oferta.totalInscritos === 1 ? 'aluno' : 'alunos'}
                </span>
                <span className="detalhe">de 60 vagas</span>
              </div>
              <div className="cartao__acoes">
                <button
                  type="button"
                  className={ativa ? 'botao' : 'botao contorno'}
                  aria-pressed={ativa}
                  onClick={() => setSelecionada(oferta)}
                >
                  Ver alunos
                </button>
              </div>
            </article>
          )
        })}
      </div>
    )
  }

  return (
    <>
      <section className="faixa">
        <p className="etiqueta">área do professor</p>
        <h1>Olá, {usuario.nome.split(' ')[0]}!</h1>
        <p className="sub">Veja as disciplinas que você leciona e os alunos matriculados em cada uma.</p>
      </section>

      <section className="secao">
        <div className="secao__cabecalho">
          <h2>Minhas disciplinas</h2>
        </div>
        {conteudo}
      </section>

      {selecionada && <AlunosDaDisciplina key={selecionada.id} oferta={selecionada} />}
    </>
  )
}

function AlunosDaDisciplina({ oferta }) {
  const alunos = useDados(`/api/professor/disciplinas/${oferta.id}/alunos`)
  const secao = useRef(null)

  useEffect(() => {
    secao.current.scrollIntoView({ behavior: 'smooth', block: 'start' })
  }, [])

  let conteudo
  if (!alunos.dados) {
    conteudo = <p className={alunos.erro ? 'mensagem mensagem--erro' : 'mensagem'}>{alunos.erro || 'Carregando…'}</p>
  } else if (alunos.dados.length === 0) {
    conteudo = <p className="mensagem">Nenhum aluno matriculado nesta disciplina.</p>
  } else {
    conteudo = (
      <div className="tabela-rolagem">
        <table className="tabela">
          <thead>
            <tr>
              <th>#</th>
              <th>Aluno</th>
              <th>Usuário</th>
            </tr>
          </thead>
          <tbody>
            {alunos.dados.map((aluno, posicao) => (
              <tr key={aluno.id}>
                <td>{posicao + 1}</td>
                <td>
                  <strong>{aluno.nome}</strong>
                </td>
                <td>{aluno.login}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    )
  }

  return (
    <section className="secao" ref={secao}>
      <div className="secao__cabecalho">
        <div>
          <h2>Alunos de {oferta.codigo}</h2>
          <p className="sub">
            {oferta.nome} · semestre {oferta.semestre}
          </p>
        </div>
      </div>
      {conteudo}
    </section>
  )
}
