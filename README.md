## 1. Pré-requisitos

Para executar o aplicativo, é necessário ter instalado:

- Flutter SDK 3.44 ou superior.
- Dart SDK 3.12 ou superior.
- Android Studio.
- Android SDK e um emulador Android configurado.

Para verificar as instalações, execute no terminal:

flutter --version
dart --version
flutter doctor -v

Caso alguma ferramenta não esteja instalada ou configurada, será necessário realizar sua instalação antes de continuar.

## 2. Preparar o projeto

Após baixar e extrair o ZIP do repositório, abra a pasta `flutter` no Android Studio.

Caso a pasta `android` não esteja presente, abra um terminal dentro da pasta `flutter` e execute:

flutter create .

Em seguida, instale as dependências:

flutter pub get

## 3. Configuração do backend e banco de dados

O projeto utiliza uma API REST desenvolvida em Java com Spring Boot, hospedada na plataforma Render.

O backend é executado em um servidor externo, responsável por receber as requisições do aplicativo, processar as operações e acessar o Firebase Cloud Firestore.

A URL pública da API já está configurada como endereço padrão no arquivo:

api_client.dart

O aplicativo utiliza esse endereço automaticamente, não sendo necessário informar um IP local ou iniciar o backend no computador.

O banco de dados e a autenticação também estão hospedados no Firebase, permanecendo disponíveis independentemente do computador utilizado para executar o aplicativo.


Para verificar se a API está disponível, acesse:

https://urban-park-api.onrender.com/api/health


##4. Execução local do backend (opcional)

O código-fonte completo do backend está disponível na pasta `backend`.

Caso seja necessário executar a API localmente, é preciso possuir:

- Java JDK 17 ou superior.
- Apache Maven.
- Credenciais próprias do Firebase Admin SDK, vinculadas ao mesmo projeto Firebase utilizado pelo aplicativo.

Para verificar as ferramentas:

java -version
mvn -version

Caso alguma delas não esteja instalada, será necessário realizar sua instalação.

### Configuração das credenciais Firebase

Para acessar o Firestore localmente, gere uma chave privada de conta de serviço no Firebase Console, armazene o arquivo JSON fora da pasta do projeto.

No PowerShell, configure a variável de ambiente:

$env:GOOGLE_APPLICATION_CREDENTIALS="C:\firebase-keys\suaKey.json"

### Iniciar o backend

Abra um terminal na pasta `backend` e execute:

mvn spring-boot:run

### Alterar o endereço da API no Flutter

Para utilizar o backend local, abra:


flutter/lib/services/api_client.dart


Localize a configuração `baseUrl` e altere temporariamente o endereço padrão para:

static const String baseUrl = String.fromEnvironment(
  'API_BASE_URL',
  defaultValue: 'http://10.0.2.2:8080/api',
);

O endereço `10.0.2.2` permite que o emulador Android acesse o backend executado no computador.

Caso esteja utilizando um dispositivo físico, substitua pelo endereço IPv4 do computador, por exemplo:

defaultValue: 'http://192.168.0.15:8080/api',

Nesse caso, o computador e o celular devem estar conectados à mesma rede Wi-Fi.

## 4. Tecnologias utilizadas

- Flutter e Dart: desenvolvimento da interface mobile.
- Java e Spring Boot: desenvolvimento da API REST.
- Firebase Authentication: cadastro e autenticação de usuários.
- Firebase Cloud Firestore: armazenamento dos dados.
- Render: hospedagem do backend.
- Docker: empacotamento e execução do backend no servidor.
