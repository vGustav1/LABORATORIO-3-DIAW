import { useEffect, useState } from 'react'
import { sair, usuarioSalvo } from './api.js'
import { NOME_PERFIL } from './formatar.js'
import Aluno from './paginas/Aluno.jsx'
import Cadastro from './paginas/Cadastro.jsx'
import Curriculo from './paginas/Curriculo.jsx'
import Login from './paginas/Login.jsx'
import Professor from './paginas/Professor.jsx'

const ABAS = [
  ['curriculo', 'Currículo'],
  ['disciplinas', 'Disciplinas'],
  ['cursos', 'Cursos'],
  ['professores', 'Professores'],
  ['alunos', 'Alunos'],
]

export default function App() {
  const [usuario, setUsuario] = useState(usuarioSalvo)
  const [aba, setAba] = useState('curriculo')
  const [aviso, setAviso] = useState(null)

  useEffect(() => {
    if (!aviso) return
    const temporizador = setTimeout(() => setAviso(null), aviso.erro ? 8000 : 4000)
    return () => clearTimeout(temporizador)
  }, [aviso])

  function avisar(texto, erro = false) {
    setAviso({ texto, erro })
  }

  let tela
  if (!usuario) tela = <Login aoEntrar={setUsuario} />
  else if (usuario.perfil === 'ALUNO') tela = <Aluno usuario={usuario} avisar={avisar} />
  else if (usuario.perfil === 'PROFESSOR') tela = <Professor usuario={usuario} />
  else if (aba === 'curriculo') tela = <Curriculo avisar={avisar} />
  else tela = <Cadastro key={aba} tipo={aba} avisar={avisar} />

  return (
    <div className="pagina">
      <header className="topo">
        <span className="logo">
          <img src="/favicon.svg" alt="" width="34" height="34" />
          Sistema de Matrículas
        </span>

        {usuario?.perfil === 'SECRETARIA' && (
          <nav className="menu" aria-label="Menu da secretaria">
            {ABAS.map(([id, texto]) => (
              <button
                key={id}
                type="button"
                className={aba === id ? 'ativa' : undefined}
                aria-current={aba === id ? 'page' : undefined}
                onClick={() => setAba(id)}
              >
                {texto}
              </button>
            ))}
          </nav>
        )}

        {usuario && (
          <div className="usuario">
            <div>
              <strong>{usuario.nome}</strong>
              <small>{NOME_PERFIL[usuario.perfil]}</small>
            </div>
            <button type="button" className="botao contorno pequeno" onClick={sair}>
              Sair
            </button>
          </div>
        )}
      </header>

      <main className="conteudo">{tela}</main>

      <div className="avisos" aria-live="polite">
        {aviso && <p className={aviso.erro ? 'aviso aviso--erro' : 'aviso'}>{aviso.texto}</p>}
      </div>
    </div>
  )
}
