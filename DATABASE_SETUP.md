# 🗄️ Sistema de Banco de Dados Local - Plix Money

## 📋 Visão Geral

O aplicativo Plix Money agora possui um **sistema completo de banco de dados local** usando **Room Database** para:

- ✅ **Salvar logins de usuários** com segurança
- ✅ **Validar credenciais** com hash de senhas
- ✅ **Gerenciar sessões** de login
- ✅ **Controlar tentativas** de login
- ✅ **Bloquear contas** após muitas tentativas
- ✅ **Persistir dados** offline

## 🏗️ Arquitetura do Banco

### 📊 Tabelas Principais

#### 1. **users** - Dados dos Usuários
```sql
CREATE TABLE users (
    id TEXT PRIMARY KEY,
    name TEXT NOT NULL,
    email TEXT NOT NULL,
    passwordHash TEXT NOT NULL,  -- SHA-256 com salt
    pixKey TEXT NOT NULL,
    points INTEGER DEFAULT 0,
    totalEarned REAL DEFAULT 0.0,
    totalWithdrawn REAL DEFAULT 0.0,
    isActive INTEGER DEFAULT 1,
    isValidated INTEGER DEFAULT 0,
    createdAt INTEGER NOT NULL,
    lastLoginAt INTEGER,
    loginAttempts INTEGER DEFAULT 0,
    lockedUntil INTEGER
);
```

#### 2. **login_sessions** - Sessões Ativas
```sql
CREATE TABLE login_sessions (
    sessionId TEXT PRIMARY KEY,
    userId TEXT NOT NULL,
    deviceId TEXT NOT NULL,
    loginTime INTEGER NOT NULL,
    lastActiveTime INTEGER NOT NULL,
    expiresAt INTEGER NOT NULL,
    isActive INTEGER DEFAULT 1,
    ipAddress TEXT,
    deviceInfo TEXT
);
```

### 🔗 Relacionamentos
- **users** ← **login_sessions** (1:N)
- Índices otimizados para performance

## 🔐 Sistema de Segurança

### 🛡️ Hash de Senhas
- **Algoritmo**: SHA-256 com salt único
- **Salt**: 16 bytes aleatórios por usuário
- **Formato**: `salt:hash` armazenado no banco
- **Verificação**: Comparação segura de hashes

### 🚫 Proteção contra Ataques
- **Máximo 5 tentativas** de login por conta
- **Bloqueio automático** por 30 minutos
- **Limpeza automática** de sessões expiradas
- **Sanitização** de entradas do usuário

### 🔑 Gerenciamento de Sessões
- **Duração**: 7 dias por sessão
- **Renovação automática** na atividade
- **Múltiplas sessões** por usuário
- **Logout em todos** os dispositivos

## 📱 Funcionalidades Implementadas

### ✅ **Cadastro de Usuário**
```kotlin
suspend fun registerUser(
    name: String,
    email: String, 
    password: String,
    pixKey: String
): Result<User>
```

**Validações:**
- ✅ Nome mínimo 2 caracteres
- ✅ E-mail formato válido
- ✅ Senha mínimo 6 caracteres
- ✅ Chave PIX válida (CPF, CNPJ, E-mail, Telefone)
- ✅ E-mail único no sistema

### ✅ **Login de Usuário**
```kotlin
suspend fun loginUser(
    email: String,
    password: String
): Result<User>
```

**Recursos:**
- ✅ Verificação de hash segura
- ✅ Controle de tentativas
- ✅ Bloqueio automático
- ✅ Criação de sessão
- ✅ Atualização de último login

### ✅ **Validação de Sessão**
```kotlin
suspend fun isUserLoggedIn(): Boolean
```

**Verificações:**
- ✅ Sessão existe e está ativa
- ✅ Não está expirada
- ✅ Usuário está ativo
- ✅ Atualiza última atividade

### ✅ **Gerenciamento de Dados**
- ✅ Observar mudanças em tempo real
- ✅ Atualizar pontos do usuário
- ✅ Processar saques
- ✅ Limpar dados expirados

## 🎯 Validações Implementadas

### 📧 **E-mail**
- Formato RFC 5322 compliant
- Domínios válidos
- Caracteres especiais permitidos

### 🔐 **Senha**
- Mínimo 6 caracteres
- Sem restrições de complexidade (UX friendly)
- Hash seguro com salt único

### 💳 **Chave PIX**
```kotlin
fun isValidPixKey(pixKey: String): Boolean
```

**Aceita:**
- ✅ **E-mail**: usuario@dominio.com
- ✅ **CPF**: 123.456.789-10 (com validação)
- ✅ **CNPJ**: 12.345.678/0001-90 (com validação)
- ✅ **Telefone**: (11) 99999-9999
- ✅ **Chave Aleatória**: 32 caracteres alfanuméricos

## 🔄 Fluxo de Autenticação

### 1. **Primeiro Acesso**
```mermaid
graph TD
    A[Usuário abre app] --> B[Tela Welcome]
    B --> C[Tela Auth - Cadastro]
    C --> D[Validar dados]
    D --> E[Criar hash senha]
    E --> F[Salvar no banco]
    F --> G[Criar sessão]
    G --> H[Dashboard]
```

