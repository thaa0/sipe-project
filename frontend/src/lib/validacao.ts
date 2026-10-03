/**
 * Validações feitas antes de enviar (a API repete todas elas).
 */
export const TAMANHO_MINIMO_SENHA = 8;
const EMAIL = /^[^@\s]+@[^@\s]+\.[^@\s]+$/;

export type ErrosCampos<T extends string> = Partial<Record<T, string>>;

export function validarLogin(email: string, senha: string): ErrosCampos<"email" | "senha"> {
  const erros: ErrosCampos<"email" | "senha"> = {};
  if (!email.trim()) erros.email = "Informe o e-mail.";
  else if (!EMAIL.test(email.trim())) erros.email = "Informe um e-mail válido.";
  if (!senha) erros.senha = "Informe a senha.";
  return erros;
}

export function validarNovoUsuario(dados: {
  nome: string;
  email: string;
  senha: string;
}): ErrosCampos<"nome" | "email" | "senha"> {
  const erros: ErrosCampos<"nome" | "email" | "senha"> = {};
  if (!dados.nome.trim()) erros.nome = "Informe o nome.";
  else if (dados.nome.trim().length > 150) erros.nome = "Use no máximo 150 caracteres.";
  if (!EMAIL.test(dados.email.trim())) erros.email = "Informe um e-mail válido.";
  if (dados.senha.length < TAMANHO_MINIMO_SENHA)
    erros.senha = `A senha deve ter pelo menos ${TAMANHO_MINIMO_SENHA} caracteres.`;
  return erros;
}

/** Intervalo de inspeção: inteiro ≥ 1. Devolve a mensagem de erro ou null. */
export function validarIntervaloInspecao(valor: string): string | null {
  if (!valor.trim()) return "Informe o intervalo em dias.";
  if (!/^-?\d+$/.test(valor.trim())) return "Use um número inteiro de dias.";
  if (Number(valor) < 1) return "O intervalo deve ser de pelo menos 1 dia.";
  return null;
}
