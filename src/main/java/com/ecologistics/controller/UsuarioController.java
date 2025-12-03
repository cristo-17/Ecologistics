package com.ecologistics.controller;

import com.ecologistics.config.ConexionBD;
import com.ecologistics.model.Rol;
import com.ecologistics.model.Usuario;
import com.ecologistics.util.SeguridadUtil;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Controlador de Gestión de Usuarios y Seguridad. Maneja la autenticación
 * (Login), autorización (Roles) y el ciclo de vida de las cuentas de usuario.
 */
public class UsuarioController {

    /**
     * [Authentication Service] Valida credenciales de acceso. Recupera el hash
     * almacenado y lo compara con la contraseña ingresada utilizando BCrypt.
     *
     * @param username Identificador único del usuario.
     * @param password Contraseña en texto plano (se procesará internamente).
     * @return Objeto Usuario con rol asignado si las credenciales son válidas,
     * o null si fallan.
     */
    public Usuario login(String username, String password) {
        Usuario usuarioLogueado = null;
        // JOIN crítico para recuperar el Nombre del Rol en una sola consulta.
        String sql = "SELECT u.id, u.username, u.password_hash, u.nombre_completo, u.activo, r.id as rol_id, r.nombre_rol "
                + "FROM usuarios u "
                + "INNER JOIN roles r ON u.rol_id = r.id "
                + "WHERE u.username = ?";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashGuardado = rs.getString("password_hash");
                    // Verificación criptográfica segura (Salt + Hash)
                    if (SeguridadUtil.verificar(password, hashGuardado)) {
                        usuarioLogueado = new Usuario();
                        usuarioLogueado.setId(rs.getInt("id"));
                        usuarioLogueado.setUsername(rs.getString("username"));
                        usuarioLogueado.setNombreCompleto(rs.getString("nombre_completo"));
                        usuarioLogueado.setActivo(rs.getBoolean("activo"));
                        // Mapeo del objeto Rol embebido
                        Rol rol = new Rol(rs.getInt("rol_id"), rs.getString("nombre_rol"));
                        usuarioLogueado.setRol(rol);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error en login: " + e.getMessage());
        }
        return usuarioLogueado;
    }

    // --- MÓDULO ADMINISTRATIVO (CRUD) ---
    /**
     * Recupera el directorio completo de usuarios del sistema. Incluye
     * información de roles para visualización en tablas de administración.
     *
     * @return Lista de usuarios registrados ordenados por ID.
     */
    public List<Usuario> listarUsuarios() {
        List<Usuario> lista = new ArrayList<>();
        String sql = "SELECT u.id, u.username, u.nombre_completo, u.activo, r.id as rol_id, r.nombre_rol "
                + "FROM usuarios u "
                + "INNER JOIN roles r ON u.rol_id = r.id "
                + "ORDER BY u.id ASC";

        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Usuario u = new Usuario();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setNombreCompleto(rs.getString("nombre_completo"));
                u.setActivo(rs.getBoolean("activo"));
                u.setRol(new Rol(rs.getInt("rol_id"), rs.getString("nombre_rol")));
                lista.add(u);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return lista;
    }

    /**
     * Obtiene el catálogo de roles disponibles en el sistema. Utilizado para
     * popular selectores (ComboBox) en la creación de usuarios.
     */
    public List<Rol> listarRoles() {
        List<Rol> roles = new ArrayList<>();
        String sql = "SELECT * FROM roles";
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                roles.add(new Rol(rs.getInt("id"), rs.getString("nombre_rol")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return roles;
    }

    /**
     * Registra un nuevo usuario en la base de datos aplicando políticas de
     * seguridad. La contraseña NUNCA se guarda en texto plano; se encripta
     * antes del INSERT.
     */
    public boolean crearUsuario(String nombre, String user, String pass, Rol rol) {
        String sql = "INSERT INTO usuarios (nombre_completo, username, password_hash, rol_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nombre);
            ps.setString(2, user);
            // [Security] Hashing mandatorio antes de persistencia
            ps.setString(3, SeguridadUtil.encriptar(pass));
            ps.setInt(4, rol.getId());

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * [Soft Delete] Gestión de estado de cuenta. En lugar de eliminar
     * físicamente el registro (DELETE), se marca como inactivo para preservar
     * la integridad referencial de auditorías pasadas.
     */
    public boolean cambiarEstadoUsuario(int id, boolean activo) {
        String sql = "UPDATE usuarios SET activo = ? WHERE id = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, activo);
            ps.setInt(2, id);

            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * Utilidad de mantenimiento para restablecimiento de credenciales. Regenera
     * el hash BCrypt con la nueva contraseña y actualiza el registro.
     */
    public void actualizarPassword(String username, String newPassword) {
        String sql = "UPDATE usuarios SET password_hash = ? WHERE username = ?";
        try (Connection conn = ConexionBD.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String nuevoHash = SeguridadUtil.encriptar(newPassword);
            ps.setString(1, nuevoHash);
            ps.setString(2, username);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
