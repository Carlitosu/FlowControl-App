USE FlowControl;
ALTER TABLE Pedido ADD COLUMN IF NOT EXISTS FechaEntrega DATETIME NULL;
ALTER TABLE Pedido ADD INDEX IF NOT EXISTS idx_pedido_ventas (Estado, FechaEntrega);
-- Los pedidos hist?ricos no guardaban la fecha de entrega.
UPDATE Pedido SET FechaEntrega = Fecha WHERE Estado = 'Entregado' AND FechaEntrega IS NULL;
