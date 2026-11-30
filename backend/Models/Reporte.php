<?php
namespace Models;

use Config\JConexion;

final class Reporte {
    public function ventas(string $inicio, string $fin): array {
        $db = new JConexion();
        $conn = $db->getConn();
        $periodo = "p.Estado = 'Entregado' AND p.FechaEntrega >= :inicio AND p.FechaEntrega < :fin";
        $parametros = ["inicio" => $inicio, "fin" => $fin];
        $conn->exec("SET TRANSACTION ISOLATION LEVEL REPEATABLE READ");
        $conn->beginTransaction();
        try {
            $resumen = $db->fetch(
                "SELECT COUNT(*) AS pedidos, COALESCE(SUM(p.Total), 0) AS total
                 FROM Pedido p WHERE $periodo", $parametros
            );
            $productos = $db->fetchAll(
                "SELECT pr.Name AS nombre, SUM(d.Cantidad) AS unidades, SUM(d.Subtotal) AS monto
                 FROM Pedido p
                 INNER JOIN DetallePedido d ON d.Pedido_Id = p.Id
                 INNER JOIN Product pr ON pr.Id = d.Product_Id
                 WHERE $periodo
                 GROUP BY pr.Id, pr.Name
                 ORDER BY unidades DESC, monto DESC, pr.Name, pr.Id
                 LIMIT 10", $parametros
            );
            $conn->commit();
            return ["pedidos" => $resumen->pedidos, "total" => $resumen->total, "productos" => $productos];
        } catch (\Throwable $error) {
            $conn->rollBack();
            throw $error;
        }
    }
}
