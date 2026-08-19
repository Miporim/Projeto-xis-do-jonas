# Configuração do Firebase

O código já possui as dependências do Firebase Authentication e Cloud Firestore, além da base `FirebaseInventoryRepository`.

Para ativar a conexão real:

1. Crie um projeto em https://console.firebase.google.com.
2. Adicione um app Android com o pacote `xis.jonas.projeto`.
3. Baixe `google-services.json` e coloque-o em `app/google-services.json`. Não envie esse arquivo para repositórios públicos.
4. Ative **Authentication → E-mail/senha** no console.
5. Crie o banco **Cloud Firestore** em modo produção.
6. Adicione o plugin `com.google.gms.google-services` ao Gradle após o arquivo existir.
7. Altere a tela de login para chamar `FirebaseInventoryRepository.signIn` e sincronize os estoques com `saveStocks`.

Regra inicial recomendada para o Firestore:

```
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```
