# Dependências
FROM node:20-alpine AS dependencias
WORKDIR /app
COPY package.json package-lock.json ./
RUN npm ci --no-audit --no-fund

# Build
FROM node:20-alpine AS build
WORKDIR /app
ENV NEXT_TELEMETRY_DISABLED=1
COPY --from=dependencias /app/node_modules ./node_modules
COPY . .
RUN npm run build

# Execução (saída standalone do Next)
FROM node:20-alpine
WORKDIR /app
ENV NODE_ENV=production NEXT_TELEMETRY_DISABLED=1 PORT=3000 HOSTNAME=0.0.0.0
RUN addgroup -S sipe && adduser -S sipe -G sipe
COPY --from=build --chown=sipe:sipe /app/.next/standalone ./
COPY --from=build --chown=sipe:sipe /app/.next/static ./.next/static
COPY --from=build --chown=sipe:sipe /app/public ./public
USER sipe
EXPOSE 3000
CMD ["node", "server.js"]
