import { Component, signal } from '@angular/core';

const GUIDES = [
  { path: '/', name: 'Início', steps: ['Veja sua meta de leitura e ofensiva.', 'Use Registrar leitura para salvar páginas e tempo.', 'Acompanhe seu progresso e as sugestões do Moka.'] },
  { path: '/biblioteca', name: 'Biblioteca', steps: ['Adicione livros pelo botão de adicionar.', 'Abra um livro para atualizar páginas ou status.', 'Seu histórico fica ligado ao livro.'] },
  { path: '/desafios', name: 'Desafios e metas', steps: ['Confira as missões disponíveis.', 'Registre leituras para avançar.', 'Veja XP, conquistas e metas do mês.'] },
  { path: '/clubes', name: 'Clubes', steps: ['Crie um clube ou entre com um convite.', 'Atualize seu progresso individual.', 'Converse sem spoilers até a página que você leu.'] },
  { path: '/comunidade', name: 'Comunidade', steps: ['Veja leituras que outras pessoas escolheram publicar.', 'Encontre leitores pelo nome de usuário.', 'Compartilhe somente os registros que quiser.'] },
  { path: '/perfil', name: 'Perfil', steps: ['Personalize seu nome, avatar e usuário.', 'Confira estatísticas e histórico.', 'Ajuste suas metas de leitura.'] },
];

interface ChatMessage { role: 'moka' | 'reader'; text: string; }

@Component({
  selector: 'app-moka-help',
  standalone: true,
  imports: [],
  template: `
    <button class="help-trigger" type="button" (click)="isOpen.update(value => !value)" [attr.aria-expanded]="isOpen()" aria-controls="moka-help-panel">
      <img src="/assets/moka/moka-welcome.png" alt="" /><span>Moka IA</span>
    </button>
    @if (isOpen()) {
      <aside class="help-panel" id="moka-help-panel" aria-labelledby="help-title">
        <header><div><p>SEU COMPANHEIRO DE LEITURA</p><h2 id="help-title">Como posso ajudar?</h2></div><button type="button" (click)="isOpen.set(false)" aria-label="Fechar ajuda">×</button></header>
        <div class="chat-history" aria-live="polite" aria-label="Conversa com Moka">
          @for (message of messages(); track $index) { <p class="chat-message" [class.from-reader]="message.role === 'reader'" [attr.id]="$last ? 'latest-message' : null" [attr.tabindex]="$last ? -1 : null"><strong>{{ message.role === 'moka' ? 'Moka' : 'Você' }}</strong>{{ message.text }}</p> }
        </div>
        @if (suggestedQuestions().length) {
          <div class="suggested-questions" aria-label="Perguntas sugeridas"><p>{{ messages().length === 1 ? 'Toque para começar:' : 'Quer perguntar mais alguma coisa?' }}</p>@for (question of suggestedQuestions(); track question) { <button type="button" (click)="askPreset(question)">{{ question }}</button> }</div>
        }
        <form (submit)="$event.preventDefault(); ask()"><label class="visually-hidden" for="help-search">Escreva para o Moka</label><input id="help-search" type="text" placeholder="Escreva uma mensagem…" [value]="query()" (input)="query.set($any($event.target).value)" /><button class="ask-button" type="submit" [disabled]="!query().trim()" aria-label="Enviar mensagem">Enviar</button></form>
      </aside>
    }
  `,
  styles: [`
    :host{position:fixed;right:20px;bottom:18px;z-index:1200;font-family:inherit;color:#49392e}
    .help-trigger{display:flex;align-items:center;gap:8px;padding:7px 13px 7px 7px;border:1px solid #eadfd2;border-radius:99px;background:#fffdfb;box-shadow:0 5px 20px #49392e1a;color:#76583d;font:600 .78rem inherit;cursor:pointer}
    .help-trigger img{width:34px;height:34px;object-fit:contain}
    .help-panel{position:absolute;right:0;bottom:52px;width:min(350px,calc(100vw - 28px));padding:18px;border:1px solid #eadfd2;border-radius:20px;background:#fffdfb;box-shadow:0 15px 45px #49392e26}
    header{display:flex;justify-content:space-between;align-items:start}header p{margin:0 0 5px;color:#9b7859;font-size:.62rem;font-weight:800;letter-spacing:.12em}header h2{margin:0;font:600 1.25rem Georgia,serif}header button{border:0;background:none;color:#796f67;font-size:1.4rem;cursor:pointer}
    .search-label{display:block;margin:16px 0 6px;color:#796f67;font-size:.75rem}.help-panel input{box-sizing:border-box;width:100%;height:40px;padding:0 11px;border:1px solid #e5dcd2;border-radius:11px;font:inherit}
    .help-panel form{display:flex;gap:6px}.help-panel form input{flex:1}.ask-button{border:0;border-radius:10px;padding:0 12px;background:#79563f;color:white;font:inherit;font-size:.76rem;font-weight:700}.ask-button:disabled{opacity:.5}
    .chat-history{display:grid;gap:8px;max-height:230px;overflow:auto;margin-top:14px}.chat-message{display:grid;gap:3px;max-width:90%;margin:0;padding:10px 12px;border-radius:13px;background:#faf5ef;color:#5c4634;font-size:.76rem;line-height:1.5}.chat-message strong{font-size:.67rem;color:#9b7859}.chat-message.from-reader{justify-self:end;background:#f1e5d8}
    .suggested-questions{display:grid;gap:7px;margin:12px 0}.suggested-questions p{margin:0;color:#796f67;font-size:.8rem}.suggested-questions button{min-height:44px;padding:8px 12px;border:1px solid #eadfd2;border-radius:12px;background:#fffaf4;color:#694f3c;text-align:left;font:inherit;font-size:.82rem;cursor:pointer}.visually-hidden{position:absolute;width:1px;height:1px;padding:0;margin:-1px;overflow:hidden;clip:rect(0,0,0,0);white-space:nowrap;border:0}
    .current-guide{margin:15px 0;padding:13px;border-radius:13px;background:#faf5ef}.current-guide h3{margin:0;color:#5c4634;font-size:.85rem}.current-guide ol{display:grid;gap:7px;margin:9px 0 0;padding-left:20px;color:#796f67;font-size:.75rem;line-height:1.45}
    nav{display:grid;grid-template-columns:1fr 1fr;gap:6px}nav a{display:flex;justify-content:space-between;padding:9px 10px;border:1px solid #f0e9e1;border-radius:10px;color:#694f3c;font-size:.76rem;text-decoration:none}nav a:hover{background:#faf5ef}
    .accessibility-help{margin-top:12px;padding-top:12px;border-top:1px solid #f0e9e1}.accessibility-help summary{color:#694f3c;font-size:.78rem;font-weight:700;cursor:pointer}.accessibility-help ul{display:grid;gap:8px;margin:10px 0;padding-left:18px;color:#796f67;font-size:.72rem;line-height:1.45}.accessibility-help> a{color:#76583d;font-size:.75rem;font-weight:700;text-decoration:none}
    @media(max-width:480px){:host{right:12px;bottom:100px}.help-trigger span{display:none}.help-trigger{padding:5px}.help-trigger img{width:38px;height:38px}}
  `],
})
export class MokaHelpComponent {
  readonly isOpen = signal(false);
  readonly query = signal('');
  readonly messages = signal<ChatMessage[]>([{ role: 'moka', text: 'Oi! Sou o Moka ☕ Posso te ajudar a encontrar qualquer coisa no Readva. O que você quer fazer?' }]);
  readonly suggestedQuestions = signal(['Como começo?', 'Como registro uma leitura?', 'Como uso a acessibilidade?']);
  ask(): void {
    const text = this.query().trim();
    if (!text) return;
    this.messages.update(messages => [...messages, { role: 'reader', text }, { role: 'moka', text: this.replyTo(text) }]);
    this.suggestedQuestions.set(this.followUpQuestions(text));
    this.query.set('');
    requestAnimationFrame(() => {
      const latestMessage = document.getElementById('latest-message');
      latestMessage?.scrollIntoView({ block: 'end', behavior: 'smooth' });
      latestMessage?.focus({ preventScroll: true });
    });
  }

