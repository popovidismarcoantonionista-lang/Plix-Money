# Plix Money - Aplicativo Android

Um aplicativo completo para ganhar dinheiro assistindo anúncios, com sistema de pontos e pagamentos automáticos via Pix.

## 🚀 Funcionalidades

### 1. Tela de Boas-vindas
- Logotipo personalizado
- Slogan atrativo
- Botão "Começar" para iniciar o app

### 2. Tela de Cadastro/Login
- Cadastro com nome, e-mail e chave Pix
- Login rápido para testes
- Autenticação via Firebase
- Opção de alternar entre cadastro e login

### 3. Dashboard Principal
- Exibição do saldo em pontos
- Conversão automática para reais (1000 pontos = R$ 1,00)
- Botão "Ganhar Pontos" para navegar para tela de ganhos
- Botão "Sacar" para solicitar pagamentos

### 4. Tela de Ganhos
- **Vídeo Recompensado**: 10 pontos por visualização completa
- **Anúncio Intersticial**: 5 pontos por visualização
- Integração com Unity Ads
- Atualização automática do saldo após visualização
- Sistema de recarregamento automático de anúncios

### 5. Tela de Saque
- Campo para inserir quantidade de pontos
- Validação de valor mínimo (1000 pontos)
- Botão "Confirmar Saque via Pix"
- Sistema de pagamentos automáticos em até 24h
- Dedução automática dos pontos do saldo

### 6. Tela de Histórico
- Lista completa de pagamentos
- Data, valor em pontos e reais
- Status dos pagamentos (Pendente, Concluído, Falhou)
- Interface moderna com cards

## 🎨 Design e Interface

- **Tema**: Cores verde e preto (Material Design 3)
- **Interface**: Moderna e intuitiva
- **Ícones**: Simples e funcionais
- **Responsividade**: Adaptável a diferentes tamanhos de tela
- **Animações**: Transições suaves entre telas

## 🔧 Configuração

### Pré-requisitos
- Android Studio Arctic Fox ou superior
- Android SDK 24+
- Conta no Firebase
- Conta no Unity Ads

### 1. Configuração do Firebase

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Crie um novo projeto
3. Adicione um app Android com package `com.plixmoney.app`
4. Baixe o arquivo `google-services.json`
5. Substitua o arquivo existente na pasta `app/`

### 2. Configuração do Unity Ads

1. Acesse [Unity Dashboard](https://dashboard.unity3d.com/)
2. Crie um novo projeto ou use um existente
3. Obtenha o Game ID
4. Substitua o valor em `PlixMoneyApp.UNITY_GAME_ID`
5. Configure os placements:
   - `video_rewarded` para vídeos recompensados
   - `interstitial` para anúncios intersticiais

### 3. Configuração do Projeto

1. Clone o repositório
2. Abra o projeto no Android Studio
3. Sincronize as dependências Gradle
4. Configure as variáveis de ambiente se necessário

## 📱 Estrutura do Projeto

```
app/
├── src/main/
│   ├── java/com/plixmoney/app/
│   │   ├── data/
│   │   │   ├── model/          # Modelos de dados
│   │   │   └── repository/     # Repositórios
│   │   ├── ads/                # Gerenciador Unity Ads
│   │   └── ui/                 # Interfaces do usuário
│   │       ├── splash/         # Tela de splash
│   │       ├── welcome/        # Tela de boas-vindas
│   │       ├── auth/           # Autenticação
│   │       ├── main/           # Atividade principal
│   │       ├── dashboard/      # Dashboard
│   │       ├── earnings/       # Ganhos
│   │       ├── withdraw/       # Saques
│   │       └── history/        # Histórico
│   └── res/                    # Recursos (layouts, strings, cores)
└── build.gradle                # Configurações de build
```

## 🔐 Segurança

- Autenticação via Firebase Auth
- Validação de dados em todas as telas
- Proteção contra valores negativos
- Verificação de saldo antes de saques

## 💰 Sistema de Pontos

- **Conversão**: 1000 pontos = R$ 1,00
- **Vídeo Recompensado**: 10 pontos
- **Anúncio Intersticial**: 5 pontos
- **Valor mínimo para saque**: 1000 pontos

## 🚀 Como Executar

1. **Clone o repositório**
   ```bash
   git clone https://github.com/seu-usuario/plix-money-app.git
   cd plix-money-app
   ```

2. **Configure as credenciais**
   - Substitua `google-services.json` com suas credenciais Firebase
   - Atualize o Game ID do Unity Ads

3. **Abra no Android Studio**
   - Sincronize o projeto
   - Aguarde o download das dependências

4. **Execute no dispositivo/emulador**
   - Conecte um dispositivo Android ou inicie um emulador
   - Clique em "Run" no Android Studio

## 📋 Testes

### Login Rápido
- Use o botão "Login Rápido" para testes
- Email: `teste@plixmoney.com`
- Senha: Gerada automaticamente

### Funcionalidades de Teste
- Visualização de anúncios (Unity Ads)
- Acúmulo de pontos
- Solicitação de saques
- Navegação entre telas

## 🔄 Atualizações e Manutenção

### Unity Ads
- Os anúncios são recarregados automaticamente
- Sistema de fallback para erros
- Monitoramento de status dos anúncios

### Firebase
- Sincronização em tempo real
- Backup automático dos dados
- Escalabilidade automática

## 📞 Suporte

Para dúvidas ou problemas:
1. Verifique a configuração do Firebase
2. Confirme as credenciais do Unity Ads
3. Verifique a conexão com a internet
4. Consulte os logs do Android Studio

## 📄 Licença

Este projeto é desenvolvido para fins educacionais e comerciais. Todos os direitos reservados.

---

**Plix Money** - Transformando visualizações em dinheiro real! 💚💰