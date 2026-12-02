package tds.gastos.adapters.repository.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import tds.gastos.adapters.repository.RepositorioGastos;
import tds.gastos.negocio.modelo.Categoria;
import tds.gastos.negocio.modelo.Gasto;

public class RepositorioGastosJDBC implements RepositorioGastos {

	private final BaseDatosSQLite baseDatos;

	// Funciona como un catálogo: mantiene los datos en memoria y los sincroniza
	// con la base de datos. La lista se crea al construir el repositorio.
	private final List<Gasto> gastos;

	public RepositorioGastosJDBC(BaseDatosSQLite baseDatos) {
		this.baseDatos = baseDatos;
		this.gastos = cargarGastos();
	}

	private List<Gasto> cargarGastos() {
		String consulta = "SELECT id, fecha, cantidad, categoria FROM Gastos";

		try (Statement stmt = baseDatos.getConexion().createStatement();
				ResultSet rs = stmt.executeQuery(consulta)) {

			List<Gasto> resultado = new ArrayList<>();
			while (rs.next()) {
				Gasto gasto = new Gasto(
						rs.getDouble("cantidad"),
						LocalDate.parse(rs.getString("fecha")),
						new Categoria(rs.getString("categoria")));
				gasto.setId(rs.getLong("id"));
				resultado.add(gasto);
			}
			return resultado;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
	}

	@Override
	public List<Gasto> getGastos() {
		return List.copyOf(gastos);
	}

	@Override
	public Optional<Gasto> buscarGasto(int id) {
		return gastos.stream()
				.filter(gasto -> gasto.getId() == id)
				.findFirst();
	}

	@Override
	public void addGasto(Gasto gasto) {
		String sql = "INSERT INTO Gastos (fecha, cantidad, categoria) VALUES (?, ?, ?)";

		try (PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(sql,
				Statement.RETURN_GENERATED_KEYS)) {
			pstmt.setString(1, gasto.getFecha().toString());
			pstmt.setDouble(2, gasto.getCantidad());
			pstmt.setString(3, gasto.getCategoria().getNombre());
			pstmt.executeUpdate();

			try (ResultSet rs = pstmt.getGeneratedKeys()) {
				if (rs.next()) {
					gasto.setId(rs.getLong(1));
				} else {
					throw new IllegalStateException();
				}
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		// Sincronizar el catálogo (solo si la inserción ha ido bien)
		gastos.add(gasto);
	}

	@Override
	public void removeGasto(Gasto gasto) {
		String sql = "DELETE FROM Gastos WHERE id = ?";

		try (PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(sql)) {
			pstmt.setLong(1, gasto.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		gastos.remove(gasto);
	}

	@Override
	public void updateGasto(Gasto gasto) {
		String sql = "UPDATE Gastos SET fecha = ?, cantidad = ?, categoria = ? WHERE id = ?";

		try (PreparedStatement pstmt = baseDatos.getConexion().prepareStatement(sql)) {
			pstmt.setString(1, gasto.getFecha().toString());
			pstmt.setDouble(2, gasto.getCantidad());
			pstmt.setString(3, gasto.getCategoria().getNombre());
			pstmt.setLong(4, gasto.getId());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		}
		// El objeto ya está en la lista (es el mismo), no hay que sincronizar nada más
	}

}
