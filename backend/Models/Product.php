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
                           Stock AS existencias, Description AS descripcion, ImageUrl AS fotoUrl
                    FROM Product WHERE Active = 1 ORDER BY Name, Id";
            return $this->db->fetchAll($sql);
        }

        function actualizar($id, $datos) {
            $datos["id"] = $id;
            $this->db->query("UPDATE Product SET Name = :nombre, Category = :categoria,
                Price = :precio, Stock = :existencias, Description = :descripcion,
                ImageUrl = :fotoUrl WHERE Id = :id AND Active = 1", $datos);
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
