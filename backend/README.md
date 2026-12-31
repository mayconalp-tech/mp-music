# MP Music Search API

Backend Node.js para consultar a YouTube Data API v3 sem colocar a chave no APK ou no repositório.

## Configuração no Render

- Root Directory: `backend`
- Runtime: Node
- Build Command: `npm install`
- Start Command: `npm start`
- Environment Variable: `YOUTUBE_API_KEY` = chave criada no Google Cloud (configurar somente no painel privado do Render)

## Endpoint

`GET /api/search?q=nome%20da%20musica`

Retorna vídeos públicos do YouTube. O aplicativo deve abrir o vídeo usando o player/fluxo oficial do YouTube, sem extrair áudio ou contornar limitações da plataforma.

O serviço limita solicitações por IP e não registra nem devolve a chave da API.