export function somenteDigitos(valor, limite) {
  return String(valor ?? '')
    .replace(/\D/g, '')
    .slice(0, limite)
}
