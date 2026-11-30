<?php
if (PHP_SAPI !== "cli") {
    http_response_code(404);
    exit;
}
require_once __DIR__ . '/../Config/JConexion.php';
require_once __DIR__ . '/../Models/User.php';

$db = new Config\JConexion();
foreach ($db->fetchAll("SELECT Id, Password FROM User WHERE BINARY LEFT(Password, 4) <> 'fc1:'") as $usuario) {
    $db->query("UPDATE User SET Password = :hash WHERE Id = :id AND BINARY Password = :anterior",
        ["hash" => Models\User::hashClave($usuario->Password), "id" => $usuario->Id,
         "anterior" => $usuario->Password]);
}
echo "Contraseñas migradas a hash.", PHP_EOL;
