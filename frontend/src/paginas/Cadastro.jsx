import { useState } from 'react'
import { api, useDados } from '../api.js'
import { moeda } from '../formatar.js'

const CADASTROS = {
  disciplinas: {
    titulo: 'Disciplinas',
    novo: 'Nova disciplina',
    explicacao: 'Cada disciplina pertence a um curso e tem um valor, que é cobrado do aluno no semestre.',
    campos: [
      { nome: 'codigo', rotulo: 'Código', curto: true },
      { nome: 'nome', rotulo: 'Nome' },
      { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', min: 1, curto: true },
      { nome: 'valor', rotulo: 'Valor (R$)', tipo: 'number', min: 0, passo: '0.01', curto: true },
      { nome: 'cursoId', rotulo: 'Curso', tipo: 'curso' },
    ],
    colunas: [
      ['Código', (item) => item.codigo],
      ['Nome', (item) => item.nome],
      ['Curso', (item, nomeDoCurso) => nomeDoCurso(item.cursoId)],
      ['Créditos', (item) => item.creditos],
      ['Valor', (item) => moeda(item.valor)],
    ],
  },
  cursos: {
    titulo: 'Cursos',
    novo: 'Novo curso',
    explicacao: 'Cada curso tem um nome e um número de créditos, e é formado por várias disciplinas.',
    campos: [
      { nome: 'nome', rotulo: 'Nome' },
      { nome: 'creditos', rotulo: 'Créditos', tipo: 'number', min: 1, curto: true },
    ],
    colunas: [
      ['Curso', (item) => item.nome],
      ['Créditos', (item) => item.creditos],
    ],
  },
  professores: {
    titulo: 'Professores',
    novo: 'Novo professor',
    explicacao: 'Professores entram com usuário e senha para ver os alunos das suas disciplinas.',
    campos: [
      { nome: 'nome', rotulo: 'Nome' },
      { nome: 'login', rotulo: 'Usuário' },
      { nome: 'senha', rotulo: 'Senha', tipo: 'password' },
    ],
    colunas: [
      ['Nome', (item) => item.nome],
      ['Usuário', (item) => item.login],
    ],
  },
  alunos: {
    titulo: 'Alunos',
    novo: 'Novo aluno',
    explicacao: 'Cada aluno pertence a um curso e entra com usuário e senha para fazer a matrícula.',
    campos: [
      { nome: 'nome', rotulo: 'Nome' },
      { nome: 'login', rotulo: 'Usuário' },
      { nome: 'senha', rotulo: 'Senha', tipo: 'password' },
      { nome: 'cursoId', rotulo: 'Curso', tipo: 'curso' },
    ],
    colunas: [
      ['Nome', (item) => item.nome],
      ['Usuário', (item) => item.login],
      ['Curso', (item, nomeDoCurso) => nomeDoCurso(item.cursoId)],
    ],
  },
}

export default function Cadastro({ tipo, avisar }) {
  const { titulo, novo, explicacao, campos, colunas } = CADASTROS[tipo]
  const caminho = `/api/${tipo}`
  const itens = useDados(caminho)
  const cursos = useDados('/api/cursos')
  const formularioVazio = Object.fromEntries(campos.map((campo) => [campo.nome, '']))
  const [formulario, setFormulario] = useState(formularioVazio)
  const [editandoId, setEditandoId] = useState(null)
  const [salvando, setSalvando] = useState(false)

  function nomeDoCurso(cursoId) {
    return cursos.dados?.find((curso) => curso.id === cursoId)?.nome ?? '—'
  }

  function editar(item) {
    setEditandoId(item.id)
    const preenchido = campos.map((campo) => [campo.nome, campo.tipo === 'password' ? '' : String(item[campo.nome] ?? '')])
    setFormulario(Object.fromEntries(preenchido))
    window.scrollTo({ top: 0, behavior: 'smooth' })
  }

  function limpar() {
    setEditandoId(null)
    setFormulario(formularioVazio)
  }

  async function salvar(evento) {
    evento.preventDefault()
    const dados = {}
    for (const campo of campos) {
      const valor = formulario[campo.nome]
      if (campo.tipo === 'number') dados[campo.nome] = Number(valor)
      else if (campo.tipo === 'password') dados[campo.nome] = valor || undefined
      else dados[campo.nome] = valor
    }

    setSalvando(true)
    try {
      if (editandoId) await api.put(`${caminho}/${editandoId}`, dados)
      else await api.post(caminho, dados)
      avisar(editandoId ? 'Alterações salvas.' : 'Cadastro feito.')
      limpar()
      itens.recarregar()
    } catch (erro) {
      avisar(erro.message, true)
    }
    setSalvando(false)
  }

  async function excluir(item) {
    const descricao = item.codigo ? `${item.codigo} · ${item.nome}` : item.nome
    if (!window.confirm(`Excluir ${descricao}?`)) return
    try {
      await api.delete(`${caminho}/${item.id}`)
      avisar(`Cadastro de ${descricao} excluído.`)
      if (editandoId === item.id) limpar()
      itens.recarregar()
    } catch (erro) {
      avisar(erro.message, true)
    }
  }

  let lista
  if (!itens.dados) {
    lista = <p className={itens.erro ? 'mensagem mensagem--erro' : 'mensagem'}>{itens.erro || 'Carregando…'}</p>
  } else if (itens.dados.length === 0) {
    lista = <p className="mensagem">Nada cadastrado ainda.</p>
  } else {
    lista = (
      <div className="tabela-rolagem">
        <table className="tabela">
          <thead>
            <tr>
              {colunas.map(([rotulo]) => (
                <th key={rotulo}>{rotulo}</th>
              ))}
              <th className="numero">Ações</th>
            </tr>
          </thead>
          <tbody>
            {itens.dados.map((item) => (
              <tr key={item.id}>
                {colunas.map(([rotulo, valor]) => (
                  <td key={rotulo}>{valor(item, nomeDoCurso)}</td>
                ))}
                <td className="numero acoes">
                  <button type="button" className="botao-link" onClick={() => editar(item)}>
                    Editar
                  </button>
                  <button type="button" className="botao-link perigo" onClick={() => excluir(item)}>
                    Excluir
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    )
  }

  return (
    <>
      <section className="faixa">
        <p className="etiqueta">secretaria acadêmica</p>
        <h1>{titulo}</h1>
        <p className="sub">{explicacao}</p>
      </section>

      <section className="secao">
        <h2>{editandoId ? 'Editar cadastro' : novo}</h2>
        <form className="formulario" onSubmit={salvar}>
          {campos.map((campo) => (
            <label key={campo.nome} className={campo.curto ? 'campo campo--curto' : 'campo'}>
              {campo.rotulo}
              {campo.tipo === 'curso' ? (
                <select
                  value={formulario[campo.nome]}
                  onChange={(evento) => setFormulario({ ...formulario, [campo.nome]: evento.target.value })}
                  required
                >
                  <option value="">Selecione…</option>
                  {(cursos.dados ?? []).map((curso) => (
                    <option key={curso.id} value={curso.id}>
                      {curso.nome}
                    </option>
                  ))}
                </select>
              ) : (
                <input
                  type={campo.tipo ?? 'text'}
                  min={campo.min}
                  step={campo.passo}
                  value={formulario[campo.nome]}
                  onChange={(evento) => setFormulario({ ...formulario, [campo.nome]: evento.target.value })}
                  placeholder={campo.tipo === 'password' && editandoId ? 'Em branco: mantém a atual' : undefined}
                  autoComplete={campo.tipo === 'password' ? 'new-password' : 'off'}
                  required={!(campo.tipo === 'password' && editandoId)}
                />
              )}
            </label>
          ))}
          <button type="submit" className="botao" disabled={salvando}>
            {editandoId ? 'Salvar alterações' : 'Cadastrar'}
          </button>
          {editandoId && (
            <button type="button" className="botao contorno" onClick={limpar}>
              Cancelar
            </button>
          )}
        </form>
      </section>

      <section className="secao">
        <h2>{titulo} no sistema</h2>
        {lista}
      </section>
    </>
  )
}
