# mGBA-Play — Plano de Android nativo

> Documento de arquitetura inicial. Nenhuma implementação Android foi substituída ainda.

## Objetivo

Criar versões para Android (celulares/tablets) e Android TV com interface 100% nativa, em português do Brasil, sem WebView no caminho de emulação. Preservar o núcleo mGBA, o multiplayer por cabo link virtual, os saves e o máximo possível da lógica já implementada.

## Auditoria do estado atual

- O repositório é um fork de `Spuds0588/mgba-splitscreen`, branch principal `master`.
- O código do emulador fica em `mgba-splitscreen/`; o restante do repositório contém o código-fonte mGBA.
- O desktop usa `libmgba` compilado como biblioteca estática, um backend Rust e uma interface HTML/JavaScript.
- `src-tauri/src/gba.rs` encapsula uma instância `mCore`, ROM, frames, teclas e saves.
- `src-tauri/src/emulation.rs` gerencia múltiplas instâncias, sincronização lockstep, loop de emulação, frames e áudio.
- O Android atual é uma shell Tauri: `build.rs` retorna antes de compilar o núcleo nativo, `lib.rs` exclui os módulos de emulação com `cfg(target_os = "android")`, e o Gradle inclui a dependência AndroidX WebKit. O APK usa a engine WebAssembly na WebView.
- A configuração Android existente declara minSdk 24 e já marca touchscreen/gamepad como recursos opcionais e inclui a categoria Leanback para Android TV.
- O backend atual de áudio local usa ALSA via carregamento dinâmico, portanto não pode ser reutilizado como saída de áudio Android sem uma camada própria.
- O projeto original tem código de emulação valioso e não deve ser reescrito antes de uma prova de integração nativa.

## Arquitetura proposta

### Camada Android — Kotlin

- Aplicativo Android nativo, sem Tauri e sem WebView.
- Jetpack Compose + Material 3 para biblioteca, menus, configurações e navegação.
- Uma única experiência adaptável: navegação por toque em celulares e foco/DPAD/controle remoto em Android TV.
- `SurfaceView` dedicado ao jogo, separado da UI Compose para evitar recomposição no caminho de vídeo.
- Android Storage Access Framework para selecionar ROMs e arquivos de save, sem pedir acesso amplo ao armazenamento.
- `AudioTrack` (ou backend Android equivalente) para reproduzir PCM vindo do motor.
- Package inicial proposto: `com.breno2840.mgbaplay`.

### Motor nativo — C / mGBA

- Compilar `libmgba` com Android NDK por ABI, em vez de gerar WebAssembly para Android.
- Manter o núcleo mGBA como fonte da emulação e do cabo link.
- Começar com uma ABI moderna arm64-v8a; decidir suporte adicional depois de validar dependências, desempenho e aparelhos-alvo.
- Não prometer quatro instâncias em TV de baixo custo antes de medir CPU, RAM e temperatura em hardware real.

### Orquestração — Rust + JNI

- Reaproveitar `GbaInstance` e `EmulationManager` sempre que a separação de plataforma permitir.
- Extrair a lógica de emulação para um módulo/core Rust multiplataforma, separado dos comandos Tauri, servidor desktop e backend ALSA.
- Criar uma ponte JNI pequena e estável entre Kotlin e Rust: iniciar/parar sessão, carregar ROM, configurar jogadores, enviar estado de botões, pausar, turbo e operações de save/state.
- Evitar cópias de frame desnecessárias. A primeira prova pode entregar buffers RGBA para validar o fluxo; depois escolher renderização por Surface/ANativeWindow ou OpenGL ES conforme os resultados.
- Implementar áudio Android separadamente, mantendo o loop de emulação independente de bloqueios de áudio.

### Controles remotos por Wi-Fi local

- O aparelho principal executa todos os núcleos e renderiza o jogo.
- Até quatro jogadores podem ser associados a controles físicos ou celulares-controladores.
- O aparelho principal hospeda uma sessão LAN com código/token temporário e QR code.
- O celular-controlador abre uma página web leve no navegador; não instala o emulador e não recebe vídeo nem ROM.
- A página envia somente eventos de pressionar/soltar botões para o jogador associado.
- Implementar heartbeat, reconexão, expiração da sessão e limpeza de botões ao desconectar, para impedir teclas presas.
- O servidor LAN deve aceitar conexões da rede local, não ficar limitado a `127.0.0.1`; autenticação e validação de origem serão obrigatórias.

## Plano de implementação por etapas

1. **Fundação e build nativo:** criar módulo Android independente da shell Tauri, configurar Gradle/NDK/CMake e compilar uma biblioteca mGBA mínima para arm64-v8a.
2. **Prova JNI:** criar/liberar uma instância mGBA, carregar uma ROM selecionada pelo SAF, executar frames e enviar input; validar ciclo de vida e liberação de recursos.
3. **Tela de jogo:** SurfaceView, proporção GBA correta, áudio via AudioTrack e controles físicos/DPAD.
4. **Multiplayer local:** reutilizar o coordenador lockstep existente e validar 1, 2 e 4 instâncias; adicionar layout de telas adaptável.
5. **Biblioteca e saves:** biblioteca local, recentes, saves de bateria e save states conjuntos.
6. **Controles por QR/Wi-Fi:** servidor LAN autenticado e página de controle responsiva em português.
7. **Android TV e otimização:** foco/DPAD, banner Leanback, ausência de dependência de touchscreen, consumo de RAM/CPU, retomada após suspensão e testes em TV box real.
8. **Tradução e acabamento:** remover textos em inglês da interface Android, acessibilidade, Material 3 e testes de regressão.

## Primeiro marco verificável

Um APK Android nativo que:
- abre sem Tauri/WebView;
- carrega uma ROM por seletor de arquivos;
- executa uma instância do mGBA por JNI;
- exibe a imagem em SurfaceView;
- responde a um controle físico;
- pausa e encerra o motor corretamente.

Só depois desse marco devemos integrar a sessão de 2–4 jogadores. Assim isolamos problemas de toolchain/NDK/JNI antes de depurar sincronização multiplayer.

## Compatibilidade e decisões em aberto

- O minSdk 24 atual é apenas o valor da shell Tauri existente, não uma garantia de que o novo motor nativo terá suporte a todo aparelho API 24.
- A lista final de ABIs depende da compilação real do mGBA e dos requisitos de NDK.
- A quantidade de instâncias por dispositivo será definida por testes, não por promessa fixa.
- A arquitetura desktop/Tauri deve continuar funcionando; as mudanças Android serão isoladas por módulos e configuração de build.
- A interface final será em português do Brasil. A tradução não deve alterar nomes próprios, formatos de ROM ou termos técnicos necessários.

## Licença e atribuição

O projeto declara MPL-2.0. Manter os avisos de copyright e a licença do mGBA e das dependências. Alterações em arquivos cobertos pela MPL devem respeitar as obrigações de disponibilização do código-fonte aplicáveis à licença.