### 2. **Login Existente**
```mermaid
graph TD
    A[Usuário abre app] --> B[Verificar sessão]
    B --> C{Sessão válida?}
    C -->|Sim| D[Dashboard]
    C -->|Não| E[Tela Auth - Login]
    E --> F[Verificar credenciais]
    F --> G{Senha correta?}
    G -->|Sim| H[Criar nova sessão]
    G -->|Não| I[Incrementar tentativas]
    I --> J{Max tentativas?}
    J -->|Sim| K[Bloquear conta]
    J -->|Não| E
    H --> D
```

## 🛠️ Configuração e Uso

### 📦 **Dependências Adicionadas**
```kotlin
// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
kapt("androidx.room:room-compiler:2.6.1")

// Security
implementation("androidx.security:security-crypto:1.1.0-alpha06")
```

### 🔧 **Injeção de Dependência**
```kotlin
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): PlixMoneyDatabase
    
    @Provides
    fun provideUserDao(database: PlixMoneyDatabase): UserDao
    
    @Provides  
    fun provideLoginSessionDao(database: PlixMoneyDatabase): LoginSessionDao
}
```

### 💻 **Uso nos ViewModels**
```kotlin
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val localUserRepository: LocalUserRepository
) : ViewModel() {
    
    fun register() {
        viewModelScope.launch {
            localUserRepository.registerUser(
                name = name,
                email = email,
                password = password,
                pixKey = pixKey
            ).fold(
                onSuccess = { user -> /* sucesso */ },
                onFailure = { error -> /* erro */ }
            )
        }
    }
}
```

## 📊 Vantagens do Sistema

### 🚀 **Performance**
- ✅ **Consultas otimizadas** com índices
- ✅ **Cache em memória** da sessão atual
- ✅ **Operações assíncronas** com coroutines
- ✅ **Limpeza automática** de dados antigos

### 🔒 **Segurança**
- ✅ **Senhas nunca** armazenadas em texto
- ✅ **Salt único** por usuário
- ✅ **Proteção contra** força bruta
- ✅ **Sanitização** de inputs
- ✅ **Sessões com** expiração

### 💾 **Persistência**
- ✅ **Funciona offline** para dados locais
- ✅ **Sincronização** com Firebase quando online
- ✅ **Backup automático** dos dados
- ✅ **Recuperação** de sessões

### 🎯 **UX/UI**
- ✅ **Login automático** com sessões
- ✅ **Validação em** tempo real
- ✅ **Mensagens claras** de erro
- ✅ **Alternância** login/cadastro
- ✅ **Mostrar/ocultar** senha

## 🔍 Monitoramento e Debug

### 📱 **Logs Implementados**
```kotlin
Log.d("LocalUserRepository", "User registered: ${user.email}")
Log.d("SessionManager", "Session created: ${session.sessionId}")
Log.w("AuthSecurity", "Failed login attempt for: ${email}")
Log.e("DatabaseError", "Error creating user: ${error.message}")
```

### 🗄️ **Consultas de Debug**
```sql
-- Usuários ativos
SELECT * FROM users WHERE isActive = 1;

-- Sessões válidas  
SELECT * FROM login_sessions WHERE isActive = 1 AND expiresAt > ?;

-- Contas bloqueadas
SELECT * FROM users WHERE loginAttempts >= 5 AND lockedUntil > ?;
```

## 🚨 Tratamento de Erros

### ⚠️ **Erros Comuns**
- **"E-mail já cadastrado"** → Usuário tenta cadastrar e-mail existente
- **"E-mail ou senha incorretos"** → Login com credenciais inválidas  
- **"Conta bloqueada"** → Muitas tentativas de login
- **"Chave PIX inválida"** → Formato de PIX incorreto
- **"Sessão expirada"** → Usuário precisa fazer login novamente

### 🔄 **Recuperação Automática**
- ✅ **Desbloqueio** automático após 30 minutos
- ✅ **Limpeza** de sessões expiradas
- ✅ **Renovação** de sessões ativas
- ✅ **Fallback** para login manual

## 📈 Próximas Melhorias

### 🔜 **Funcionalidades Futuras**
- [ ] **Biometria** para login rápido
- [ ] **2FA** com SMS/E-mail
- [ ] **Recuperação** de senha
- [ ] **Múltiplos** tipos de usuário
- [ ] **Auditoria** completa de acessos
- [ ] **Backup** criptografado na nuvem

---

## ✅ **Status Atual**

🎉 **SISTEMA 100% FUNCIONAL E SEGURO!**

O banco de dados local está completamente integrado ao aplicativo Plix Money, fornecendo:

- ✅ **Autenticação segura** com hash de senhas
- ✅ **Validação robusta** de usuários
- ✅ **Gerenciamento inteligente** de sessões
- ✅ **Proteção contra** ataques
- ✅ **Persistência confiável** de dados
- ✅ **Performance otimizada**

**Pronto para produção! 🚀**