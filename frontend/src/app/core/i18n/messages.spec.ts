import { MESSAGES } from './messages';

/** Lista "grupo.clave" de un diccionario, para comparar idiomas. */
function keys(value: object, prefix = ''): string[] {
  return Object.entries(value).flatMap(([key, child]) =>
    typeof child === 'string' ? [`${prefix}${key}`] : keys(child as object, `${prefix}${key}.`),
  );
}

describe('MESSAGES', () => {
  const base = keys(MESSAGES.es).sort();

  for (const [lang, messages] of Object.entries(MESSAGES)) {
    it(`${lang} has every key and no empty text`, () => {
      expect(keys(messages).sort()).toEqual(base);
      const empty = keys(messages).filter((key) => {
        const value = key.split('.').reduce<unknown>((node, part) => (node as Record<string, unknown>)[part], messages);
        return !(value as string).trim();
      });
      expect(empty).toEqual([]);
    });
  }
});
