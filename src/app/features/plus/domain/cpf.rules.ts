/** Validates the Brazilian CPF check digits. It does not verify ownership or registration. */
export function hasValidCpf(value: string): boolean {
  if (!/^(?:\d{11}|\d{3}\.\d{3}\.\d{3}-\d{2})$/.test(value)) return false;
  const cpf = value.replace(/\D/g, '');
  if (!/^\d{11}$/.test(cpf) || /^([0-9])\1{10}$/.test(cpf)) return false;

  const digit = (length: number): number => {
    const sum = Array.from(cpf.slice(0, length)).reduce(
      (total, character, index) => total + Number(character) * (length + 1 - index),
      0,
    );
    const remainder = sum % 11;
    return remainder < 2 ? 0 : 11 - remainder;
  };

  return Number(cpf[9]) === digit(9) && Number(cpf[10]) === digit(10);
}
