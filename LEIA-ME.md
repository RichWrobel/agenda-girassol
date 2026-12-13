# Agenda Girassol: app para Android

Este é o projeto do aplicativo. Para virar o arquivo **.apk** que se instala no celular, ele precisa ser "compilado". Abaixo está o jeito grátis, que não exige instalar nada no computador.

## Gerar o .apk pelo GitHub (grátis, uns 10 minutos)

1. Crie uma conta gratuita em github.com e entre nela.
2. Clique em **+** (no alto, à direita) e depois em **New repository**. Dê o nome `agenda-girassol`, marque **Private** e clique em **Create repository**.
3. Na página do repositório, clique em **uploading an existing file**.
4. Descompacte este zip no computador. Depois arraste **todo o conteúdo da pasta** para a página: as pastas `app`, `gradle`, `.github` e os arquivos soltos. Clique em **Commit changes**.
   - A pasta `.github` começa com ponto e pode ficar escondida. No Mac, aperte Cmd+Shift+. no Finder para ela aparecer. No Windows, ela aparece normalmente.
5. Abra a aba **Actions**. O processo "Gerar APK" começa sozinho e leva de 3 a 6 minutos. Quando a bolinha ficar verde, clique nele.
6. Lá embaixo, em **Artifacts**, baixe **AgendaGirassol-apk**. Dentro do zip baixado está o `app-release.apk`.

## Instalar no celular

1. Passe o `app-release.apk` para o celular, por exemplo mandando para você mesmo pelo WhatsApp ou pelo Google Drive.
2. Toque no arquivo. O Android vai pedir para **permitir instalar apps desta fonte**. Permita e toque em **Instalar**.
3. Pode aparecer o aviso "app desconhecido" ou do Play Protect. Ele aparece porque o app não veio da Play Store. Toque em **Instalar mesmo assim**.

## Primeiro uso

- Abra **Ajustes** (a engrenagem) e toque em **Conectar à agenda do celular**. Depois aceite a permissão de agenda. A partir daí, cada horário marcado vai para o calendário do celular (o mesmo do Google Agenda), com aviso antes.
- Para trazer um cliente: copie a mensagem dele no WhatsApp e cole em **Agendar**. Também dá para tocar em **Escolher dos contatos**, ou compartilhar um contato e escolher **Agenda Girassol**.
- Faça um **backup** de vez em quando em Ajustes. Os dados ficam guardados só neste celular.

## Para quem usa Android Studio

Abra a pasta do projeto e use **Build > Build App Bundle(s) / APK(s) > Build APK(s)**.
