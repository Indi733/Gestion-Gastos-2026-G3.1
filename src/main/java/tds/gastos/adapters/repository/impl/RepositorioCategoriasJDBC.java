package tds.gastos.adapters.repository.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


import tds.gastos.adapters.repository.RepositorioCategorias;
import tds.gastos.negocio.modelo.Categoria;

public class RepositorioCategoriasJDBC implements RepositorioCategorias {

	
	private final BaseDatosSQLite baseDatos;
	
	
	
	public RepositorioCategoriasJDBC(BaseDatosSQLite baseDatos) {
		this.baseDatos = baseDatos;
	}

	@Override
	public List<Categoria> getCategorias() {
		String consulta = "SELECT nombre FROM Categorias";
		
		try(Statement stmt = baseDatos.getConexion().createStatement();
				ResultSet rs = stmt.executeQuery(consulta)) {
			List<Categoria> categorias = new ArrayList<Categoria>();
			while(rs.next()) {
				Categoria categoria = new Categoria(rs.getString("nombre"));
				categorias.add(categoria);
			}
			
			return categorias;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public Optional<Categoria> buscarCategoria(String nombre) {
	String consulta = "SELECT nombre FROM Categorias WHERE nombre = ?";
		
		try(PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(consulta)){
			pstmt.setString(1,nombre);
			
			try(ResultSet rs = pstmt.executeQuery()){
				if(rs.next()) {
					return Optional.of(new Categoria(rs.getString("nombre")));
				}
				return Optional.empty();
			}
			
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}


	@Override
	public void addCategoria(Categoria categoria) {

		String sql = "INSERT INTO Categorias (nombre) VALUES (?)";
		try (PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(sql)) {
			pstmt.setString(1, categoria.getNombre());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public void removeCategoria(Categoria categoria) {
		// TODO Auto-generated method stub

	}

}
