import type { NextRequest } from "next/server";

import { repassar } from "@/lib/servidor/bff";

type Contexto = { params: Promise<{ caminho: string[] }> };

async function tratar(requisicao: NextRequest, { params }: Contexto) {
  return repassar(requisicao, (await params).caminho);
}

export const GET = tratar;
export const POST = tratar;
export const PUT = tratar;
export const PATCH = tratar;
export const DELETE = tratar;
