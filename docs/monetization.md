# Readva Plus: proposta freemium

## Promessa

**A leitura continua livre. O Plus ajuda a descobrir o próximo livro e a entender melhor o próprio ritmo.**

A assinatura deve parecer uma extensão natural do Readva. Não vamos limitar o registro de sessões, o cronômetro, as metas, os clubes nem a participação na comunidade: essas ações mantêm o hábito e fazem a rede crescer.

## O que fica grátis

- biblioteca, sessões e cronômetro de leitura sem limite;
- metas, ofensiva, missões básicas e estatísticas do mês;
- perfil e criação de @usuário;
- seguir leitores, publicar leituras, curtir e comentar;
- participar e criar clubes de leitura;
- recomendações básicas de livros;
- card Readva padrão para compartilhar uma leitura.

## O que pode ser exclusivo do Plus

- **Moka Curadoria:** mais sugestões com filtros por humor, tempo disponível, tamanho e objetivo de leitura, além de explicar por que cada título combina com a pessoa;
- **Próxima leitura:** uma fila personalizada que monta uma sequência de livros a partir de metas e do histórico, com alternativas quando a pessoa troca de ideia;
- **Mapa de leitura:** tendências por período, gêneros que a pessoa explora, ritmo e comparações com o próprio histórico;
- **Cards especiais:** temas visuais extras para compartilhar progresso e conquistas.

São benefícios que ampliam personalização e expressão. Nenhum deles deve esconder o progresso da pessoa ou impedir que ela leia com amigos.

## Limite e apresentação

Na primeira versão paga, manter a recomendação básica sempre acessível e oferecer **cinco curadorias personalizadas por semana** no plano gratuito. O contador deve ser renovado pelo servidor, no início da semana da conta, e nunca pelo relógio do dispositivo. O Plus remove esse limite e inclui os filtros avançados.

O convite para o Plus aparece quando a pessoa pede outra curadoria após usar a cota. A interface mostra quantas ainda restam e permite continuar usando o Readva sem abrir uma modal obrigatória. Não colocar avisos durante o cronômetro, ao registrar leitura, ao completar metas ou no meio de um clube.

Enquanto pagamentos e direitos de assinatura não estiverem implementados, não mostrar preço, não bloquear recursos e não afirmar que a pessoa assinou. A tela de upgrade só deve ser ativada quando a API puder consultar e validar a assinatura.

## Preparação técnica para cobrança

- guardar o plano e a validade da assinatura no backend, nunca confiar em um `isPremium` no navegador;
- verificar permissões no servidor antes de consumir cotas ou devolver recursos Plus;
- registrar a cota semanal de curadoria por conta e tornar as chamadas idempotentes;
- ativar ou renovar benefícios por webhook validado do processador de pagamento;
- tratar cancelamento, reembolso e falha de cobrança sem apagar livros, leituras ou publicações.

### Integração de pagamento

A migração V13 cria `reader_subscription`; `GET /api/readers/{readerId}/subscription` retorna o acesso da conta, preço mensal configurado e disponibilidade do checkout. O botão **Assinar Plus** oferece cobrança mensal, a cada 3 meses, a cada 6 meses ou anual. O total de cada período é calculado pelo preço mensal configurado (`BILLING_PLUS_AMOUNT`) multiplicado pela quantidade de meses; não há desconto automático entre os ciclos. O checkout hospedado do Mercado Pago permite escolher entre os meios habilitados para a conta, incluindo Pix quando disponível. A assinatura renova no ciclo escolhido; o meio de pagamento e as regras de renovação são apresentados pelo próprio Mercado Pago.

O checkout e webhook ficam desligados por padrão (`BILLING_ENABLED=false`). Ative primeiro em sandbox. No Render, configure `BILLING_ENABLED=true`, `MP_ACCESS_TOKEN` (credencial de teste), `MP_WEBHOOK_SECRET`, `BILLING_PLUS_AMOUNT`, `BILLING_BACK_URL` (por exemplo, `https://readva.vercel.app/perfil?checkout=return`) e `BILLING_WEBHOOK_URL` (URL HTTPS pública terminada em `/api/webhooks/mercadopago`). A URL de notificação é enviada ao criar cada assinatura. Nunca coloque credenciais no repositório ou no frontend.

A migração V14 registra idempotência dos eventos. O webhook valida HMAC, consulta a fatura e a assinatura diretamente no Mercado Pago e verifica se a referência corresponde à conta que iniciou o checkout. **A autorização da assinatura, sozinha, não ativa o Plus**: o acesso só é concedido depois que o Mercado Pago confirma uma fatura com pagamento `approved`. Um Pix pendente não libera recursos. Cancelamentos e pausas recebidos por webhook atualizam o acesso; após cancelamento, o período já pago continua válido.

Antes de ativar cobrança real, teste no sandbox: pagamento Pix aprovado, Pix pendente/expirado, assinatura criada sem pagamento, renovação, cancelamento e pausa. Reembolsos e chargebacks ainda precisam de tratamento dedicado antes de cobrar usuários reais. O app ainda não oferece cancelamento dentro do perfil.

## Ordem de entrega

1. Construir a curadoria avançada e medir se as pessoas usam as recomendações básicas.
2. Adicionar uma cota gratuita no backend e uma explicação discreta de quantas curadorias restam.
3. Testar credenciais de sandbox, pagamento Pix e webhooks antes de habilitar cobranças de produção.
4. Definir o preço final após testar interesse e custos do processador.

## Referência de produto

O padrão útil do Duolingo é preservar o curso gratuito e cobrar por conveniência e opções adicionais de prática, em vez de vender acesso ao aprendizado central ([descrição oficial dos planos](https://blog.duolingo.com/duolingo-101-how-to-learn-a-language-on-duolingo/)). O Readva pode aplicar a mesma lógica à curadoria e aos insights, mantendo leitura e comunidade abertas. Essa adaptação é uma hipótese de produto e precisa ser validada com leitores do Readva.