  askPreset(question: string): void {
    this.query.set(question);
    this.ask();
  }

  private replyTo(input: string): string {
    const question = input.toLocaleLowerCase('pt-BR');
    if (/acess|teclado|leitor de tela|movimento|zoom/.test(question)) return 'O Readva aceita navegação por teclado, mostra foco visível e respeita a preferência de movimento reduzido do seu aparelho. Use Tab para navegar, Enter para ativar e Esc para fechar diálogos. Para aumentar o texto, use o zoom do navegador.';
    const match = GUIDES.flatMap(guide => guide.steps.map(step => ({ guide, step })))
      .find(item => `${item.guide.name} ${item.step}`.toLocaleLowerCase('pt-BR').split(/\W+/)
        .some(word => word.length > 3 && question.includes(word)));
    if (match) return `Claro! Na área ${match.guide.name}, ${match.step} Quer que eu te mostre outra coisa?`;
    if (/musica|música|spotify/.test(question)) return 'A integração com Spotify ainda não está conectada ao fluxo de leitura. Posso te ajudar com a biblioteca, metas, clubes, perfil ou comunidade.';
    if (/obrigad/.test(question)) return 'Imagina! Estou por aqui sempre que você precisar. ☕';
    return 'Ainda não sei responder isso com segurança, mas posso ajudar a encontrar uma área do Readva. Você procura algo na biblioteca, nas metas, nos clubes, na comunidade ou no perfil?';
  }

  private followUpQuestions(input: string): string[] {
    const question = input.toLocaleLowerCase('pt-BR');
    if (/acess|teclado|leitor de tela|movimento|zoom/.test(question)) return ['Como aumento o texto?', 'Como navego só pelo teclado?'];
    if (/livro|biblioteca|leitura|página|pagina|tempo/.test(question)) return ['Como adiciono um livro?', 'Onde vejo meu histórico?'];
    if (/meta|desafio|missão|missao|xp/.test(question)) return ['Onde acompanho meu progresso?', 'Como vejo minhas conquistas?'];
    if (/clube|convite|grupo/.test(question)) return ['Como entro em um clube?', 'Como conversar sem spoilers?'];
    if (/comunidade|leitor|seguir|compartilhar|usuário|usuario/.test(question)) return ['Como encontro alguém pelo @?', 'Como removo uma publicação?'];
    if (/perfil|avatar|nome|@/.test(question)) return ['Como mudo meu @?', 'Onde edito meu avatar?'];
    return ['Como começo?', 'O que posso fazer na biblioteca?', 'Como uso a acessibilidade?'];
  }
}
