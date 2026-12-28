# Nébula — assistente financeiro por voz (Windows + Laragon)

Projeto educacional em Java 21, Spring Boot, Spring AI e ferramentas gratuitas executadas localmente. **Não usa Docker, OpenAI, chave de API, créditos ou cartão.**

## Tecnologias
- **Ollama + Qwen 2.5 3B:** interpretação de linguagem e Tool Calling.
- **faster-whisper:** transcrição de áudio em português.
- **pyttsx3:** síntese de voz usando as vozes do Windows.
- **Laragon / MySQL:** banco de dados local.
- **Spring Boot + Spring AI:** API e integração.

## 1. Requisitos
- Windows 10/11.
- Laragon com MySQL iniciado.
- Java JDK 21.
- Python 3.11 (necessário para o script automático `iniciar_audio.bat`).
- Gradle 8.14.3 ou superior (ou IntelliJ IDEA com suporte a projetos Gradle).
- Ollama instalado para Windows.

## 2. Preparar o banco pelo Laragon
1. Abra o Laragon e clique em **Start All** (ou inicie apenas MySQL).
2. Abra HeidiSQL pelo Laragon ou phpMyAdmin.
3. Execute:

```sql
CREATE DATABASE nebula
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;
```

A configuração padrão do projeto usa `localhost:3306`, usuário `root` e senha vazia, que é o padrão comum de instalações locais do Laragon. Se sua instalação tiver outra senha ou porta, defina as variáveis de ambiente `MYSQLUSER`, `MYSQLPASSWORD` e `MYSQLPORT`.

## 3. Preparar a IA local
1. Instale Ollama para Windows pelo site oficial: https://ollama.com/download
2. Abra o PowerShell e execute:

```powershell
ollama pull qwen2.5:3b
```

3. Confira se o Ollama está respondendo:

```powershell
ollama list
```

O Ollama deve continuar aberto em segundo plano. Não precisa de chave de API.

## 4. Iniciar o serviço de áudio
1. Instale Python 3.11 e marque **Add Python to PATH** durante a instalação.
2. Dê duplo clique em `iniciar_audio.bat`.
3. Na primeira execução, o script cria um ambiente virtual e instala as bibliotecas.
4. O Whisper baixa o modelo `base` na primeira transcrição. Isso exige internet e espaço em disco, mas não gera cobrança.

Quando aparecer que o Uvicorn está rodando em `127.0.0.1:8001`, deixe essa janela aberta.

## 5. Iniciar a API Java
1. Confirme que Laragon/MySQL e Ollama estão ativos.
2. Abra um terminal na pasta raiz do projeto.
3. Execute `gradle bootRun` ou abra a pasta raiz no IntelliJ IDEA, aguarde a importação do projeto Gradle e execute `NebulaApplication`. O projeto usa Spring Boot 3.5.15 e Spring AI 1.1.8.
4. A API ficará em `http://localhost:8080`.

## 6. Testar

Os comandos abaixo pressupõem que a API Java e o serviço de áudio estejam em execução. Para testar apenas texto, o serviço de áudio não é necessário.
- API: `http://localhost:8080/actuator/health`
- Áudio: `http://localhost:8001/health`

### Enviar texto
```powershell
curl.exe -X POST http://localhost:8080/api/v1/assistente/texto `
  -H "Content-Type: application/json" `
  -d '{"mensagem":"Registre uma despesa de 32,50 reais com almoço na categoria alimentação"}'
```

### Enviar áudio
```powershell
curl.exe -X POST http://localhost:8080/api/v1/assistente/audio -F "arquivo=@comando.wav"
```

### Consultar lançamentos
```powershell
curl.exe http://localhost:8080/api/v1/lancamentos
```

## Observações
- O código-fonte é versionado no Git; ambientes virtuais Python, arquivos locais e saídas de compilação ficam fora do commit pelo `.gitignore`.
- O modelo Qwen 2.5 3B e o Whisper são executados localmente. A primeira instalação baixa os modelos.
- O desempenho depende da memória e do processador. Em computadores modestos, a primeira resposta pode demorar.
- A voz gerada pelo pyttsx3 usa as vozes disponíveis no Windows; a naturalidade varia conforme as vozes instaladas.
- Não exponha a API publicamente sem autenticação e proteção. Não use dados financeiros reais.
- O modelo pode interpretar uma fala incorretamente. Confira os dados antes de confiar nos lançamentos.
- O projeto é local; não precisa hospedar modelos em Railway.

## Estrutura
- `domain`: regras e modelos financeiros.
- `application`: casos de uso e ferramentas.
- `infrastructure/ai`: integração Spring AI/Ollama e serviço de áudio.
- `infrastructure/http`: endpoints REST.
- `infrastructure/persistence`: MySQL/JPA.
- `audio-service`: transcrição e síntese local.

**Nébula** — suas finanças, sem mensalidade de IA.
