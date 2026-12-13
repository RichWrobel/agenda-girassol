<p align="center">
  <img src="docs/icone.png" width="120" alt="Ícone da Agenda Girassol: um girassol sobre fundo verde">
</p>

<h1 align="center">Agenda Girassol</h1>

<p align="center">
  Agenda de clientes para Android, feita para quem marca atendimentos pelo WhatsApp.<br>
  <b>Projeto pessoal</b> · Android 8 ou mais novo · funciona sem internet
</p>

<p align="center">
  <a href="https://github.com/RichWrobel/agenda-girassol/releases/download/app/AgendaGirassol.apk"><b>Baixar o app (.apk)</b></a>
</p>

---

## Sobre o projeto

A Agenda Girassol nasceu de um problema do dia a dia. Quem trabalha com atendimento, como salão, manicure, estética ou consultório, recebe os pedidos de horário pelo WhatsApp. Depois precisa copiar nome, telefone, dia e hora para uma agenda à parte, confirmar com o cliente e, no fim do mês, somar quanto trabalhou e quanto ganhou.

Este app junta tudo num lugar só. Você cola a conversa do WhatsApp e o app preenche o agendamento sozinho. Depois ele manda a confirmação pelo WhatsApp, coloca o horário no calendário do celular, com alerta, e monta os relatórios de horas e valores.

É um projeto pessoal, feito para uso próprio e para estudo.

## Telas

<p align="center">
  <img src="docs/telas.jpg" alt="Quatro telas do app: agenda do dia, novo agendamento preenchido a partir do WhatsApp, relatório do mês e ajustes da agenda do celular">
</p>

<sub>Da esquerda para a direita: agenda do dia, agendamento preenchido a partir de uma conversa do WhatsApp, relatório do mês e ajustes. Os dados das telas são de exemplo.</sub>

## O que o app faz

**Agendar a partir do WhatsApp**
- Você cola as mensagens copiadas do WhatsApp e o app separa o **nome**, o **telefone** e o **dia e hora** pedidos ("amanhã às 15h", "sexta 14:30", "dia 20 às 9 da manhã").
- Também dá para escolher um contato do celular, ou compartilhar um contato direto para o app pelo menu **Compartilhar** do Android.
- Avisa quando um horário choca com outro cliente ou com um compromisso do calendário.

**Falar com o cliente**
- Abre o WhatsApp na conversa do cliente com a **mensagem de confirmação** ou de **lembrete** já escrita. O texto das duas mensagens pode ser personalizado.

**Calendário do celular e alertas**
- Cada horário vira um compromisso no calendário do Android, com aviso antes: 15 min, 30 min, 1 h, 2 h ou 1 dia.
- O compromisso é editado e apagado junto com o horário no app.
- Os compromissos que já estão no calendário aparecem no dia, para evitar marcar dois clientes no mesmo horário.

**Relatórios**
- Por **dia, semana, mês e ano**: faturamento, horas trabalhadas, número de atendimentos, valor médio e faltas.
- Gráfico dia a dia ou mês a mês, resultado por serviço e clientes que mais vieram.
- Exporta uma **planilha (.csv)** que abre no Excel ou no Google Planilhas, ou copia um resumo em texto.

**Organização**
- Abas de dia, próximos horários e clientes, com histórico e o botão "agendar de novo".
- Situação de cada horário: marcado, confirmado, atendido ou faltou.
- Backup e restauração em arquivo, que servem também para trocar de celular.

## Baixar e instalar

1. No celular Android, abra o link **[AgendaGirassol.apk](https://github.com/RichWrobel/agenda-girassol/releases/download/app/AgendaGirassol.apk)**, ou aponte a câmera para o QR code abaixo.
2. Toque no arquivo baixado e permita **instalar apps desta fonte**.
3. Toque em **Instalar**. O Play Protect pode avisar que o app é desconhecido, porque ele não vem da Play Store. Toque em **Instalar mesmo assim**.
4. Abra o app, vá em **Ajustes** e toque em **Conectar à agenda do celular**.

<p align="center"><img src="docs/qrcode.png" width="240" alt="QR code para baixar o app"></p>

## Como funciona por dentro

| Parte | Como foi feita |
|---|---|
| App Android | Java nativo, uma única `Activity` com `WebView` (minSdk 26, targetSdk 34) |
| Interface | HTML, CSS e JavaScript puros, sem framework, servidos de dentro do app pelo `WebViewAssetLoader` |
| Ponte nativa | `JavascriptInterface` para calendário, contatos, compartilhamento, área de transferência e salvar arquivos |
| Calendário | `CalendarContract`: cria e atualiza eventos com lembrete e lê os compromissos do dia |
| Contatos | Seletor de contatos do sistema (`ACTION_PICK`), sem pedir permissão de leitura de contatos |
| Receber do WhatsApp | `intent-filter` de `ACTION_SEND` para texto e vCard |
| Dados | Ficam só no aparelho (`localStorage`). Não há servidor nem conta |
| Build | GitHub Actions gera o APK a cada envio e publica no link fixo da release `app` |

A mesma interface também roda no navegador como versão web. Nela não há a ponte nativa: o calendário vira um botão "Google Agenda" e os dados ficam no navegador.

### Estrutura do repositório

```
app/
  src/main/
    AndroidManifest.xml                          permissões e filtros de compartilhamento
    java/br/com/agendagirassol/MainActivity.java WebView e ponte com o Android
    assets/index.html                            toda a interface do app
    res/                                         ícone de girassol, tema e textos
.github/workflows/gerar-apk.yml                  build automático e publicação do APK
docs/                                            imagens deste README
```

## Gerar o APK

**Pelo GitHub (automático):** cada envio para a branch `main` dispara o workflow **Gerar APK**. Em 3 a 6 minutos o arquivo novo aparece no mesmo [link de download](https://github.com/RichWrobel/agenda-girassol/releases/download/app/AgendaGirassol.apk) e também na aba **Actions**.

**No computador:** abra a pasta no Android Studio e use **Build > Build APK(s)**, ou rode:

```bash
./gradlew assembleRelease
```

O APK sai em `app/build/outputs/apk/release/`.

## Permissões e privacidade

- **Calendário (ler e escrever):** só é pedida quando você liga a agenda do celular nos Ajustes.
- **Nenhuma outra permissão.** O app não usa internet, não tem anúncios e não envia dados para nenhum lugar.
- Clientes, telefones e valores ficam guardados só no celular. Se você escolher um calendário da conta Google, os compromissos também aparecem no Google Agenda.

## Limitações conhecidas

- **O WhatsApp não permite que outros apps leiam as conversas.** Por isso o caminho é copiar e colar, ou compartilhar um contato.
- **Atualizar exige reinstalar.** Por enquanto, cada build sai com uma assinatura diferente, então o Android não instala a versão nova por cima. Antes de atualizar, faça **Ajustes > Salvar backup**. Depois desinstale, instale a versão nova e use **Restaurar backup**. Para resolver isso, a ideia é guardar uma assinatura fixa nos *secrets* do repositório.
- Não está na Play Store.
- Feito para Android. No iPhone, só a versão web.

## Próximos passos

- [ ] Assinatura fixa guardada nos *secrets* do GitHub, para atualizar sem reinstalar
- [ ] Notificação própria do app para lembrar de enviar a confirmação ao cliente
- [ ] Valores padrão por serviço, cadastrados em Ajustes
- [ ] Backup automático periódico

## Autor

Feito por **[RichWrobel](https://github.com/RichWrobel)** como projeto pessoal.
Desenvolvido com o apoio do Claude, assistente de IA da Anthropic.

Ainda sem licença de uso definida.
