# LiterAlura Enterprise - Frontend V3.2

Frontend React e Vite para a REST API Java Spring Boot.

## Funcionalidades

- Login JWT.
- Token exclusivamente em memoria.
- Expiracao automatica da sessao.
- Dashboard de livros e autores.
- Pesquisa nos catalogos.
- Identificacao visual do perfil.
- Interface responsiva.
- Logout.
- Documentacao administrativa em console separado.

## Desenvolvimento

O backend V3.2 isolado devera utilizar a porta 8082.
O frontend utiliza a porta 5173 e proxy de mesma origem.

A API operacional V3.1 na porta 8081 nao deve ser
utilizada para homologar este frontend.

A autorizacao definitiva e realizada pelo Spring Security.
As informacoes extraidas do JWT no navegador sao somente
para apresentacao visual.

Nesta fase, a interface realiza consultas aos catalogos.
A homologacao de escrita administrativa ocorrera depois.

## Comandos

npm install
npm run build
npm run dev

URL local: http://127.0.0.1:5173/
