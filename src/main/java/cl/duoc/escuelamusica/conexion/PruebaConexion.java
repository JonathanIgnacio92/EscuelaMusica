package cl.duoc.escuelamusica.conexion;

import java.sql.Connection;
import java.sql.SQLException;

public class PruebaConexion {

    public static void main(String[] args){

        try (Connection conexion = ConexionBD.getConnection()){
            System.out.println("Conexión Exitosa a MySQL");
        }catch (SQLException e){
            System.out.println("Error de Conexión: " + e.getMessage());
        }
    }

}