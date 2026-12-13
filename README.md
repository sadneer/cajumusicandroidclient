# CajuMusic Android

Cliente Android para reproduzir músicas de um servidor CajuMusic.

## Recursos

- Reprodução e controle da fila
- Visualização de pastas, álbuns e artistas
- Busca de faixas, álbuns e artistas
- Letras quando disponíveis no servidor
- Player redesenhado com barra de progresso discreta e fila acessível
- Temas Claro, Escuro, Nord, Dracula e Gruvbox
- Equalizador com bandas e predefinições do Android (compatibilidade depende do dispositivo e da sessão de áudio)
- Pareamento do dispositivo por QR code

## Instalação e conexão

Baixe o APK na página de [releases do CajuMusic Android](https://github.com/sadneer/cajumusicandroidclient/releases) e instale-o no dispositivo. Na primeira abertura, leia o QR code em `Configurações > Parear dispositivo` no cliente web do CajuMusic ou informe os dados do servidor manualmente.

## Compilação

No Windows, com o Android SDK instalado:

```powershell
.\gradlew.bat :app:assembleDebug
```

O APK de depuração será gerado em `app/build/outputs/apk/debug/`.

## Testes

Execute os testes unitários do app e do módulo de autenticação:

```powershell
.\gradlew.bat :app:testDebugUnitTest :auth:testDebugUnitTest
```

## Créditos e licença

Este projeto é um fork do [cliente Android Swing Music](https://github.com/swingmx/android). As funcionalidades originais são mantidas; as alterações deste fork incluem a identidade visual CajuMusic, temas e melhorias na experiência do player.

O código continua distribuído sob a licença AGPL-3.0. Consulte o arquivo `LICENSE`.
