# 📁 Organização do Projeto

## Estrutura de Diretórios

```
.
├── README.md                    # Único arquivo .md na raiz
├── docs/                        # Toda documentação do projeto
│   ├── README-DOCKER.md         # Guia de inicialização Docker
│   ├── INFRASTRUCTURE.md        # Detalhes da infraestrutura
│   ├── MIGRATION.md             # Migração de dados e seed
│   ├── MONGODB-ISOLATION.md     # Isolamento de dados por evento
│   ├── DOCKER-SETUP.md          # Configuração Docker
│   ├── TESTES.md                # Guia de testes
│   ├── CHANGELOG_EMAIL_FIELD.md # Histórico de mudanças
│   └── PROJECT-ORGANIZATION.md  # Este arquivo
├── scripts/                     # Scripts utilitários
│   ├── README.md                # Documentação dos scripts
│   ├── check-prerequisites.sh   # Verifica pré-requisitos
│   ├── test-e2e.sh              # Testes end-to-end
│   └── reset-fake-data.sh       # Resetar dados fake
├── ticket-app/                  # Backend principal (Spring Boot)
├── payment-processor/           # Processador de pagamentos
├── web-app/                     # Frontend (Next.js)
└── .gitignore                   # Git ignore configurado
```

## Regras de Organização

### 1. Arquivos Markdown (.md)
- ✅ **Único `.md` na raiz**: `README.md`
- ✅ **Todos os outros `.md`**: Diretório `docs/`
- ✅ **Exceção**: `scripts/README.md` (documentação local do diretório)

### 2. Scripts
- ✅ **Todos os scripts**: Diretório `scripts/`
- ✅ **Scripts shell**: `.sh`
- ✅ **Documentação**: `scripts/README.md`

### 3. Diretórios Vazios
- ❌ **Removidos**: Todos os diretórios vazios foram removidos
- ❌ **Pacotes não utilizados**: Removidos

### 4. Git Ignore
- ✅ **Criado**: `.gitignore` baseado no projeto
- ✅ **Inclui**: Gradle, Node, IDE, builds, logs, environment files

## Scripts Disponíveis

### check-prerequisites.sh
Verifica se Docker e Docker Compose estão instalados e nas versões mínimas.

```bash
./scripts/check-prerequisites.sh
```

### test-e2e.sh
Executa testes end-to-end completos.

```bash
./scripts/test-e2e.sh
```

### reset-fake-data.sh
Reseta dados no MongoDB manualmente (drop + restart do container).

```bash
./scripts/reset-fake-data.sh
```

## Arquivos Removidos

### Diretórios Vazios
- `ticket-app/src/main/kotlin/rls/local/ticketapp/entrypoint/dto/`
- `ticket-app/src/main/kotlin/rls/local/ticketapp/infrastructure/persistence/config/`
- `ticket-app/src/main/kotlin/rls/local/ticketapp/infrastructure/persistence/entity/`
- `ticket-app/src/main/kotlin/rls/local/ticketapp/infrastructure/persistence/mongo/config/`
- `payment-processor/src/main/kotlin/rls/local/paymentprocessor/entrypoint/dto/`

### Arquivos Não Utilizados
- Nenhum arquivo de código ativo foi removido
- Apenas diretórios de pacotes vazios foram eliminados

## Git Ignore

O `.gitignore` inclui:
- **Gradle**: `.gradle/`, `build/`
- **Node**: `node_modules/`, `.next/`
- **IDE**: `.idea/`, `.vscode/`, `.vs/`
- **Ambiente**: `.env`, `.env.local`, `.env.*`
- **Logs**: `*.log`
- **Temporários**: `*.tmp`, `*.bak`, `*~`
- **OS**: `.DS_Store`, `Thumbs.db`

## Boas Práticas

### Adicionar Novos Scripts
1. Criar arquivo `.sh` em `scripts/`
2. Adicionar permissão de execução: `chmod +x scripts/nome-script.sh`
3. Documentar em `scripts/README.md`

### Adicionar Documentação
1. Criar arquivo `.md` em `docs/`
2. Adicionar link no `README.md` principal
3. Manter padrão de nomenclatura: `NOME-ARQUIVO.md`

### Manter Organização
1. ✅ Manter raiz limpa (apenas `README.md`)
2. ✅ Mover docs para `docs/`
3. ✅ Mover scripts para `scripts/`
4. ✅ Remover diretórios vazios
5. ✅ Atualizar `.gitignore`

## Histórico

- **2026-04-28**: Reorganização completa do projeto
  - Movido todos `.md` para `docs/`
  - Movido todos scripts para `scripts/`
  - Removido diretórios vazios
  - Criado `.gitignore` completo
  - Atualizado `README.md` principal
  - Removido endpoint admin e SeedDataService
  - Mantida apenas migration automática no startup
