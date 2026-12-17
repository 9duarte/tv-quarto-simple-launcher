# Tv Quarto

Abre a Vodafone TV de forma simples numa Android TV, pensado para pessoas com pouca experiência com tecnologia.
Ao ligar a TV, em vez de ficar na entrada TV por cabo, aparece um ecrã com letras grandes:

| Estado | O que aparece |
|--------|---------------|
| Sem internet ainda | "A ligar à internet... Aguarde um momento" (sem botão) |
| Com internet | "Pressione OK para entrar na Vodafone" e o botão **OK - Entrar na Vodafone** já selecionado |

![Ecrã com o botão para entrar na Vodafone](docs/menu.png)

Basta carregar em **OK** no comando para abrir a Vodafone TV.

## Funcionalidades

- **Ecrã inicial normal mantido:** a app **não** substitui o ecrã inicial da TV. O botão da casa do comando continua a levar ao menu normal do Google TV, onde se abre o YouTube ou outras apps.
- **Abre ao ligar a TV:** um serviço em segundo plano arranca com a TV e vigia qual é a app em primeiro plano. Quando a TV abre a entrada TV por cabo (ao ligar ou ao acordar do standby), aparece o ecrã da app.
- **Espera pela internet:** o botão só aparece quando a TV tem internet, para a Vodafone não abrir antes da rede e mostrar o aviso para reiniciar.
- **Letras grandes:** o texto tem 56 sp e o botão 48 sp, com altura de linha definida para as linhas não se sobreporem.
- **Botão já selecionado:** não é preciso navegar, basta carregar em OK.
- **Encontra a Vodafone sozinha:** procura nas apps instaladas pelo nome ou pacote com "vodafone".

## Requisitos

- Android TV com Android 11 (API 30) ou superior. Testado numa Kunft com Android TV 11.
- Vodafone TV instalada (pacote `com.vodafone.vtv.atv.pt`).
- Android Studio e `adb` no computador, com a depuração ativa na TV.

## Instalar

1. Na TV, ativa as opções de programador (Definições, Preferências do dispositivo, Acerca de, carregar 7 vezes em "Build") e liga a **Depuração USB**.
2. Liga o computador à TV pela rede (os dois na mesma rede Wi-Fi):

   ```
   adb connect IP_DA_TV:5555
   ```

   Aceita o pedido de autorização que aparece na TV.

3. Compila e instala a app (Android Studio, botão Run, ou `./gradlew :app:installDebug`).
4. Dá as duas permissões que a app precisa para funcionar em segundo plano:

   ```
   adb shell appops set com.example.tvquarto SYSTEM_ALERT_WINDOW allow
   adb shell appops set com.example.tvquarto GET_USAGE_STATS allow
   ```

5. Abre a app uma vez, para o serviço arrancar. Nos arranques seguintes arranca sozinho.

## Reverter

Desinstalar a app remove tudo e a TV volta ao comportamento normal:

```
adb uninstall com.example.tvquarto
```

## Personalizar

- **Entrada TV por cabo:** `CABLE_TV_PACKAGE` em [`WakeService.kt`](app/src/main/java/com/example/tvquarto/WakeService.kt) indica a app que mostra a TV por cabo (`com.mediatek.wwtv.tvcenter` na Kunft). Noutras TVs é diferente. Para descobrir, muda para a entrada TV (`adb shell input keyevent KEYCODE_TV`) e corre `adb shell dumpsys activity activities | grep mResumedActivity`.
- **Outra app em vez da Vodafone:** a pesquisa é feita em [`VodafoneLauncher.kt`](app/src/main/java/com/example/tvquarto/VodafoneLauncher.kt).
- **Textos e letras:** em [`MainActivity.kt`](app/src/main/java/com/example/tvquarto/MainActivity.kt).
- **Permissões e serviço:** em [`AndroidManifest.xml`](app/src/main/AndroidManifest.xml).

## Limitações

- Nesta TV, o sistema só avisa a app de que arrancou cerca de **1 minuto depois de ligar a TV da ficha**. Até lá a TV fica na entrada TV por cabo. Ao acordar do standby com o comando, o ecrã abre em 1 a 2 segundos.
- Como a entrada TV por cabo abre sempre o ecrã da app, deixa de se poder usar o TV por cabo da própria TV. Os canais vêm da Vodafone TV.
- Depois de a TV reiniciar, o ADB por rede desliga-se e é preciso fazer `adb connect` outra vez (só para instalar ou testar, a app corre sozinha).
- Reinstalar a app pode apagar as permissões do passo 4, é preciso voltar a dá-las.
- Algumas TVs matam serviços em segundo plano para poupar energia. Se o ecrã deixar de aparecer, confirma que o serviço está ativo: `adb shell dumpsys activity services com.example.tvquarto | grep WakeService`.

## Tecnologias

Kotlin, Jetpack Compose e Compose para TV (`androidx.tv`).
