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

### Base de assinatura implementada

A migração V13 cria `reader_subscription`, e `GET /api/readers/{readerId}/subscription` retorna o plano da própria conta após validação de propriedade. O checkout do Mercado Pago e o webhook ficam desativados por padrão (`BILLING_ENABLED=false`). Para habilitar sandbox, configure no Render `BILLING_ENABLED=true`, `MP_ACCESS_TOKEN`, `MP_WEBHOOK_SECRET`, `BILLING_PLUS_AMOUNT` e `BILLING_BACK_URL`; não coloque credenciais no repositório. A migração V14 registra idempotência dos eventos. O webhook valida HMAC e busca o estado atual no provedor antes de atualizar a assinatura. O cliente não pode ativar o plano. Antes de produção, validar no sandbox se uma assinatura autorizada já representa pagamento aprovado, além de cancelamento, renovação, reembolso e chargeback.

## Ordem de entrega

1. Construir a curadoria avançada e medir se as pessoas usam as recomendações básicas.
2. Adicionar uma cota gratuita no backend e uma explicação discreta de quantas curadorias restam.
3. Testar interesse por uma tela informativa de Plus, sem cobrança, antes de escolher preço ou processador.
4. Só então integrar pagamentos, validar webhooks e ativar o acesso Plus.

## Referência de produto

O padrão útil do Duolingo é preservar o curso gratuito e cobrar por conveniência e opções adicionais de prática, em vez de vender acesso ao aprendizado central ([descrição oficial dos planos](https://blog.duolingo.com/duolingo-101-how-to-learn-a-language-on-duolingo/)). O Readva pode aplicar a mesma lógica à curadoria e aos insights, mantendo leitura e comunidade abertas. Essa adaptação é uma hipótese de produto e precisa ser validada com leitores do Readva.
