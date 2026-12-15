// index.ts — Punto de entrada del servidor: configura Express y conecta las rutas.
import express from 'express';
import cors from 'cors';
import dotenv from 'dotenv';

import authRoutes from './routes/auth';
import userRoutes from './routes/users';
import purchaseRoutes from './routes/purchases';
import productRoutes from './routes/products';
import supermarketRoutes from './routes/supermarkets';
import ticketRoutes from './routes/ticket';
import chatRoutes from './routes/chat';
import priceRoutes from './routes/prices';
import purchaseComparisonRoutes from './routes/purchaseComparison';
import catalogRoutes from './routes/catalog';
import { updatePricesIfOld } from './lib/priceUpdater';

dotenv.config();

const app = express();
const PORT = process.env.PORT ?? 3000;

app.use(cors());
// Por defecto Express acepta hasta 100 KB; las fotos de los tickets pesan más.
app.use(express.json({ limit: '20mb' }));

// Railway consulta esta ruta para saber si el servidor está funcionando.
app.get('/health', (_req, res) => {
  res.json({ status: 'ok', timestamp: new Date().toISOString() });
});

// Rutas
app.use('/auth', authRoutes);
app.use('/users', userRoutes);
app.use('/purchases', purchaseRoutes);
app.use('/purchases/:purchaseId/products', productRoutes);
app.use('/purchases/:purchaseId/scan-ticket', ticketRoutes);
app.use('/supermarkets', supermarketRoutes);
app.use('/chat', chatRoutes);
app.use('/prices', priceRoutes);
app.use('/purchases/:purchaseId/compare', purchaseComparisonRoutes);
app.use('/products', catalogRoutes);

app.listen(PORT, () => {
  console.log(`API de Klarity corriendo en puerto ${PORT}`);
  updatePricesIfOld();
});
