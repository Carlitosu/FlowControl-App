<?php
    namespace Controllers;
    use Models\Pedido as Pedido;
    use Models\User as User;

    class PedidoController {
        private $data;

        public function __construct() {
            $this->data = new Pedido();
        }

        // POST Pedido/getPedidos  (clienteId opcional)
        public function getPedidos() {
            $fecha = getParam("fecha");
            $estado = getParam("estado");
            if ($fecha !== "") {
                $dia = \DateTimeImmutable::createFromFormat("!Y-m-d", $fecha);
                if (!$dia || $dia->format("Y-m-d") !== $fecha) {
                    responder(false, "Fecha inválida. Usa AAAA-MM-DD", null, 400);
                }
            }
            if ($estado !== "" && !in_array($estado, Pedido::ESTADOS, true)) {
                responder(false, "Estado inválido", null, 400);
            }
            $usuario = usuarioActual();
            $esCliente = $usuario->rol === "Cliente";
            if ($esCliente && !$usuario->clienteId) {
                responder(false, "La cuenta no está vinculada a un cliente", null, 403);
            }
            responder(true, "Consulta exitosa", $this->data->getAll(
                $esCliente ? $usuario->clienteId : getParam("clienteId"),
                $esCliente ? "" : getParam("cliente"), $fecha, $estado));
        }

        // POST Pedido/getPedidoById  (id)
        public function getPedidoById() {
            $id = getParam("id");
            $pedido = $id !== "" ? $this->data->getById($id) : false;
            $usuario = usuarioActual();
            if (!$pedido || ($usuario->rol === "Cliente"
                    && (!$usuario->clienteId || (int)$pedido->clienteId !== (int)$usuario->clienteId))) {
                responder(false, "El pedido no existe", null, 404);
            }
            $pedido->detalles = $this->data->getDetalles($id);
            responder(true, "Consulta exitosa", $pedido);
        }

        // POST Pedido/insertPedido  (clienteId, nombreUsuario, productos)
        // productos: JSON [{"productoId": 1, "cantidad": 2}, ...]
        public function insertPedido() {
            $clienteId = getParam("clienteId");

            $productosJson = getParam("productos");

            if ($clienteId === "" || $productosJson === "") {
                responder(false, "El cliente y al menos un producto son obligatorios", null, 400);
            }

            $items = $this->leerProductos($productosJson);
            $usuarioId = (int)usuarioActual()->id;

            try {
                $id = $this->data->crear($clienteId, $usuarioId, $items);
            } catch (\Exception $e) {
                responder(false, "No se pudo registrar el pedido: " . $e->getMessage(), null, 409);
            }

            responder(true, "Pedido registrado correctamente", ["id" => (int)$id], 201);
        }

        // POST Pedido/updateEstado  (id, estado)
        public function updatePedido() {
            $id = filter_var(getParam("id"), FILTER_VALIDATE_INT, ["options" => ["min_range" => 1]]);
            if (!$id) {
                responder(false, "Pedido inválido", null, 400);
            }
            $items = $this->leerProductos(getParam("productos"));
            $anteriores = $this->leerProductos(getParam("originales"));
            try {
                $this->data->editar($id, $items, $anteriores);
            } catch (\DomainException $error) {
                responder(false, $error->getMessage(), null, 409);
            } catch (\PDOException $error) {
                error_log($error->getMessage());
                responder(false, "No se pudo guardar el pedido", null, 500);
            }
            responder(true, "Pedido actualizado");
        }

        private function leerProductos(string $json): array {
            $productos = json_decode($json, true);
            if (!is_array($productos) || !$productos || count($productos) > 500) {
                responder(false, "Agrega entre 1 y 500 productos", null, 400);
            }
            $items = [];
            $opciones = ["options" => ["min_range" => 1, "max_range" => 2147483647]];
            foreach ($productos as $producto) {
                $id = filter_var($producto["productoId"] ?? null, FILTER_VALIDATE_INT, $opciones);
                $cantidad = filter_var($producto["cantidad"] ?? null, FILTER_VALIDATE_INT, $opciones);
                if (!$id || !$cantidad || isset($items[$id])) {
                    responder(false, "Revisa los productos y sus cantidades", null, 400);
                }
                $dedicatoria = $producto["dedicatoria"] ?? "";
                $envoltura = $producto["envoltura"] ?? false;
                $chocolates = $producto["chocolates"] ?? false;
                if (!is_string($dedicatoria) || mb_strlen($dedicatoria, "UTF-8") > 240
                        || !is_bool($envoltura) || !is_bool($chocolates)) {
                    responder(false, "Revisa la personalización. La dedicatoria admite hasta 240 caracteres", null, 400);
                }
                $items[$id] = ["productoId" => $id, "cantidad" => $cantidad,
                    "dedicatoria" => trim($dedicatoria), "envoltura" => $envoltura, "chocolates" => $chocolates];
            }
            ksort($items, SORT_NUMERIC);
            return array_values($items);
        }

        public function updateEstado() {
            $id = getParam("id");
            $estado = getParam("estado");

            if ($id === "" || !in_array($estado, Pedido::ESTADOS, true)) {
                responder(false, "Id y un estado valido son obligatorios", null, 400);
            }
            if (!$this->data->existe($id)) {
                responder(false, "El pedido no existe", null, 404);
            }

            try {
                $this->data->cambiarEstado($id, $estado);
            } catch (\Exception $e) {
                responder(false, "No se pudo actualizar el pedido: " . $e->getMessage(), null, 500);
            }

            responder(true, "Estado actualizado a " . $estado);
        }

        // POST Pedido/deletePedido  (id)
        public function deletePedido() {
            $id = getParam("id");
            if ($id === "" || !$this->data->existe($id)) {
                responder(false, "El pedido no existe", null, 404);
            }

            try {
                $this->data->eliminar($id);
            } catch (\Exception $e) {
                responder(false, "No se pudo eliminar el pedido: " . $e->getMessage(), null, 500);
            }

            responder(true, "Pedido eliminado correctamente");
        }
    }
?>
