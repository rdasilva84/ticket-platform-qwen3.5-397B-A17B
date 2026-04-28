# Ticket App Frontend

Frontend para sistema de venda de ingressos construído com Next.js 14, TypeScript, React Query e Tailwind CSS.

## 🚀 Funcionalidades

- **Autenticação**: Login e registro de usuários
- **Listar Eventos**: Visualização de eventos disponíveis
- **Comprar Ingressos**: Fluxo de compra com seleção de quantidade
- **Status de Pagamento**: Acompanhamento de compras realizadas

## 🛠️ Stack

- **Framework**: Next.js 14 (App Router)
- **Linguagem**: TypeScript
- **Estilização**: Tailwind CSS
- **Gerenciamento de Estado**: React Query (@tanstack/react-query)
- **Estado Global**: Zustand + Context API
- **HTTP Client**: Axios

## 📦 Instalação

```bash
# Instalar dependências
npm install

# Configurar variáveis de ambiente
cp .env.local.example .env.local

# Rodar em desenvolvimento
npm run dev

# Build de produção
npm run build
```

## 🔧 Configuração

Edite o arquivo `.env.local`:

```env
NEXT_PUBLIC_API_URL=http://localhost:8080
```

## 📁 Estrutura do Projeto

```
web-app/
├── src/
│ ├── app/ # Next.js App Router
│ │ ├── login/ # Página de login
│ │ ├── register/ # Página de registro
│ │ ├── events/ # Lista de eventos
│ │ └── purchases/ # Status de compras
│ ├── components/
│ │ ├── ui/ # Componentes base (Button, Input, Card)
│ │ ├── auth/ # LoginForm, RegisterForm
│ │ ├── events/ # EventCard
│ │ └── purchases/ # PurchaseStatus, PurchaseModal
│ ├── services/ # API calls (auth, events, purchases)
│ ├── context/ # AuthContext
│ ├── types/ # TypeScript types
│ └── lib/ # Utils e config do axios
├── .env.local # Variáveis de ambiente
└── tailwind.config.ts # Configuração do Tailwind
```

## 🌐 Rotas

- `/login` - Login de usuários
- `/register` - Cadastro de usuários
- `/events` - Listagem de eventos (página inicial após login)
- `/purchases` - Histórico de compras e status

## 🔌 API Backend

O frontend consome a API do backend em `http://localhost:8080`:

- `POST /api/auth/login` - Login
- `POST /api/auth/register` - Registro
- `GET /api/events` - Listar eventos
- `GET /api/events/{id}` - Detalhes do evento
- `POST /api/purchases` - Criar compra
- `POST /api/purchases/{id}/confirm` - Confirmar compra
- `POST /api/purchases/{id}/cancel` - Cancelar compra

## 🎨 Componentes

### UI Components
- Button (variants: default, destructive, outline, secondary, ghost, link)
- Input
- Card (Card, CardHeader, CardTitle, CardDescription, CardContent)
- Alert (variants: default, destructive, success)
- Spinner

### Feature Components
- LoginForm
- RegisterForm
- EventCard
- PurchaseModal
- PurchaseStatus

## 🚀 Next Steps

- [ ] Adicionar testes (Jest + React Testing Library)
- [ ] Melhorar responsividade mobile
- [ ] Adicionar paginação de eventos
- [ ] Filtros e busca de eventos
- [ ] Modo escuro (dark mode)
- [ ] Internacionalização (i18n)
