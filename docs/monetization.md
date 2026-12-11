# Readva Plus

## Promessa

O Readva continua gratuito para ler, registrar progresso, acompanhar metas e participar da comunidade. O Plus vende personalização e mais espaço para ler em grupo; não bloqueia o hábito central.

## Plano gratuito

- livros, sessões e cronômetro sem limite;
- metas, desafios, ofensiva e estatísticas básicas;
- perfil, nome e @usuário;
- feed, publicações, curtidas e comentários;
- criar ou participar de até **3 clubes no total**;
- avatar padrão.

## Readva Plus

- criar e participar de mais de 3 clubes;
- personalizar o avatar;
- retrospectiva completa do mês;
- recomendações da semana baseadas nas leituras compartilhadas por pessoas que o leitor segue.

O limite de clubes é validado no backend ao criar um clube e ao aceitar um convite. A API conta todas as participações do leitor. A quarta ação de criação/entrada de quem está no plano gratuito recebe `403`, com uma explicação; os clubes já existentes continuam acessíveis. O frontend mostra a mesma regra antes da ação.

A personalização do avatar aparece como recurso Plus no perfil. O backend permite salvar alterações apenas quando a assinatura concede acesso; edições de nome, bio e @ continuam gratuitas. A verificação compara o avatar enviado com o atual para que salvar o perfil sem alterá-lo continue funcionando.

A retrospectiva completa e as recomendações têm uma prévia visível. Ao pedir acesso, o perfil ou a página de recomendações abre uma modal contextual explicando o benefício e levando ao plano. Recomendações usam publicações reais dos últimos sete dias, agregadas por título e autor. A recomendação não inventa leitores nem depoimentos; sem publicações recentes de pessoas seguidas, a página mostra como encontrar leitores.

## Pagamento

A regra de produto definida é **um plano anual via Pix, sem boleto e sem renovação automática**. O preço regular é R$ 300,00 por ano e a oferta de lançamento é R$ 249,90 por ano. Como ainda não foi definida uma data real para o fim da oferta, a interface não exibe contagem regressiva. Não reinicie nem simule prazos; só mostre um contador quando houver uma data de encerramento verdadeira. A pessoa pede as condições pelo formulário e o Readva libera o Plus manualmente após confirmar o pagamento. A aplicação não deve habilitar acesso só porque a pessoa clicou em “Quero ser Plus” ou enviou um comprovante.

O perfil `/plus` explica os benefícios e só mostra o formulário depois que a pessoa escolhe “Quero ser Plus”. O pedido autenticado inclui nome, e-mail de contato, CPF e confirmação de que deseja receber as condições e o contrato para avaliar. O CPF é validado e enviado apenas no e-mail interno da solicitação para identificar o pedido e prevenir fraude; a interface não revela o endereço que recebe as solicitações. No Render, `PLUS_CONTACT_EMAIL` precisa guardar o endereço privado de recebimento, além do SMTP (`MAIL_HOST`, `MAIL_USERNAME`, `MAIL_PASSWORD` e `MAIL_FROM`). O e-mail tem assunto `PLANO PLUS READVA` e resume os benefícios e as condições: 12 meses por R$ 249,90 na oferta de lançamento (valor regular R$ 300,00), Pix manual, sem boleto ou renovação automática. O processo é manual: enviar condições/contrato, aguardar a confirmação explícita, enviar a chave Pix e ativar o Plus no banco somente após confirmar o pagamento. A solicitação não é um aceite contratual, pagamento nem ativação. `BILLING_ENABLED` permanece `false`; não há endpoint de autoativação para o usuário. Não habilite o checkout antigo do Mercado Pago: a integração antiga está desativada e não corresponde ao fluxo Pix manual escolhido.

O [modelo de e-mail com as condições anuais](plus-annual-terms-email-template.md) pede que a equipe aguarde a confirmação expressa antes de enviar a chave. Ele contém campos do fornecedor que precisam ser completados antes de usar o texto como contrato.

## Fonte de autorização

- o estado e a validade da assinatura vivem no backend, nunca em um `isPremium` do navegador;
- `SubscriptionAccessService` decide se a conta tem Plus ativo;
- ações pagas verificam o estado no backend antes de persistir;
- expiração remove o acesso pago, sem apagar livros, progresso, clubes ou publicações;
- a ativação manual deverá guardar quem aprovou e até quando o Plus vale.

## Próxima implementação de pagamento

1. configurar um canal de suporte e uma chave Pix sem colocá-los no repositório;
2. criar um registro de solicitação de pagamento anual e uma tela de confirmação para a pessoa;
3. criar uma área administrativa protegida para aprovar o pagamento e conceder um ano de Plus;
4. testar conta gratuita, 3 clubes, bloqueio da 4ª ação, aprovação e expiração antes de ativar em produção.
