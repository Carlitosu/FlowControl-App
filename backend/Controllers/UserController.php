<?php
    namespace Controllers;
    use Models\User as User;

    class UserController {
        private $data;

        public function __construct() {
            $this->data = new User();
        }

        // POST User/login  (nombreUsuario, contrasena)
        public function login() {
            $nombreUsuario = getParam("nombreUsuario");
            $contrasena = getParam("contrasena");

            if (empty($nombreUsuario) || empty($contrasena)) {
                responder(false, "Usuario o contrasena vacios", null, 400);
            }

            $usuario = $this->data->login($nombreUsuario, $contrasena);
            if (!$usuario) {
                responder(false, "Nombre de usuario o contrasena incorrectos", null, 401);
            }

            $usuario->tokenSesion = (new \Models\Sesion())->crear((int)$usuario->id);
            responder(true, "Inicio de sesión exitoso", $usuario);
        }

        // POST User/insertUser  (nombreUsuario, contrasena, nombreCompleto, correo, rol)
        public function registerCustomer() {
            $usuario = getParam("nombreUsuario");
            $clave = getParam("contrasena");
            $nombre = getParam("nombreCompleto");
            $correo = getParam("correo");
            $identidad = getParam("identidad");
            $telefono = getParam("telefono");
            if (!preg_match('/^[a-zA-Z0-9_.-]{3,60}$/D', $usuario)
                || strlen($clave) < 8 || strlen($clave) > 128
                || $nombre === "" || mb_strlen($nombre) > 120
                || !filter_var($correo, FILTER_VALIDATE_EMAIL) || strlen($correo) > 120
                || !preg_match('/^[a-zA-Z0-9-]{3,20}$/D', $identidad) || mb_strlen($telefono) > 20) {
                responder(false, "Revisa los campos. La contraseña debe tener al menos 8 caracteres", null, 400);
            }
            try {
                $id = $this->data->registrarCliente($usuario, $clave, $nombre, $correo, $identidad, $telefono);
                responder(true, "Cuenta de cliente creada", ["id" => $id], 201);
            } catch (\PDOException $error) {
                if ($error->getCode() === "23000") {
                    responder(false, "El usuario o la identidad ya están registrados", null, 409);
                }
                error_log($error->getMessage());
                responder(false, "No se pudo crear la cuenta", null, 500);
            }
        }

        public function logout() {
            (new \Models\Sesion())->cerrar(getParam("tokenSesion"));
            responder(true, "Sesión cerrada");
        }

        public function insertUser() {
            $nombreUsuario = getParam("nombreUsuario");
            $contrasena = getParam("contrasena");
            $nombreCompleto = getParam("nombreCompleto");
            $correo = getParam("correo");
            $rol = getParam("rol");
            if (!in_array($rol, ["Administrador", "Vendedor"], true)) {
                responder(false, "Rol inválido", null, 400);
            }
            if ($rol === "Administrador") {
                exigirAdministrador();
            }

            if (empty($nombreUsuario) || empty($contrasena) || empty($nombreCompleto) || empty($rol)) {
                responder(false, "Nombre de usuario, contrasena, nombre completo y rol son obligatorios", null, 400);
            }
            if (!empty($correo) && !filter_var($correo, FILTER_VALIDATE_EMAIL)) {
                responder(false, "El correo no tiene un formato valido", null, 400);
            }
            if ($this->data->existeNombreUsuario($nombreUsuario)) {
                responder(false, "El nombre de usuario ya existe", null, 409);
            }

            try {
                $id = $this->data->insertar($nombreUsuario, $contrasena, $nombreCompleto, $correo, $rol);
            } catch (\PDOException $e) {
                responder(false, "Error al registrar el usuario: " . $e->getMessage(), null, 500);
            }

            responder(true, "Usuario registrado correctamente", ["id" => (int)$id], 201);
        }
    }
?>
