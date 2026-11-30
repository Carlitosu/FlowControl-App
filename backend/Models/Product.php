<?php
    namespace Models;
    use Config\JConexion;

    class Product {
        private $db;

        function __construct() {
            $this->db = new JConexion();
        }

        function getAll() {
            $sql = "SELECT Id AS id, Name AS nombre, Category AS categoria, Price AS precio,
                           Stock AS existencias, MinimumStock AS stockMinimo, Description AS descripcion, ImageUrl AS fotoUrl
                    FROM Product WHERE Active = 1 ORDER BY Name, Id";
            return $this->db->fetchAll($sql);
        }

        function actualizar($id, $datos) {
            $datos["id"] = $id;
            $this->db->query("UPDATE Product SET Name = :nombre, Category = :categoria,
                Price = :precio, Stock = :existencias,
                MinimumStock = COALESCE(:stockMinimo, MinimumStock), Description = :descripcion,
                ImageUrl = :fotoUrl WHERE Id = :id AND Active = 1", $datos);
        }

        function registrarEntrada(int $id, int $usuarioId, int $cantidad, string $motivo): bool {
            $conn = $this->db->getConn();
            $conn->beginTransaction();
            try {
                $actualizado = $this->db->query(
                    "UPDATE Product SET Stock = Stock + :cantidad WHERE Id = :id
                     AND Active = 1 AND Stock <= :limite",
                    ["cantidad" => $cantidad, "id" => $id, "limite" => 2147483647 - $cantidad]
                );
                if ($actualizado->rowCount() !== 1) {
                    $conn->rollBack();
                    return false;
                }
                $this->db->query(
                    "INSERT INTO EntradaInventario (Product_Id, User_Id, Fecha, Cantidad, Motivo)
                     VALUES (:id, :usuario, :fecha, :cantidad, :motivo)",
                    ["id" => $id, "usuario" => $usuarioId, "fecha" => date("Y-m-d H:i:s"),
                     "cantidad" => $cantidad, "motivo" => $motivo]
                );
                $conn->commit();
                return true;
            } catch (\Throwable $error) {
                $conn->rollBack();
                throw $error;
            }
        }

        function listarEntradas(int $id): array {
            return $this->db->fetchAll(
                "SELECT Fecha AS fecha, Cantidad AS cantidad, Motivo AS motivo
                 FROM EntradaInventario WHERE Product_Id = :id ORDER BY Fecha DESC, Id DESC",
                ["id" => $id]
            );
        }

        function desactivar($id) {
            $this->db->query("UPDATE Product SET Active = 0 WHERE Id = :id", ["id" => $id]);
        }

        function insertar($nombre, $categoria, $precio, $existencias, $descripcion) {
            $sql = "INSERT INTO Product (Name, Category, Price, Stock, Description)
                    VALUES (:nombre, :categoria, :precio, :existencias, :descripcion)";
            $params = [
                ":nombre" => $nombre,
                ":categoria" => $categoria,
                ":precio" => $precio,
                ":existencias" => $existencias,
                ":descripcion" => $descripcion
            ];
            $this->db->query($sql, $params);
            return $this->db->getConn()->lastInsertId();
        }
    }
?>
