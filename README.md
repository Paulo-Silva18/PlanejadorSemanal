# Planejador Semanal de Rotina e Carga Horária Diária

Aplicativo Android (Kotlin + Jetpack Compose) para planejar a rotina semanal — aulas, estudos, provas, pagamentos e compromissos pessoais — respeitando um **teto de horas por dia**.

**Autor:** Paulo Henrique Marques Silva — Análise e Desenvolvimento de Sistemas, IFTM Campus Patrocínio
**Disciplina:** Programação Para Dispositivos Móveis — Prova 08

| Recurso | Link |
|---|---|
| Protótipo no Figma | _COLE AQUI O LINK PÚBLICO (Anyone with the link can view)_ |
| Vídeo demonstrativo | _COLE AQUI O LINK DO YOUTUBE (não listado)_ |

## Capturas de tela

| Login / Cadastro | Agenda | Formulário | Resumo e limites |
|---|---|---|---|
| ![Login](docs/screenshots/login.png) | ![Agenda](docs/screenshots/agenda.png) | ![Formulário](docs/screenshots/form.png) | ![Resumo](docs/screenshots/resumo.png) |

## Funcionalidades

1. **Autenticação** com Firebase Authentication (cadastro e login por e-mail/senha), com estados de carregamento e mensagens de erro traduzidas (senha fraca, credenciais inválidas, e-mail já cadastrado, sem conexão).
2. **Carga horária máxima por dia da semana** (Segunda a Domingo), ajustável por *slider* (0h30 a 16h). Padrão: 8h.
3. **Compromissos na grade semanal**: título, categoria (`Acadêmico/Provas`, `Trabalho/Estudo`, `Financeiro/Pagamentos`, `Pessoal/Saúde`), dia, horário de início, duração em minutos e status (`Agendado`/`Realizado`).
4. **Painel de ocupação em tempo real**: seletor de dias + agenda em ordem cronológica + barra de progresso com alerta cromático — 🟢 verde (< 75%) → 🟡 amarelo (75% a 100%) → 🔴 vermelho (acima do limite do dia).
5. **Resumo da semana**: total de horas alocadas, % de compromissos realizados e dia mais sobrecarregado (maior razão horas alocadas / limite).
6. **Validação e persistência**: duração negativa, nula ou não numérica, horário inválido, compromisso que passe de 24:00 e **choque de horários no mesmo dia** são bloqueados. Dados persistidos com **Room**, separados por usuário (UID do Firebase).

## Arquitetura (MVVM)

```mermaid
flowchart LR
    V["View<br/>Composables (ui/)"] -- eventos --> VM["ViewModel<br/>StateFlow (viewmodel/)"]
    VM -- estado --> V
    VM --> D["Domain<br/>Validador, Resumo (domain/)"]
    VM --> R["Repository (data/)"]
    R --> DB[("Room<br/>AppDatabase")]
    VM --> FA["FirebaseAuth"]
```

| Camada | Pacote | Responsabilidade |
|---|---|---|
| **Model** | `data/` | Entidades Room (`Compromisso`, `LimiteDia`), DAO, banco e `PlanejadorRepository` |
| **Domain** | `domain/` | Regras puras e testáveis: `Validador`, `calcularResumo`, formatadores |
| **ViewModel** | `viewmodel/` | `AuthViewModel` (login/cadastro) e `PlanejadorViewModel` (agenda, limites, resumo). Expõem `StateFlow`; a UI só observa e dispara eventos |
| **View** | `ui/` | Telas em Compose: `AuthScreen`, `PrincipalScreen` (abas Agenda/Resumo), `FormScreen`; tema Material Design 3 em `ui/theme/` |

Fluxo reativo: o DAO devolve `Flow` → `flatMapLatest` pelo usuário logado → `stateIn` no ViewModel → `collectAsStateWithLifecycle` na tela. Qualquer alteração (novo compromisso, mudança de limite) atualiza barra de progresso e resumo automaticamente.

## Como executar

1. Abra a pasta no **Android Studio** (Koala ou mais recente, JDK 17) e aguarde o *Gradle Sync*.
2. No [Firebase Console](https://console.firebase.google.com): crie um projeto → **Adicionar app Android** com o pacote `br.edu.iftm.planejador` → baixe o `google-services.json` e **substitua** o arquivo em `app/google-services.json`.
3. Em **Authentication → Sign-in method**, ative **E-mail/senha**.
4. Execute em um emulador/dispositivo (minSdk 24).

Testes unitários (validação e resumo): `./gradlew test` ou *Run* em `ValidadorTest`.

## Stack

Kotlin 2.0 · Jetpack Compose (BOM 2024.09) · Material 3 · Navigation Compose · Room 2.6 (KSP) · Firebase Auth · Coroutines/Flow
