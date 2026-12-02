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

	// Funciona como un catálogo: mantiene los datos en memoria y los sincroniza
	// con la base de datos. La lista se crea al construir el repositorio.
	private final List<Categoria> categorias;

	public RepositorioCategoriasJDBC(BaseDatosSQLite baseDatos) {
		this.baseDatos = baseDatos;
		this.categorias = cargarCategorias();
	}

	private List<Categoria> cargarCategorias() {
		String consulta = "SELECT nombre FROM Categorias";

		try (Statement stmt = baseDatos.getConexion().createStatement();
				ResultSet rs = stmt.executeQuery(consulta)) {
			List<Categoria> resultado = new ArrayList<>();
			while (rs.next()) {
				resultado.add(new Categoria(rs.getString("nombre")));
			}
			return resultado;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public List<Categoria> getCategorias() {
		return List.copyOf(categorias);
	}

	@Override
	public Optional<Categoria> buscarCategoria(String nombre) {
		return categorias.stream()
				.filter(categoria -> categoria.getNombre().equals(nombre))
				.findFirst();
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
		// Sincronizar el catálogo (solo si la inserción ha ido bien)
		categorias.add(categoria);
	}

	@Override
	public void removeCategoria(Categoria categoria) {
		String sql = "DELETE FROM Categorias WHERE nombre = ?";

		try (PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(sql)) {
			pstmt.setString(1, categoria.getNombre());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		categorias.remove(categoria);
	}

}
