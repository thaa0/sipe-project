/** Monta um JWT de teste (assinatura falsa: o BFF só lê as claims; quem valida é a API). */
export function jwtFalso(claims: { perfil?: string; sub?: string; expEmSegundos?: number }): string {
  const exp = Math.floor(Date.now() / 1000) + (claims.expEmSegundos ?? 900);
  const payload = { sub: claims.sub ?? "id-1", perfil: claims.perfil ?? "admin", exp };
  const b64 = (o: object) => Buffer.from(JSON.stringify(o)).toString("base64url");
  return `${b64({ alg: "HS256" })}.${b64(payload)}.assinatura`;
}
