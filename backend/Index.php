<?php

    ini_set('display_errors', 0);
    date_default_timezone_set("America/Tegucigalpa");

    define("DS", DIRECTORY_SEPARATOR);
    define("ROOT", realpath(dirname(__FILE__)).DS);

    header("Content-Type: application/json; charset=UTF-8");
    header("Access-Control-Allow-Methods: POST");

    function getParam($param){
        return isset($_POST[$param]) && is_string($_POST[$param]) ? trim($_POST[$param]) : "";
    }

    function responder($success, $message, $data = null, $codigo = 200){
        http_response_code($codigo);
        echo json_encode([
            "message" => $message,
            "success" => $success,
            "data" => $data
        ], JSON_UNESCAPED_UNICODE);
        exit;
    }

    function usuarioActual() {
        return $GLOBALS["sesionActual"] ?? null;
    }

    function exigirAdministrador() {
        $sesion = usuarioActual();
        if (!$sesion || $sesion->rol !== "Administrador") {
            responder(false, "Esta operación requiere el rol Administrador", null, 403);
        }
        $usuario = (new Models\User())->login($sesion->nombreUsuario, getParam("adminClave"));
        if (!$usuario || $usuario->rol !== "Administrador") {
            responder(false, "Se requieren credenciales de administrador", null, 403);
        }
        return $usuario;
    }

    require_once "Config/JRequest.php";
    require_once "Config/JRouter.php";
    require_once "Config/AutoLoad.php";
    require_once "Config/JConexion.php";
    require_once "Models/Api.php";

    if($_SERVER['REQUEST_METHOD'] != 'POST') {
        responder(false, "Metodo no valido, solo se permite POST", null, 405);
    }

    // Credenciales de la API (no del usuario de la app)
    $apiUser = getParam("username");
    $apiPass = getParam("password");

    if(empty($apiUser) || empty($apiPass)) {
        responder(false, "Se requiere autenticacion para acceder a la API", null, 401);
    }

    $api = new Models\Api();
    if(!$api->validar($apiUser, $apiPass)) {
        responder(false, "acceso denegado, credenciales de API incorrectas", null, 401);
    }

    Config\AutoLoad::run();
    $publicas = ["User/login", "User/registerCustomer"];
    $autenticadas = ["User/logout", "Product/getProducts", "Pedido/getPedidos", "Pedido/getPedidoById"];
    $personal = ["Product/insertProduct", "Product/getStockEntries", "Customer/getCustomers",
        "Customer/insertCustomer", "Pedido/insertPedido", "Pedido/updatePedido", "Pedido/updateEstado",
        "Pedido/deletePedido", "Reporte/getVentas"];
    $administracion = ["User/insertUser", "Product/updateProduct",
        "Product/deactivateProduct", "Product/addStock"];

    $ruta = trim($_GET["url"] ?? "", "/");
    if (!in_array($ruta, array_merge($publicas, $autenticadas, $personal, $administracion), true)) {
        responder(false, "Endpoint no encontrado", null, 404);
    }
    if (!in_array($ruta, $publicas, true)) {
        $usuario = (new Models\Sesion())->obtener(getParam("tokenSesion"));
        if (!$usuario) {
            responder(false, "La sesión no es válida o expiró. Inicia sesión de nuevo", null, 401);
        }
        if ((in_array($ruta, $personal, true) && !in_array($usuario->rol, ["Administrador", "Vendedor"], true))
            || (in_array($ruta, $administracion, true) && $usuario->rol !== "Administrador")) {
            responder(false, "Tu cuenta no tiene permiso para esta operación", null, 403);
        }
        $GLOBALS["sesionActual"] = $usuario;
    }
    [$controlador, $metodo] = explode("/", $ruta);
    $clase = 'Controllers\\' . $controlador . 'Controller';
    (new $clase())->$metodo();
?>
