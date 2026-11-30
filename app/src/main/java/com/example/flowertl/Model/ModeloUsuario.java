package com.example.flowertl.Model;

import com.example.flowertl.Config.ClienteApi;
import com.example.flowertl.Config.IdRegistro;
import com.example.flowertl.Config.RespuestaCallback;
import com.example.flowertl.Empty.eUsuario;

public class ModeloUsuario {

    public void iniciarSesion(String nombreUsuario, String contrasena, RespuestaCallback<eUsuario> callback) {
        ClienteApi.ejecutar(
            ClienteApi.obtenerServicio().iniciarSesion(
                ClienteApi.parametros("nombreUsuario", nombreUsuario, "contrasena", contrasena)),
            callback);
    }

    public void registrarCliente(String usuario, String clave, String nombre, String correo,
                                 String identidad, String telefono, RespuestaCallback<IdRegistro> callback) {
        ClienteApi.ejecutar(ClienteApi.obtenerServicio().registrarCuentaCliente(ClienteApi.parametros(
            "nombreUsuario", usuario, "contrasena", clave, "nombreCompleto", nombre,
            "correo", correo, "identidad", identidad, "telefono", telefono)), callback);
    }

    public void registrar(eUsuario usuario, String adminUsuario, String adminClave, RespuestaCallback<IdRegistro> callback) {
        ClienteApi.ejecutar(
            ClienteApi.obtenerServicio().registrarUsuario(ClienteApi.parametros(
                "nombreUsuario", usuario.obtenerNombreUsuario(),
                "contrasena", usuario.obtenerContrasena(),
                "nombreCompleto", usuario.obtenerNombreCompleto(),
                "correo", usuario.obtenerCorreo(),
                "rol", usuario.obtenerRol(), "adminUsuario", adminUsuario, "adminClave", adminClave)),
            callback);
    }
}
