<?php
namespace Models;

use Config\JConexion;

final class Sesion {
    private JConexion $db;

    public function __construct() {
        $this->db = new JConexion();
    }

    public function crear(int $usuarioId): string {
        $token = bin2hex(random_bytes(32));
        $this->db->query("DELETE FROM SesionUsuario WHERE Expira <= UTC_TIMESTAMP()");
        $this->db->query("INSERT INTO SesionUsuario (TokenHash, User_Id, Expira)
            VALUES (:hash, :usuario, DATE_ADD(UTC_TIMESTAMP(), INTERVAL 12 HOUR))",
            ["hash" => hash("sha256", $token), "usuario" => $usuarioId]);
        return $token;
    }

    public function obtener(string $token) {
        if (!preg_match('/^[a-f0-9]{64}$/D', $token)) return false;
        return $this->db->fetch(
            "SELECT u.Id AS id, u.UserName AS nombreUsuario, r.Description AS rol, cc.Customer_Id AS clienteId
             FROM SesionUsuario s JOIN User u ON u.Id = s.User_Id
             JOIN UserCategory r ON r.Id = u.UserCategory_Id
             LEFT JOIN CuentaCliente cc ON cc.User_Id = u.Id
             WHERE s.TokenHash = :hash AND s.Expira > UTC_TIMESTAMP()",
            ["hash" => hash("sha256", $token)]);
    }

    public function cerrar(string $token): void {
        $this->db->query("DELETE FROM SesionUsuario WHERE TokenHash = :hash", ["hash" => hash("sha256", $token)]);
    }
}
