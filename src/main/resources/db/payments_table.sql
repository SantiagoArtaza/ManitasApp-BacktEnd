-- Tabla para almacenar información de pagos de Mercado Pago
-- Ejecutar este script en tu base de datos antes de usar el webhook

CREATE TABLE IF NOT EXISTS payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    
    -- IDs de Mercado Pago
    mercadopago_payment_id BIGINT UNIQUE COMMENT 'ID del pago en Mercado Pago',
    preference_id VARCHAR(255) COMMENT 'ID de la preferencia de pago',
    external_reference VARCHAR(255) COMMENT 'Referencia externa (ej: PS-123)',
    merchant_order_id BIGINT COMMENT 'ID de la orden en Mercado Pago',
    
    -- Estado del pago
    status VARCHAR(50) NOT NULL COMMENT 'Estado: approved, rejected, pending, in_process, cancelled',
    status_detail VARCHAR(255) COMMENT 'Detalle del estado',
    
    -- Método de pago
    payment_type VARCHAR(50) COMMENT 'Tipo: credit_card, debit_card, account_money, etc.',
    payment_method_id VARCHAR(50) COMMENT 'Método: visa, master, rapipago, etc.',
    
    -- Montos
    transaction_amount DECIMAL(10, 2) COMMENT 'Monto de la transacción',
    currency_id VARCHAR(10) COMMENT 'Moneda: ARS, USD, etc.',
    
    -- Información del pagador
    payer_email VARCHAR(255) COMMENT 'Email del pagador',
    payer_first_name VARCHAR(255) COMMENT 'Nombre del pagador',
    payer_last_name VARCHAR(255) COMMENT 'Apellido del pagador',
    
    -- Fechas
    date_created DATETIME COMMENT 'Fecha de creación del pago',
    date_approved DATETIME COMMENT 'Fecha de aprobación del pago',
    date_last_updated DATETIME COMMENT 'Última actualización',
    webhook_received_at DATETIME COMMENT 'Cuándo se recibió el webhook',
    
    -- Control interno
    processed BOOLEAN DEFAULT FALSE COMMENT 'Si ya se procesó la lógica de negocio',
    processing_notes VARCHAR(1000) COMMENT 'Notas del procesamiento',
    
    -- Índices para búsquedas rápidas
    INDEX idx_external_reference (external_reference),
    INDEX idx_preference_id (preference_id),
    INDEX idx_status (status),
    INDEX idx_mercadopago_payment_id (mercadopago_payment_id),
    INDEX idx_date_created (date_created),
    INDEX idx_processed (processed)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci 
COMMENT='Tabla de pagos procesados desde Mercado Pago via webhook';

-- Consultas útiles para administración

-- Ver todos los pagos
-- SELECT * FROM payments ORDER BY date_created DESC LIMIT 10;

-- Ver pagos aprobados
-- SELECT * FROM payments WHERE status = 'approved' ORDER BY date_created DESC;

-- Ver pagos pendientes de procesar
-- SELECT * FROM payments WHERE processed = FALSE AND status = 'approved';

-- Contar pagos por estado
-- SELECT status, COUNT(*) as total FROM payments GROUP BY status;

-- Ver pagos de hoy
-- SELECT * FROM payments WHERE DATE(date_created) = CURDATE();
