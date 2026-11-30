<?php
namespace Controllers;

use DateTimeImmutable;
use Models\Reporte;

final class ReporteController {
    public function getVentas(): void {
        $periodo = getParam("periodo");
        $fecha = getParam("fecha");
        $dia = $fecha === "" ? new DateTimeImmutable("today") : DateTimeImmutable::createFromFormat("!Y-m-d", $fecha);
        if (!$dia || ($fecha !== "" && $dia->format("Y-m-d") !== $fecha)) {
            responder(false, "Fecha inválida", null, 400);
        }
        switch ($periodo) {
            case "dia":
                $inicio = $dia;
                $fin = $inicio->modify("+1 day");
                break;
            case "semana":
                $inicio = $dia->modify("monday this week");
                $fin = $inicio->modify("+1 week");
                break;
            case "mes":
                $inicio = $dia->modify("first day of this month");
                $fin = $inicio->modify("+1 month");
                break;
            default:
                responder(false, "Selecciona día, semana o mes", null, 400);
        }
        try {
            $datos = (new Reporte())->ventas($inicio->format("Y-m-d"), $fin->format("Y-m-d"));
            $datos["desde"] = $inicio->format("Y-m-d");
            $datos["hasta"] = $fin->modify("-1 day")->format("Y-m-d");
            responder(true, "Consulta exitosa", $datos);
        } catch (\PDOException $error) {
            error_log($error->getMessage());
            responder(false, "No se pudo consultar el reporte de ventas", null, 500);
        }
    }
}
