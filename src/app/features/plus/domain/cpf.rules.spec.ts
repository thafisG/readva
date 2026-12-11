import { describe, expect, it } from 'vitest';
import { hasValidCpf } from './cpf.rules';

describe('hasValidCpf', () => {
  it('accepts valid CPF digits with or without punctuation', () => {
    expect(hasValidCpf('52998224725')).toBe(true);
    expect(hasValidCpf('529.982.247-25')).toBe(true);
  });

  it.each(['11111111111', '52998224724', '12345678900', '123'])('rejects invalid CPF %s', (cpf) => {
    expect(hasValidCpf(cpf)).toBe(false);
  });
});
