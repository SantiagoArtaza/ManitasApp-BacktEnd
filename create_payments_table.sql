-- Script para crear la tabla de pagos
-- Ejecuta este script en tu base de datos PostgreSQL (manitas_app)

-- Eliminar tabla si existe (¡CUIDADO! esto borrará datos existentes)
-- DROP TABLE IF EXISTS payments;

-- Crear tabla payments
CREATE TABLE IF NOT EXISTS payments (
    id BIGSERIAL PRIMARY KEY,
    
    -- IDs de Mercado Pago
    mercadopago_payment_id BIGINT UNIQUE,
    preference_id VARCHAR(255),
    external_reference VARCHAR(255),
    merchant_order_id BIGINT,
    
    -- Estado del pago
    status VARCHAR(50) NOT NULL,
    status_detail VARCHAR(255),
    
    -- Método de pago
    payment_type VARCHAR(50),
    payment_method_id VARCHAR(50),
    
    -- Montos
    transaction_amount DECIMAL(10, 2),
    currency_id VARCHAR(10),
    
    -- Información del pagador
    payer_email VARCHAR(255),
    payer_first_name VARCHAR(255),
    payer_last_name VARCHAR(255),
    
    -- Fechas
    date_created TIMESTAMP,
    date_approved TIMESTAMP,
    date_last_updated TIMESTAMP,
    webhook_received_at TIMESTAMP,
    
    -- Control interno
    processed BOOLEAN DEFAULT FALSE,
    processing_notes VARCHAR(1000)
);

-- Crear índices para búsquedas rápidas
CREATE INDEX IF NOT EXISTS idx_payments_external_reference ON payments(external_reference);
CREATE INDEX IF NOT EXISTS idx_payments_preference_id ON payments(preference_id);
CREATE INDEX IF NOT EXISTS idx_payments_status ON payments(status);
CREATE INDEX IF NOT EXISTS idx_payments_mercadopago_payment_id ON payments(mercadopago_payment_id);

-- Verificar que se creó correctamente
SELECT 'Tabla payments creada correctamente' as mensaje;
SELECT COUNT(*) as total_pagos FROM payments;
