import { expect, test } from '@playwright/test';

test('registra uma leitura antes da conta e leva o progresso para o perfil após o cadastro', async ({
  page,
}) => {
  await page.route('https://**/*', (route) => route.abort());
  await page.goto('/experimentar');

  await expect(page.getByRole('heading', { name: /Leia primeiro\. Decida depois\./ })).toBeVisible();
  await page.getByRole('button', { name: 'Não encontrou? Adicionar livro manualmente' }).click();
  await page.getByLabel('Título', { exact: true }).fill('Uma leitura sem cadastro');
  await page.getByLabel('Autoria').fill('Autora de teste');
  await page.getByLabel(/Total de páginas/).fill('210');
  await page.getByRole('button', { name: 'Continuar com este livro' }).click();

  await page.clock.install();
  await page.getByRole('button', { name: 'Começar a ler' }).click();
  await page.clock.fastForward(65_000);
  await expect(page.getByRole('timer')).toHaveText('01:05');
  await page.getByLabel(/Páginas lidas/).fill('12');
  await page.getByRole('button', { name: 'Concluir leitura' }).click();

  const summary = page.getByRole('dialog', { name: 'Resumo diário de leitura' });
  await expect(summary).toBeVisible();
  await expect(summary).toContainText('Uma leitura sem cadastro');
  await summary.getByRole('button', { name: 'Fechar' }).click();

  await page.getByRole('link', { name: 'Criar conta e guardar meu progresso' }).click();
  await expect(page).toHaveURL(/flow=register/);
  await page.getByLabel('Como você quer ser chamado?').fill('Leitora Convidada');
  await page.getByLabel('E-mail').fill(`visitante.${Date.now()}@example.com`);
  await page.getByLabel('Senha', { exact: true }).fill('Leitura@123');
  await page.getByLabel('Confirme a senha').fill('Leitura@123');
  await page.getByRole('button', { name: 'Criar conta e entrar' }).click();

  await expect(page).toHaveURL('/');
  const activity = page
    .locator('.premium-activity-card')
    .filter({ hasText: 'Uma leitura sem cadastro' })
    .first();
  await expect(activity).toContainText('12 páginas');
  await expect(activity).toContainText('2 min de leitura');
});
