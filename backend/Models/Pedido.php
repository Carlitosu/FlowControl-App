<?php
    namespace Models;
    use Config\JConexion;

    class Pedido {
        private $db;

        private const PRECIO_ENVOLTURA = 15;
        private const PRECIO_CHOCOLATES = 35;

        public const ESTADOS = ["Pendiente", "En proceso", "Entregado", "Cancelado"];

        function __construct() {
            $this->db = new JConexion();
        }

        function getAll($clienteId = null, $cliente = "", $fecha = "", $estado = "") {
            $sql = "SELECT p.Id AS id, p.Customer_Id AS clienteId, c.Name AS clienteNombre,
                           p.Fecha AS fecha, p.Total AS total, p.Estado AS estado
                    FROM Pedido p
                    INNER JOIN Customer c ON c.Id = p.Customer_Id";
            $params = [];
            $sql .= " WHERE 1 = 1";
            if (!empty($clienteId)) {
                $sql .= " AND p.Customer_Id = :clienteId";
                $params[":clienteId"] = $clienteId;
            }
            if ($cliente !== "") {
                $sql .= " AND LOCATE(:cliente, c.Name) > 0";
                $params["cliente"] = $cliente;
            }
            if ($fecha !== "") {
                $sql .= " AND p.Fecha >= :inicio AND p.Fecha < DATE_ADD(:fin, INTERVAL 1 DAY)";
                $params["inicio"] = $fecha;
                $params["fin"] = $fecha;
            }
            if ($estado !== "") {
                $sql .= " AND p.Estado = :estado";
                $params["estado"] = $estado;
            }
            $sql .= " ORDER BY p.Fecha DESC, p.Id DESC";
            return $this->db->fetchAll($sql, $params);
        }

        function getById($id) {
            $sql = "SELECT p.Id AS id, p.Customer_Id AS clienteId, c.Name AS clienteNombre,
                           p.Fecha AS fecha, p.Total AS total, p.Estado AS estado
                    FROM Pedido p
                    INNER JOIN Customer c ON c.Id = p.Customer_Id
                    WHERE p.Id = :id";
            return $this->db->fetch($sql, [":id" => $id]);
        }

        function getDetalles($pedidoId) {
            $sql = "SELECT d.Product_Id AS productoId, pr.Name AS nombreProducto, d.Cantidad AS cantidad,
                           d.PrecioUnitario AS precioUnitario, d.Subtotal AS subtotal,
                           d.Dedicatoria AS dedicatoria, d.Envoltura AS envoltura,
                           d.Chocolates AS chocolates, d.ExtraUnitario AS extraUnitario
                    FROM DetallePedido d
                    INNER JOIN Product pr ON pr.Id = d.Product_Id
                    WHERE d.Pedido_Id = :pedidoId";
            return $this->db->fetchAll($sql, [":pedidoId" => $pedidoId]);
        }

        function existe($id) {
            return $this->db->fetch("SELECT Id FROM Pedido WHERE Id = :id", [":id" => $id]) !== false;
        }

        private function getEstado($id) {
            $fila = $this->db->fetch("SELECT Estado FROM Pedido WHERE Id = :id FOR UPDATE", [":id" => $id]);
            return $fila ? $fila->Estado : null;
        }

        // Crea el pedido, descuenta el stock y calcula el total con los precios de la base.
        // Devuelve el id del pedido o lanza una excepcion con el motivo.
        function crear($clienteId, $usuarioId, $items) {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                $total = 0;
                $detalles = [];
                foreach ($items as $item) {
                    $producto = $this->db->fetch(
                        "SELECT Id, Name, Price, Stock FROM Product WHERE Id = :id AND Active = 1 FOR UPDATE",
                        [":id" => $item["productoId"]]);
                    if (!$producto) {
                        throw new \Exception("El producto " . $item["productoId"] . " no existe");
                    }
                    if ($producto->Stock < $item["cantidad"]) {
                        throw new \Exception("Stock insuficiente para " . $producto->Name .
                            " (disponible: " . $producto->Stock . ")");
                    }
                    $detalle = $this->cotizarDetalle($item, $producto->Price);
                    $total += $detalle["subtotal"];
                    $detalles[] = $detalle;
                }

                $this->db->query(
                    "INSERT INTO Pedido (Customer_Id, User_Id, Total, Estado) VALUES (:cliente, :usuario, :total, 'Pendiente')",
                    [":cliente" => $clienteId, ":usuario" => $usuarioId, ":total" => $total]);
                $pedidoId = $conn->lastInsertId();

                foreach ($detalles as $d) {
                    $this->guardarDetalle($pedidoId, $d);
                    $this->ajustarStock($d["productoId"], -$d["cantidad"]);
                }

                $conn->commit();
                return $pedidoId;
            } catch (\Exception $e) {
                $conn->rollBack();
                throw $e;
            }
        }

        function editar(int $id, array $items, array $esperados): void {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                if ($this->getEstado($id) !== "Pendiente") {
                    throw new \DomainException("Solo se pueden editar pedidos pendientes");
                }
                $anteriores = [];
                foreach ($this->getDetalles($id) as $detalle) {
                    $productoId = (int)$detalle->productoId;
                    $anteriores[$productoId] = [
                        "productoId" => $productoId, "cantidad" => (int)$detalle->cantidad,
                        "dedicatoria" => $detalle->dedicatoria, "envoltura" => (bool)$detalle->envoltura,
                        "chocolates" => (bool)$detalle->chocolates, "precio" => $detalle->precioUnitario,
                        "extraUnitario" => $detalle->extraUnitario
                    ];
                }
                $originales = array_map(fn($detalle) => array_diff_key($detalle, [
                    "precio" => true, "extraUnitario" => true
                ]), $anteriores);
                ksort($originales, SORT_NUMERIC);
                if (array_values($originales) !== $esperados) {
                    throw new \DomainException("El pedido cambió. Vuelve a abrirlo antes de guardar");
                }
                $nuevas = array_column($items, null, "productoId");
                $ids = array_unique(array_merge(array_keys($anteriores), array_keys($nuevas)));
                sort($ids, SORT_NUMERIC);
                $total = 0;
                $detalles = [];
                foreach ($ids as $productoId) {
                    $producto = $this->db->fetch(
                        "SELECT Name, Price, Stock, Active FROM Product WHERE Id = :id FOR UPDATE",
                        ["id" => $productoId]);
                    $cantidad = $nuevas[$productoId]["cantidad"] ?? 0;
                    $cambio = $cantidad - ($anteriores[$productoId]["cantidad"] ?? 0);
                    if (!$producto || ($cambio > 0 && (!(int)$producto->Active || $cambio > (int)$producto->Stock))) {
                        throw new \DomainException("Producto inactivo o sin stock suficiente para la cantidad solicitada");
                    }
                    if ($cambio !== 0) {
                        $this->ajustarStock($productoId, -$cambio);
                    }
                    if ($cantidad > 0) {
                        $precio = $anteriores[$productoId]["precio"] ?? $producto->Price;
                        $detalle = $this->cotizarDetalle($nuevas[$productoId], $precio, $anteriores[$productoId] ?? null);
                        $total += $detalle["subtotal"];
                        $detalles[] = $detalle;
                    }
                }
                $this->db->query("DELETE FROM DetallePedido WHERE Pedido_Id = :id", ["id" => $id]);
                foreach ($detalles as $detalle) {
                    $this->guardarDetalle($id, $detalle);
                }
                $this->db->query("UPDATE Pedido SET Total = :total WHERE Id = :id", ["id" => $id, "total" => $total]);
                $conn->commit();
            } catch (\Throwable $error) {
                $conn->rollBack();
                throw $error;
            }
        }

        private function cotizarDetalle(array $item, $precio, ?array $anterior = null): array {
            $extra = ($item["envoltura"] ? self::PRECIO_ENVOLTURA : 0)
                + ($item["chocolates"] ? self::PRECIO_CHOCOLATES : 0);
            if ($anterior && $anterior["envoltura"] === $item["envoltura"]
                    && $anterior["chocolates"] === $item["chocolates"]) {
                $extra = $anterior["extraUnitario"];
            }
            return $item + ["precio" => $precio, "extraUnitario" => $extra,
                "subtotal" => round(($precio + $extra) * $item["cantidad"], 2)];
        }

        private function guardarDetalle($pedidoId, array $detalle): void {
            $this->db->query(
                "INSERT INTO DetallePedido (Pedido_Id, Product_Id, Cantidad, PrecioUnitario, Subtotal,
                    Dedicatoria, Envoltura, Chocolates, ExtraUnitario)
                 VALUES (:pedido, :producto, :cantidad, :precio, :subtotal, :dedicatoria,
                    :envoltura, :chocolates, :extraUnitario)",
                ["pedido" => $pedidoId, "producto" => $detalle["productoId"], "cantidad" => $detalle["cantidad"],
                 "precio" => $detalle["precio"], "subtotal" => $detalle["subtotal"],
                 "dedicatoria" => $detalle["dedicatoria"], "envoltura" => (int)$detalle["envoltura"],
                 "chocolates" => (int)$detalle["chocolates"], "extraUnitario" => $detalle["extraUnitario"]]);
        }

        function cambiarEstado($id, $estado) {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                $anterior = $this->getEstado($id);
                // Al cancelar se devuelve el stock, pero solo una vez
                if ($anterior === null) {
                    throw new \DomainException("El pedido no existe");
                }
                if ($estado === "Cancelado" && $anterior !== "Cancelado") {
                    $this->devolverStock($id);
                }
                // Si se reactiva un pedido cancelado, se vuelve a descontar el stock
                if ($anterior === "Cancelado" && $estado !== "Cancelado") {
                    $this->descontarStock($id);
                }
                if ($estado !== $anterior) {
                    $fechaEntrega = $estado === "Entregado" ? date("Y-m-d H:i:s") : null;
                    $this->db->query("UPDATE Pedido SET Estado = :estado, FechaEntrega = :fecha WHERE Id = :id",
                        ["estado" => $estado, "fecha" => $fechaEntrega, "id" => $id]);
                }
                $conn->commit();
            } catch (\Exception $e) {
                $conn->rollBack();
                throw $e;
            }
        }

        function eliminar($id) {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                if ($this->getEstado($id) !== "Cancelado") {
                    $this->devolverStock($id);
                }
                $this->db->query("DELETE FROM Pedido WHERE Id = :id", [":id" => $id]);
                $conn->commit();
            } catch (\Exception $e) {
                $conn->rollBack();
                throw $e;
            }
        }

        private function devolverStock($pedidoId) {
            foreach ($this->getDetalles($pedidoId) as $d) {
                $this->ajustarStock($d->productoId, $d->cantidad);
            }
        }

        private function descontarStock($pedidoId) {
            foreach ($this->getDetalles($pedidoId) as $d) {
                $this->ajustarStock($d->productoId, -$d->cantidad);
            }
        }

        private function ajustarStock($productoId, $cambio) {
            $this->db->query("UPDATE Product SET Stock = Stock + :cambio WHERE Id = :id",
                [":cambio" => $cambio, ":id" => $productoId]);
        }
    }
?>
