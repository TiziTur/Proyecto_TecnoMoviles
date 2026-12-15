// gemini.ts — Única puerta de entrada a la IA de Google (Gemini).
// La usan el lector de tickets y el chat.

// Modelos gratuitos. Si el primero falla o se queda sin cupo diario, se prueba el siguiente.
// Para leer fotos: primero el que mejor lee texto en imágenes.
export const MODELS_FOR_IMAGES = ['gemini-4-hydrogen', 'gemini-3.8-flash', 'gemini-3.5-flash-lite'];
// Para conversar: primero el que tiene más cupo gratis por día.
export const MODELS_FOR_TEXT = ['gemini-3.5-flash-lite', 'gemini-3.8-flash'];

const BASE_URL = process.env.GEMINI_URL ?? 'https://generativelanguage.googleapis.com/v1beta/models';
// Tiempo máximo por modelo. Los tres juntos tienen que entrar en los 2 minutos que espera la app.
const TIMEOUT_MS = 35_000;

// Un mensaje para Gemini: puede tener texto e imágenes.
export interface GeminiMessage {
  role: 'user' | 'model';
  parts: Array<{ text: string } | { inlineData: { mimeType: string; data: string } }>;
}

// Le manda los mensajes a Gemini y devuelve el texto de la respuesta.
// Si se pasa un "schema", Gemini responde siempre un JSON con esa forma.
export async function askGemini(
  models: string[],
  messages: GeminiMessage[],
  schema?: object
): Promise<string> {
  let lastError = 'La IA no respondió';

  for (const model of models) {
    try {
      return await callModel(model, messages, schema);
    } catch (err: any) {
      lastError = err.message;
      console.error(`[gemini] falló ${model}: ${lastError}`);
    }
  }
  throw new Error(lastError);
}

// Hace el pedido HTTP a un modelo puntual.
async function callModel(model: string, messages: GeminiMessage[], schema?: object): Promise<string> {
  const body: any = { contents: messages, generationConfig: {} };
  if (schema) {
    body.generationConfig.responseMimeType = 'application/json';
    body.generationConfig.responseJsonSchema = schema;
    body.generationConfig.thinkingConfig = { thinkingLevel: 'low' }; // solo copia datos: así responde más rápido
  }

  const response = await fetch(`${BASE_URL}/${model}:generateContent`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      'x-goog-api-key': process.env.GEMINI_API_KEY ?? ''
    },
    body: JSON.stringify(body),
    signal: AbortSignal.timeout(TIMEOUT_MS)
  });

  if (!response.ok) {
    throw new Error(`Error ${response.status}: ${await response.text()}`);
  }

  const data = await response.json() as any;
  const parts: any[] = data.candidates?.[0]?.content?.parts ?? [];
  const text = parts.map(part => part.text ?? '').join('');
  if (!text) throw new Error('La IA devolvió una respuesta vacía');
  return text;
}
