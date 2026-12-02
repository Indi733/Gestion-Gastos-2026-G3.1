package tds.gastos.negocio.controladores;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import tds.gastos.adapters.repository.RepositorioCategorias;
import tds.gastos.adapters.repository.RepositorioGastos;
import tds.gastos.negocio.modelo.Categoria;
import tds.gastos.negocio.modelo.Gasto;

public class ControladorGastos {

	private final RepositorioGastos repoGastos;
	private final RepositorioCategorias repoCategorias;

	public ControladorGastos(RepositorioGastos repoGastos, RepositorioCategorias repoCategorias) {
		this.repoGastos = repoGastos;
		this.repoCategorias = repoCategorias;
	}

	public void registrarGasto(double cantidad, LocalDate fecha, Categoria categoria) {
		comprobarDatosGasto(cantidad, fecha, categoria);

		Gasto gasto = new Gasto(cantidad, fecha, categoria);
		repoGastos.addGasto(gasto);
	}

	public void modificarGasto(Gasto gasto, double cantidad, LocalDate fecha, Categoria categoria) {
		Objects.requireNonNull(gasto, "El gasto no puede ser nulo");
		comprobarDatosGasto(cantidad, fecha, categoria);

		gasto.setCantidad(cantidad);
		gasto.setFecha(fecha);
		gasto.setCategoria(categoria);
		repoGastos.updateGasto(gasto);
	}

	public void borrarGasto(Gasto gasto) {
		Objects.requireNonNull(gasto, "El gasto no puede ser nulo");

		repoGastos.removeGasto(gasto);
	}

	public List<Gasto> getGastos() {
		return repoGastos.getGastos();
	}

	public void crearCategoria(String nombre) {
		if (nombre == null || nombre.isBlank()) {
			throw new IllegalArgumentException("El nombre de la categoría no puede estar vacío");
		}
		if (repoCategorias.buscarCategoria(nombre).isPresent()) {
			throw new IllegalArgumentException("Ya existe la categoría " + nombre);
		}

		repoCategorias.addCategoria(new Categoria(nombre));
	}

	public List<Categoria> getCategorias() {
		return repoCategorias.getCategorias();
	}

	// Precondiciones comunes a registrar y modificar un gasto
	private void comprobarDatosGasto(double cantidad, LocalDate fecha, Categoria categoria) {
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor que 0");
		}
		Objects.requireNonNull(fecha, "La fecha no puede ser nula");
		Objects.requireNonNull(categoria, "La categoría no puede ser nula");
		if (repoCategorias.buscarCategoria(categoria.getNombre()).isEmpty()) {
			throw new IllegalArgumentException("La categoría " + categoria.getNombre() + " no existe");
		}
	}
}
