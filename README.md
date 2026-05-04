# TCC — App ETEC (Android)

Aplicativo Android nativo (**Kotlin**, layouts **XML**, **Material** / **AppCompat**) para gestão escolar orientada a perfis: **aluno**, **responsável** e **coordenação**. Este repositório destina-se ao trabalho de conclusão de curso (TCC).

**Repositório remoto:** [https://github.com/ShawHack/TccEtec.git](https://github.com/ShawHack/TccEtec.git)

---

## Requisitos

- [Android Studio](https://developer.android.com/studio) (recomendado: Ladybug ou mais recente)
- **JDK 11+**
- **Android SDK** com `compileSdk 36` (conforme `app/build.gradle.kts`)

## Como compilar e executar

1. Clone o projeto:
   ```bash
   git clone https://github.com/ShawHack/TccEtec.git
   cd TccEtec
   ```
2. Abra a pasta no Android Studio e aguarde o **Gradle Sync**.
3. Execute em emulador ou dispositivo: **Run** ▶ ou, no terminal:
   ```bash
   ./gradlew :app:assembleDebug
   ```
4. O APK de debug fica em `app/build/outputs/apk/debug/`.

**Launcher:** a activity `bemvindo` é a tela inicial (boas-vindas e atalhos de cadastro / login).

---

## Funcionalidades principais

| Área | Descrição |
|------|-----------|
| **Autenticação local** | Login e cadastro persistidos em `SharedPreferences` (`AuthStore`). Adequado para demonstração; em produção substituir por API + tokens. |
| **Papéis (RBAC)** | Três perfis com telas e escopos de dados distintos (ver tabela abaixo). |
| **Vínculo responsável ↔ aluno** | No cadastro de **responsável**, informa-se o **RM** do aluno (um ou vários, separados por **vírgula**). Apenas RMs existentes na base simulada da escola são aceitos. |
| **Alunos “da escola”** | Lista fixa em `StudentDirectory` (simula cadastro acadêmico institucional). |
| **Coordenação** | Lista todos os alunos da base; toque abre a ficha (`dashboard`) em modo visualização. |

---

## Perfis e o que cada um acessa

| Perfil | Tela principal | Escopo |
|--------|----------------|--------|
| **Aluno** | `dashboard` | Vê apenas os dados do **próprio RM** vinculado à conta. |
| **Responsável** | `MainActivity` | Vê dados dos alunos cujos **RMs** foram validados no cadastro. Com **mais de um RM**, o botão **“Trocar de turma”** alterna o aluno em foco. |
| **Coordenação** | `CoordinatorActivity` | Lista **todos** os alunos da `StudentDirectory`; abre ficha por RM (modo coordenador). |

**Fluxo sugerido:** `bemvindo` → **Entrar** (`LoginActivity`) ou cadastro em `RegistroActivity` (perfil escolhido por rádio: Aluno / Responsável / Coordenação).

---

## Usuários e dados de demonstração

### 1. Conta fixa de coordenação (institucional)

Criada **automaticamente** na primeira vez em que a lista de usuários é carregada (se ainda não existir nas preferências).

| Campo | Valor |
|--------|--------|
| **E-mail** | `coordenador@etec.gov.br` |
| **Senha** | `123456` |
| **Nome exibido** | Coordenação ETEC |
| **Papel** | Coordenação (acesso ao painel da coordenação) |

> **Atenção:** senha em texto plano é aceitável apenas para **demo/TCC**. Não use este modelo em produção.

Este e-mail **não pode ser cadastrado de novo** pelo fluxo de registro (é tratado como já existente).

### 2. Alunos pré-cadastrados na “escola” (não são contas até o registro)

Estes registros existem em `StudentDirectory` e servem para validar RM no cadastro de **aluno** e **responsável**. Não há usuário de app até alguém se registrar com esse RM.

| RM | Nome | Curso | Período |
|----|------|-------|---------|
| `12345` | João Silva | Desenvolvimento de Sistemas | 1º módulo |
| `67890` | Maria Santos | Administração | 2º módulo |

**Exemplos de cadastro que você pode criar no app:**

- **Aluno:** e-mail e senha próprios, RM `12345` ou `67890` (cada RM só pode ter **uma** conta de aluno).
- **Responsável:** e-mail e senha próprios, RM `12345` ou `12345,67890` (vários RMs separados por vírgula).

---

## Estrutura relevante do código

```
app/src/main/java/com/etec/tcc/
├── auth/
│   ├── AuthStore.kt       # Sessão, usuários, coordenador fixo
│   ├── AuthModels.kt      # UserAccount, SessionUser, StudentRecord
│   └── UserRole.kt        # STUDENT, GUARDIAN, COORDINATOR
├── data/
│   └── StudentDirectory.kt # Alunos “da instituição” (RM)
├── bemvindo.kt            # Tela inicial
├── LoginActivity.kt
├── RegistroActivity.kt
├── MainActivity.kt         # Painel do responsável
├── dashboard.kt            # Painel do aluno / ficha (coord.)
├── CoordinatorActivity.kt  # Lista para coordenação
└── RoleNavigator.kt        # Roteamento por papel após login
```

---

## Telas e navegação (resumo)

- **Boletim / Cronograma:** acessíveis a partir de `dashboard` ou `MainActivity` (conforme o perfil).
- **Menu (hambúrguer):** Perfil, Configurações (toast), **Sair** (encerra sessão e volta ao login), exceto na ficha aberta pelo coordenador a partir da lista, onde **Sair** apenas fecha a ficha.

---

## Licença e autoria

Projeto acadêmico (TCC). Ajuste licença e créditos conforme orientação da instituição.

---

## Links

- Repositório GitHub: [ShawHack/TccEtec](https://github.com/ShawHack/TccEtec.git)
