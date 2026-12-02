import { useCallback, useEffect, useState } from 'react'

const URL_BASE = (import.meta.env.VITE_API_URL ?? '').replace(/\/$/, '')
const CHAVE_SESSAO = 'matriculas:sessao'

function lerSessao() {
  try {
    return JSON.parse(sessionStorage.getItem(CHAVE_SESSAO))
  } catch {
    return null
  }
}

export function usuarioSalvo() {
  return lerSessao()?.usuario ?? null
}

async function requisicao(metodo, caminho, corpo, credenciais = lerSessao()?.credenciais) {
  const cabecalhos = {}
  if (credenciais) cabecalhos.Authorization = `Basic ${credenciais}`
  if (corpo !== undefined) cabecalhos['Content-Type'] = 'application/json'

  let resposta
  try {
    resposta = await fetch(URL_BASE + caminho, {
      method: metodo,
      headers: cabecalhos,
      body: corpo === undefined ? undefined : JSON.stringify(corpo),
    })
  } catch {
    throw new Error('Não foi possível falar com o servidor. Verifique se o back-end está rodando.')
  }

  if (resposta.status === 401) {
    if (lerSessao()) sair()
    throw new Error('Usuário ou senha inválidos.')
  }
  if (resposta.status === 403) {
    throw new Error('Você não tem permissão para fazer isso.')
  }

  const ehJson = resposta.headers.get('content-type')?.includes('json')
  const dados = ehJson ? await resposta.json() : null
  if (!resposta.ok) {
    throw new Error(dados?.mensagem ?? 'Algo deu errado. Tente novamente.')
  }
  return dados
}

export const api = {
  get: (caminho) => requisicao('GET', caminho),
  post: (caminho, corpo) => requisicao('POST', caminho, corpo),
  put: (caminho, corpo) => requisicao('PUT', caminho, corpo),
  delete: (caminho) => requisicao('DELETE', caminho),
}

export async function entrar(login, senha) {
  const bytes = new TextEncoder().encode(`${login}:${senha}`)
  const credenciais = btoa(String.fromCharCode(...bytes))
  const usuario = await requisicao('GET', '/api/usuario-logado', undefined, credenciais)
  sessionStorage.setItem(CHAVE_SESSAO, JSON.stringify({ usuario, credenciais }))
  return usuario
}

export function sair() {
  sessionStorage.removeItem(CHAVE_SESSAO)
  window.location.reload()
}

export function useDados(caminho) {
  const [estado, setEstado] = useState({ dados: null, erro: '' })
  const [versao, setVersao] = useState(0)

  useEffect(() => {
    let ativo = true
    api
      .get(caminho)
      .then((dados) => {
        if (ativo) setEstado({ dados, erro: '' })
      })
      .catch((erro) => {
        if (ativo) setEstado((atual) => ({ ...atual, erro: erro.message }))
      })
    return () => {
      ativo = false
    }
  }, [caminho, versao])

  const recarregar = useCallback(() => setVersao((numero) => numero + 1), [])
  return { ...estado, recarregar }
}
