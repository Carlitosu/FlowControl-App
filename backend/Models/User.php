<?php
    namespace Models;
    use Config\JConexion;

    class User {
        private $db;

        function __construct() {
            $this->db = new JConexion();
        }

        function login($nombreUsuario, $contrasena) {
            $usuario = $this->db->fetch(
                "SELECT u.Id AS id, u.UserName AS nombreUsuario, u.FullName AS nombreCompleto,
                        c.Description AS rol, u.Email AS correo, u.Password AS clave
                 FROM User u INNER JOIN UserCategory c ON c.Id = u.UserCategory_Id
                 WHERE u.UserName = :nombreUsuario", ["nombreUsuario" => $nombreUsuario]);
            if (!$usuario) return false;
            $clave = $usuario->clave;
            unset($usuario->clave);
            if (str_starts_with($clave, 'fc1:')) {
                return password_verify(hash('sha256', $contrasena), substr($clave, 4)) ? $usuario : false;
            }
            if (!hash_equals($clave, $contrasena)) return false;
            $this->db->query("UPDATE User SET Password = :hash WHERE Id = :id AND BINARY Password = :anterior",
                ["hash" => self::hashClave($contrasena), "id" => $usuario->id, "anterior" => $clave]);
            return $usuario;
        }

        public static function hashClave(string $clave): string {
            return 'fc1:' . password_hash(hash('sha256', $clave), PASSWORD_DEFAULT);
        }

        function registrarCliente(string $usuario, string $clave, string $nombre, string $correo,
                                 string $identidad, string $telefono): int {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                $id = $this->insertar($usuario, $clave, $nombre, $correo, "Cliente");
                $this->db->query("INSERT INTO Customer (Name, Identity, Phone) VALUES (:nombre, :identidad, :telefono)",
                    ["nombre" => $nombre, "identidad" => $identidad, "telefono" => $telefono]);
                $clienteId = $conn->lastInsertId();
                $this->db->query("INSERT INTO CuentaCliente (User_Id, Customer_Id) VALUES (:usuario, :cliente)",
                    ["usuario" => $id, "cliente" => $clienteId]);
                $conn->commit();
                return (int)$id;
            } catch (\Throwable $error) {
                $conn->rollBack();
                throw $error;
            }
        }

        function getIdByNombreUsuario($nombreUsuario) {
            $fila = $this->db->fetch("SELECT Id FROM User WHERE UserName = :nombreUsuario", [":nombreUsuario" => $nombreUsuario]);
            return $fila ? $fila->Id : null;
        }

        function existeNombreUsuario($nombreUsuario) {
            $sql = "SELECT Id FROM User WHERE UserName = :nombreUsuario";
            return $this->db->fetch($sql, [":nombreUsuario" => $nombreUsuario]) !== false;
        }

        // Busca la categoria por descripcion; si no existe la crea
        function obtenerIdCategoria($rol) {
            $this->db->query("INSERT IGNORE INTO UserCategory (Description) VALUES (:rol)", [":rol" => $rol]);
            $fila = $this->db->fetch("SELECT Id FROM UserCategory WHERE Description = :rol", [":rol" => $rol]);
            return $fila->Id;
        }

        function insertar($nombreUsuario, $contrasena, $nombreCompleto, $correo, $rol) {
            $idCategoria = $this->obtenerIdCategoria($rol);
            $sql = "INSERT INTO User (UserName, Password, FullName, Email, UserCategory_Id)
                    VALUES (:nombreUsuario, :contrasena, :nombreCompleto, :correo, :idCategoria)";
            $params = [
                ":nombreUsuario" => $nombreUsuario,
                ":contrasena" => self::hashClave($contrasena),
                ":nombreCompleto" => $nombreCompleto,
                ":correo" => $correo,
                ":idCategoria" => $idCategoria
            ];
            $this->db->query($sql, $params);
            return $this->db->getConn()->lastInsertId();
        }
    }
?>
