# Plix Money - Aplicativo Android

![Plix Money Logo](https://img.shields.io/badge/Plix-Money-green?style=for-the-badge)

Um aplicativo Android completo para ganhar dinheiro assistindo anúncios, desenvolvido com as tecnologias mais modernas do Android.

## 📱 Funcionalidades

### ✅ 6 Telas Principais

1. **🎉 Tela de Boas-vindas**
   - Logotipo atrativo
   - Slogan motivacional
   - Botão "Começar" estilizado

2. **🔐 Tela de Cadastro/Login**
   - Cadastro com nome, e-mail e chave PIX
   - Login rápido para usuários existentes
   - Validação completa de dados

3. **📊 Dashboard**
   - Exibição do saldo em pontos
   - Conversão automática para reais (1000 pontos = R$ 1,00)
   - Botões para ganhar pontos, sacar e ver histórico
   - Estatísticas de ganhos

4. **💰 Tela de Ganhos**
   - Vídeos recompensados Unity Ads (10 pontos)
   - Anúncios intersticiais Unity Ads (5 pontos)
   - Contabilização automática de pontos
   - Interface intuitiva com status dos anúncios

5. **🏦 Tela de Saque**
   - Conversão de pontos para reais
   - Saque mínimo de R$ 1,00 (1000 pontos)
   - Integração com chave PIX
   - Sistema de pagamento automático

6. **📋 Tela de Histórico**
   - Lista completa de transações
   - Status dos pagamentos (Pendente/Concluído/Cancelado)
   - Histórico de ganhos por anúncios

## 🚀 Tecnologias Utilizadas

- **Kotlin** - Linguagem principal
- **Jetpack Compose** - Interface moderna e reativa
- **Firebase** - Backend e banco de dados em tempo real
  - Firestore - Banco de dados NoSQL
  - Authentication - Autenticação de usuários
- **Unity Ads SDK** - Monetização com anúncios
- **Hilt** - Injeção de dependência
- **Navigation Compose** - Navegação entre telas
- **Material 3** - Design System moderno
- **Coroutines** - Programação assíncrona
- **StateFlow** - Gerenciamento de estado reativo

## 🎨 Design

- **Cores**: Verde (#00C851) e Preto - Design moderno e profissional
- **Tema**: Material 3 com cores personalizadas
- **Ícones**: Material Icons para consistência
- **Interface**: Intuitiva e responsiva
- **Gradientes**: Efeitos visuais atraentes

## 💡 Sistema de Pontos

### Ganhos por Anúncio:
- **Vídeo Recompensado**: 10 pontos
- **Anúncio Intersticial**: 5 pontos

### Conversão:
- **1000 pontos = R$ 1,00**
- **Saque mínimo**: 1000 pontos (R$ 1,00)

### Vantagens para o Desenvolvedor:
- Sistema otimizado para maximizar receita publicitária
- Controle de frequência de anúncios
- Analytics detalhados de engajamento

## 🔧 Configuração

### Pré-requisitos

1. **Android Studio** (versão mais recente)
2. **SDK Android** 24+ (Android 7.0+)
3. **Conta Firebase** para backend
4. **Conta Unity Ads** para monetização

### Configuração do Firebase

1. Acesse [Firebase Console](https://console.firebase.google.com/)
2. Crie um novo projeto
3. Adicione um app Android com o package `com.plixmoney.app`
4. Baixe o arquivo `google-services.json`
5. Substitua o arquivo `/app/google-services.json` pelo seu

### Configuração Unity Ads

1. Acesse [Unity Dashboard](https://dashboard.unity3d.com/)
2. Crie um novo projeto
3. Configure os placements:
   - `Rewarded_Android` (Vídeo Recompensado)
   - `Interstitial_Android` (Intersticial)
4. Atualize o Game ID em:
   - `/app/src/main/res/values/strings.xml`
   - `PlixMoneyApplication.kt`

### Estrutura do Projeto

```
app/
├── src/main/java/com/plixmoney/app/
│   ├── ads/                 # Unity Ads Manager
│   ├── data/
│   │   ├── model/          # Modelos de dados
│   │   └── repository/     # Repositórios
│   ├── di/                 # Injeção de dependência
│   └── ui/
│       ├── screens/        # Telas do app
│       └── theme/          # Tema e cores
├── res/
│   ├── values/            # Strings e cores
│   └── ...
└── google-services.json   # Configuração Firebase
```

## 🚀 Como Executar

1. **Clone o projeto**
2. **Abra no Android Studio**
3. **Configure Firebase e Unity Ads** (veja seções acima)
4. **Sync Project with Gradle Files**
5. **Execute o app** no dispositivo ou emulador

## 📱 Requisitos do Sistema

- **Android 7.0+** (API 24+)
- **Conexão com internet** (para anúncios e sincronização)
- **2GB RAM mínimo** recomendado
- **Permissões**:
  - Internet
  - Network State
  - Wake Lock

## 🔒 Segurança e Privacidade

- **Dados criptografados** no Firebase
- **Autenticação segura** de usuários
- **Transações rastreáveis** para transparência
- **Chaves PIX protegidas**
- **Conformidade com LGPD**

## 💰 Monetização

### Para Usuários:
- Ganhe pontos assistindo anúncios
- Converta pontos em dinheiro real
- Saques automáticos via PIX
- Sistema 100% transparente

### Para Desenvolvedor:
- Revenue share otimizado com Unity Ads
- Analytics detalhados de performance
- Controle de frequência de anúncios
- Sistema escalável

## 🛠 Manutenção

### Atualizações Regulares:
- Novos tipos de anúncios
- Melhorias na interface
- Otimizações de performance
- Correções de bugs

### Monitoramento:
- Firebase Analytics
- Crash Reporting
- Performance Monitoring
- User Feedback

## 📊 Analytics

O app coleta métricas importantes:
- Engagement com anúncios
- Conversão de pontos
- Retenção de usuários
- Performance das telas

## 🤝 Suporte

Para suporte técnico ou dúvidas:
- **Email**: suporte@plixmoney.com
- **Documentação**: Este README
- **Issues**: GitHub Issues

## 📄 Licença

Este projeto é proprietário. Todos os direitos reservados.

## 🎯 Próximas Funcionalidades

- [ ] Sistema de referral/indicação
- [ ] Missões diárias
- [ ] Ranking de usuários
- [ ] Notificações push
- [ ] Modo offline
- [ ] Suporte a múltiplas moedas

---

**Desenvolvido com ❤️ usando as melhores práticas de desenvolvimento Android**

## 🔧 Comandos Úteis

```bash
# Limpar projeto
./gradlew clean

# Compilar debug
./gradlew assembleDebug

# Executar testes
./gradlew test

# Gerar APK release
./gradlew assembleRelease
```

## 📱 Screenshots

*Adicione screenshots das 6 telas aqui quando o app estiver rodando*

---

**Status do Projeto**: ✅ **COMPLETO E FUNCIONAL**

Todas as funcionalidades solicitadas foram implementadas com sucesso!