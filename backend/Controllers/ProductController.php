<?php
    namespace Controllers;
    use Models\Product as Product;

    class ProductController {
        private $data;

        public function __construct() {
            $this->data = new Product();
        }

        // POST Product/getProducts
        public function getProducts() {
            responder(true, "Consulta exitosa", $this->data->getAll());
        }

        public function updateProduct() {
            exigirAdministrador();
            $id = filter_var(getParam("id"), FILTER_VALIDATE_INT, ["options" => ["min_range" => 1]]);
            $datos = [];
            foreach (["nombre", "categoria", "precio", "existencias", "descripcion", "fotoUrl"] as $campo) {
                $datos[$campo] = getParam($campo);
            }
            if (!$id || $datos["nombre"] === "" || strlen($datos["nombre"]) > 120
                || strlen($datos["categoria"]) > 120
                || !preg_match('/^\d{1,8}(\.\d{1,2})?$/D', $datos["precio"])
                || filter_var($datos["existencias"], FILTER_VALIDATE_INT,
                    ["options" => ["min_range" => 0, "max_range" => 2147483647]]) === false) {
                responder(false, "Revisa el nombre, la categoría, el precio y el stock", null, 400);
            }
            $foto = $datos["fotoUrl"];
            $fotoCatalogo = preg_match('~^media/catalogo/[a-z0-9-]+\.png$~D', $foto)
                && is_file(ROOT . $foto);
            $fotoHttps = strlen($foto) <= 2048 && filter_var($foto, FILTER_VALIDATE_URL)
                && strtolower(parse_url($foto, PHP_URL_SCHEME)) === "https";
            if ($foto !== "" && !$fotoCatalogo && !$fotoHttps) {
                responder(false, "La foto debe ser una imagen del catálogo o una URL HTTPS válida", null, 400);
            }
            $minimo = getParam("stockMinimo");
            $datos["stockMinimo"] = $minimo === "" ? null : $this->entero($minimo, 0);
            $this->data->actualizar($id, $datos);
            responder(true, "Producto actualizado");
        }

        public function addStock() {
            $usuario = exigirAdministrador();
            $id = $this->entero(getParam("id"), 1);
            $cantidad = $this->entero(getParam("cantidad"), 1);
            $motivo = getParam("motivo");
            if ($motivo === "" || mb_strlen($motivo, "UTF-8") > 200) {
                responder(false, "Ingresa un motivo de hasta 200 caracteres", null, 400);
            }
            try {
                if (!$this->data->registrarEntrada($id, (int)$usuario->id, $cantidad, $motivo)) {
                    responder(false, "Producto inactivo, inexistente o sin capacidad para esa cantidad", null, 409);
                }
            } catch (\PDOException $error) {
                error_log($error->getMessage());
                responder(false, "No se pudo registrar la entrada", null, 500);
            }
            responder(true, "Entrada registrada", null, 201);
        }

        public function getStockEntries() {
            $id = $this->entero(getParam("id"), 1);
            responder(true, "Consulta exitosa", $this->data->listarEntradas($id));
        }

        private function entero(string $valor, int $minimo): int {
            $numero = filter_var($valor, FILTER_VALIDATE_INT,
                ["options" => ["min_range" => $minimo, "max_range" => 2147483647]]);
            if ($numero === false) {
                responder(false, "Revisa las cantidades del inventario", null, 400);
            }
            return $numero;
        }

        public function deactivateProduct() {
            exigirAdministrador();
            $id = filter_var(getParam("id"), FILTER_VALIDATE_INT, ["options" => ["min_range" => 1]]);
            if (!$id) {
                responder(false, "Producto inválido", null, 400);
            }
            $this->data->desactivar($id);
            responder(true, "Producto desactivado");
        }

        // POST Product/insertProduct  (nombre, categoria, precio, existencias, descripcion)
        public function insertProduct() {
            $nombre = getParam("nombre");
            $categoria = getParam("categoria");
            $precio = getParam("precio");
            $existencias = getParam("existencias");
            $descripcion = getParam("descripcion");

            if (empty($nombre) || $precio === "" || $existencias === "") {
                responder(false, "Nombre, precio y existencias son obligatorios", null, 400);
            }
            if (!is_numeric($precio) || (float)$precio < 0) {
                responder(false, "El precio debe ser un numero mayor o igual a 0", null, 400);
            }
            if (!ctype_digit($existencias)) {
                responder(false, "Las existencias deben ser un numero entero mayor o igual a 0", null, 400);
            }

            try {
                $id = $this->data->insertar($nombre, $categoria, (float)$precio, (int)$existencias, $descripcion);
            } catch (\PDOException $e) {
                responder(false, "Error al registrar el producto: " . $e->getMessage(), null, 500);
            }

            responder(true, "Producto registrado correctamente", ["id" => (int)$id], 201);
        }
    }
?>
