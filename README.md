# GameMaker Mobile — protótipo Android

Este repositório contém a primeira base de um aplicativo Android independente com duas frentes:
1. **IDE móvel:** abrir/inspecionar `.yyp`, abrir/editar texto `.gml` e salvar uma cópia.
2. **Runtime experimental:** área inicial para desenvolver um motor de execução independente.

## Importante: compatibilidade
Este projeto **não é o GameMaker oficial**, não inclui código proprietário da YoYo Games e ainda **não executa diretamente projetos GameMaker**. A leitura `.yyp` é inicial e não cobre todos os formatos/recursos. O runtime ainda é uma tela de protótipo. A execução integral de projetos exige implementar um runtime próprio compatível por etapas ou usar uma integração oficial/licenciada quando disponível. Não promete compatibilidade com bytecode VM/YYC.

## Desenvolver somente pelo Android
Não é necessário instalar Android Studio no celular. O fluxo recomendado é:
- usar um navegador Android para criar um repositório GitHub e enviar os arquivos deste projeto;
- o GitHub Actions compila o APK em uma máquina Linux na nuvem;
- baixar o APK gerado na seção **Actions → execução mais recente → Artifacts**.

### Passos
1. Extraia o ZIP no celular usando o gerenciador de arquivos.
2. Entre no GitHub pelo navegador e crie um repositório chamado `GameMakerMobile`.
3. Envie o conteúdo da pasta para a raiz do repositório. Certifique-se de que `.github/workflows/android-apk.yml` também foi enviado.
4. Abra a aba **Actions** do repositório e habilite workflows, se o GitHub solicitar.
5. Execute **Build Android APK** em **Run workflow**, ou faça um commit na branch `main`.
6. Quando a execução terminar com sucesso, abra a execução e baixe o artefato `GameMakerMobile-debug-apk`.
7. Extraia o APK e instale-o no seu Android. O sistema pode pedir autorização para instalar apps obtidos pelo navegador/gerenciador de arquivos; só prossiga se reconhecer que o APK veio do seu próprio repositório e a compilação terminou com sucesso.

## Configuração da compilação
- Android Gradle Plugin: 8.7.3
- Gradle: 8.9
- JDK: 17
- compileSdk: 35
- minSdk: 26
- Kotlin: 2.0.21

A combinação AGP 8.7 e Gradle 8.9 é compatível; AGP 8.x requer JDK 17. Confira a documentação oficial antes de atualizar versões.

## Estrutura
```text
GameMakerMobile/
├── .github/
│   └── workflows/
│       └── android-apk.yml
├── app/
│   ├── build.gradle.kts
│   └── src/main/
│       ├── AndroidManifest.xml
│       └── java/com/example/gamemakermobile/
│           ├── MainActivity.kt
│           └── ProjectInspector.kt
├── build.gradle.kts
├── gradle.properties
├── settings.gradle.kts
└── README.md
```

## Limitações desta versão 0.1.0
- Importa um arquivo `.yyp` individual via seletor do Android; não importa ainda a pasta completa de projeto.
- Lista nomes de recursos quando encontrados no JSON.
- Abre um `.gml` e permite editar o texto.
- Salva o texto editado como uma nova cópia `.gml`.
- A aba Runtime é apenas uma tela de demonstração.
- Ainda não há editor visual de sprites, objetos ou salas, parser GML, execução de código, depurador ou exportação de jogos.

## Próximas entregas
1. Importar pastas inteiras e manter a árvore de recursos.
2. Editor GML com numeração de linhas, destaque de sintaxe e desfazer/refazer.
3. Navegadores/editores de sprites, objetos, eventos e rooms.
4. Runtime 2D independente com um subconjunto documentado de funcionalidades.
5. Integração com fluxo oficial de exportação Android, respeitando licenças e ferramentas oficiais.
