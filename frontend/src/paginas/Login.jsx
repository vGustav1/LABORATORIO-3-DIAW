import { useState } from 'react'
import { entrar } from '../api.js'

export default function Login({ aoEntrar }) {
  const [login, setLogin] = useState('')
  const [senha, setSenha] = useState('')
  const [erro, setErro] = useState('')
  const [entrando, setEntrando] = useState(false)

  async function enviar(evento) {
    evento.preventDefault()
    setErro('')
    setEntrando(true)
    try {
      aoEntrar(await entrar(login.trim(), senha))
    } catch (falha) {
      setErro(falha.message)
      setEntrando(false)
    }
  }

  return (
    <div className="heroi">
      <section>
        <p className="etiqueta">portal de matrículas da universidade</p>
        <h1>
          Monte seu semestre
          <br />
          em poucos cliques.
        </h1>
        <p className="sub">
          Alunos escolhem as disciplinas, professores acompanham as turmas e a secretaria organiza o currículo de cada
          semestre.
        </p>
        <ul className="regras">
          <li>
            <span className="bolinha">4 + 2</span>
            <span>
              <strong>obrigatórias e optativas</strong> por aluno em cada semestre
            </span>
          </li>
          <li>
            <span className="bolinha bolinha--clara">60</span>
            <span>
              <strong>vagas</strong> por disciplina
            </span>
          </li>
          <li>
            <span className="bolinha bolinha--clara">3</span>
            <span>
              <strong>alunos, no mínimo,</strong> para a disciplina acontecer
            </span>
          </li>
        </ul>
      </section>

      <form className="cartao-login" onSubmit={enviar}>
        <h2>Entrar</h2>
        <p className="sub">Use o usuário e a senha fornecidos pela secretaria.</p>
        {erro && (
          <p className="erro" role="alert">
            {erro}
          </p>
        )}
        <label className="campo">
          Usuário
          <input
            value={login}
            onChange={(evento) => setLogin(evento.target.value)}
            autoComplete="username"
            autoFocus
            required
          />
        </label>
        <label className="campo">
          Senha
          <input
            type="password"
            value={senha}
            onChange={(evento) => setSenha(evento.target.value)}
            autoComplete="current-password"
            required
          />
        </label>
        <button type="submit" className="botao largo" disabled={entrando}>
          {entrando ? 'Entrando…' : 'Entrar'}
        </button>
      </form>
    </div>
  )
}
