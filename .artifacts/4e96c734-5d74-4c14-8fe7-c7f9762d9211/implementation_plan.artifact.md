# Formatação e Melhoria de Legibilidade do Projeto

Este plano visa formatar o código-fonte do projeto "Controle de Estoque" para seguir as convenções de estilo do Kotlin e do Jetpack Compose, tornando-o mais legível e fácil de manter. Atualmente, muitos arquivos estão com código excessivamente condensado (estilo de linha única).

## User Review Required

> [!NOTE]
> As alterações são puramente estéticas e de organização de código. Não haverá mudanças na lógica de negócio ou nas funcionalidades do aplicativo.

## Proposed Changes

### Data Layer

#### [MODIFY] [InventoryModels.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/data/InventoryModels.kt)
- Expandir as classes de dados e enums para múltiplas linhas.
- Adicionar espaços entre membros de classes.

#### [MODIFY] [LocalInventoryStore.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/data/LocalInventoryStore.kt)
- Quebrar longas cadeias de chamadas (JSON parsing/saving) em múltiplas linhas.
- Remover o uso excessivo de ponto e vírgula para separar comandos na mesma linha.

---

### UI Layer - Components & Styles

#### [MODIFY] [AppColors.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/ui/AppColors.kt)
- Organizar as definições de cores em linhas separadas.

#### [MODIFY] [CommonComponents.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/ui/components/CommonComponents.kt)
- Formatar Composables para seguir o padrão de indentação do Compose.
- Quebrar parâmetros de funções e modificadores em múltiplas linhas onde apropriado.

---

### UI Layer - Screens

#### [MODIFY] [LoginScreen.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/ui/screens/LoginScreen.kt)
- Organizar a estrutura da UI (Column, Row, Box) com indentação adequada.
- Melhorar a legibilidade dos blocos de estado (`remember`) e eventos de clique.

#### [MODIFY] [StocksScreen.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/ui/screens/StocksScreen.kt)
- Expandir a `LazyColumn` e os itens de lista.
- Formatar diálogos e lógica condicional.

#### [MODIFY] [InventoryScreen.kt](file:///C:/Users/gdgar/AndroidStudioProjects/Projetoxisdojonas/app/src/main/java/xis/jonas/projeto/ui/screens/InventoryScreen.kt)
- Organizar o estado da tela e a lógica de filtragem.
- Formatar `ProductCard` e `ProductDialog` para melhor leitura.

## Verification Plan

### Manual Verification
- Compilar o projeto para garantir que nenhuma sintaxe foi quebrada.
- Executar o aplicativo e navegar pelas telas (Login, Lista de Estoques, Itens do Estoque) para verificar se a interface continua funcionando exatamente como antes.
