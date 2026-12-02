export const NOME_PERFIL = { ALUNO: 'Aluno', PROFESSOR: 'Professor', SECRETARIA: 'Secretaria acadêmica' }

export const TIPO_MATRICULA = { OBRIGATORIA: '1ª opção', OPTATIVA: 'Optativa' }

export const SITUACAO_PERIODO = {
  AGENDADO: { texto: 'Agendado', cor: 'cinza' },
  ABERTO: { texto: 'Matrículas abertas', cor: 'verde' },
  AGUARDANDO_ENCERRAMENTO: { texto: 'Aguardando encerramento', cor: 'amarelo' },
  ENCERRADO: { texto: 'Encerrado', cor: 'azul' },
}

export function situacaoDaOferta(oferta) {
  if (oferta.status === 'ATIVA') return { texto: 'Ativa', cor: 'verde' }
  if (oferta.status === 'CANCELADA') return { texto: 'Cancelada', cor: 'vermelho' }
  if (oferta.lotada) return { texto: 'Lotada', cor: 'vermelho' }
  return { texto: 'Aberta', cor: 'azul' }
}

const reais = new Intl.NumberFormat('pt-BR', { style: 'currency', currency: 'BRL' })

export function moeda(valor) {
  return reais.format(Number(valor ?? 0))
}

export function data(textoIso) {
  if (!textoIso) return ''
  const [ano, mes, dia] = textoIso.slice(0, 10).split('-')
  return `${dia}/${mes}/${ano}`
}
